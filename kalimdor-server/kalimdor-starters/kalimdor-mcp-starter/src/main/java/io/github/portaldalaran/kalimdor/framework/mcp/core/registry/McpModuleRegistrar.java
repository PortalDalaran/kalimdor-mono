package io.github.portaldalaran.kalimdor.framework.mcp.core.registry;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.github.portaldalaran.kalimdor.framework.mcp.config.McpProperties;
import io.github.portaldalaran.kalimdor.framework.mcp.core.annotation.McpMapping;
import io.github.portaldalaran.kalimdor.framework.mcp.core.annotation.McpModule;
import io.github.portaldalaran.kalimdor.framework.mcp.core.annotation.McpParam;
import io.github.portaldalaran.kalimdor.framework.mcp.core.annotation.RiskLevel;
import io.github.portaldalaran.kalimdor.framework.mcp.core.validation.McpArgumentValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.context.ApplicationContext;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 启动期扫描所有 {@code @McpModule} Bean，反射其 {@code @McpMapping} 方法，注册到 {@link McpMappingRegistry}。
 * <p>
 * 失败 fail-fast：命名违规、跨模块前缀错误、重名等都会让 Spring 启动失败。
 *
 * @author kalimdor
 */
@Slf4j
@RequiredArgsConstructor
public class McpModuleRegistrar implements SmartInitializingSingleton {

    private static final Pattern MODULE_PATTERN = Pattern.compile("^[a-z][a-z0-9_]{0,31}$");
    private static final Pattern TOOL_PATTERN = Pattern.compile("^[a-z][a-z0-9_]{0,63}$");
    private static final Pattern SCOPE_PATTERN = Pattern.compile("^(\\*|[a-z][a-z0-9_]*)(:[a-z0-9_*]+)*$");

    private final ApplicationContext applicationContext;
    private final McpMappingRegistry registry;
    private final McpProperties properties;
    private final ObjectMapper objectMapper;

    @Override
    public void afterSingletonsInstantiated() {
        if (!Boolean.TRUE.equals(properties.getEnabled())) {
            log.info("[McpModuleRegistrar] kalimdor.mcp.enabled=false, skip registration");
            return;
        }

        Map<String, Object> beans = applicationContext.getBeansWithAnnotation(McpModule.class);
        log.info("[McpModuleRegistrar] discovered {} @McpModule bean(s)", beans.size());

        // 同 module 下允许多个 Action 类（如 system 下并存 DictMcpAction + NotifyMessageMcpAction）。
        // Spring 返回的 Bean 顺序无强保证，这里按 (module, beanClassName) 排序，确保多次启动
        // tools/list 输出顺序稳定，方便客户端做 diff / 缓存。
        List<Map.Entry<String, Object>> sortedBeans = beans.entrySet().stream()
                .filter(e -> resolveModuleAnno(e) != null)
                .sorted(Comparator
                        .comparing((Map.Entry<String, Object> e) -> resolveModuleAnno(e).value())
                        .thenComparing(e -> AopUtils.getTargetClass(e.getValue()).getName()))
                .collect(Collectors.toList());

        // module -> (beanClassName -> toolNames)，用于注册结束后的分组摘要日志
        Map<String, Map<String, List<String>>> moduleBeanToolsLog = new LinkedHashMap<>();

        for (Map.Entry<String, Object> entry : sortedBeans) {
            Object bean = entry.getValue();
            Class<?> beanClass = AopUtils.getTargetClass(bean);
            McpModule moduleAnno = resolveModuleAnno(entry);
            String module = moduleAnno.value();
            validateModuleName(module, beanClass);

            // 同 Bean 内对方法按名字排序，避免 JVM 不同实现下 getMethods() 顺序漂移
            Method[] methods = beanClass.getMethods();
            Arrays.sort(methods, Comparator.comparing(Method::getName));

            List<String> registeredToolNames = new ArrayList<>();
            for (Method method : methods) {
                McpMapping mappingAnno = method.getAnnotation(McpMapping.class);
                if (mappingAnno == null) {
                    continue;
                }
                McpMappingDefinition def = buildDefinition(module, bean, method, mappingAnno);
                registry.register(def);
                registeredToolNames.add(def.getName());
            }

            log.info("[McpModuleRegistrar] module={} bean={} registered {} tool(s): {}",
                    module, beanClass.getSimpleName(), registeredToolNames.size(), registeredToolNames);

            moduleBeanToolsLog
                    .computeIfAbsent(module, k -> new LinkedHashMap<>())
                    .put(beanClass.getSimpleName(), registeredToolNames);
        }

        // 摘要日志：按 module 展开 bean 贡献情况，方便排查"哪个 Action 贡献了哪些 tool"
        moduleBeanToolsLog.forEach((module, beanMap) -> {
            String beansSummary = beanMap.entrySet().stream()
                    .map(e -> e.getKey() + "(" + e.getValue().size() + ")")
                    .collect(Collectors.joining(", "));
            int total = beanMap.values().stream().mapToInt(List::size).sum();
            log.info("[McpModuleRegistrar] module={} => beans=[{}], total={}",
                    module, beansSummary, total);
        });

        log.info("[McpModuleRegistrar] registration complete: modules={}, tools={}",
                registry.moduleNames().size(), registry.totalToolCount());
    }

    /**
     * 解析 Bean 上的 {@code @McpModule}，兼容 AOP 代理场景。
     */
    private McpModule resolveModuleAnno(Map.Entry<String, Object> entry) {
        Class<?> beanClass = AopUtils.getTargetClass(entry.getValue());
        McpModule moduleAnno = beanClass.getAnnotation(McpModule.class);
        if (moduleAnno == null) {
            // 走到 AOP 代理类时可能拿不到注解，回退到 Spring API
            moduleAnno = applicationContext.findAnnotationOnBean(entry.getKey(), McpModule.class);
        }
        return moduleAnno;
    }

    private void validateModuleName(String module, Class<?> beanClass) {
        if (!MODULE_PATTERN.matcher(module).matches()) {
            throw new IllegalStateException(String.format(
                    "[@McpModule] illegal module name '%s' on %s, must match %s",
                    module, beanClass.getName(), MODULE_PATTERN.pattern()));
        }
    }

    private McpMappingDefinition buildDefinition(String module, Object bean, Method method, McpMapping mappingAnno) {
        String toolName = mappingAnno.name();
        String expectedPrefix = module + "_";
        Class<?> beanClass = AopUtils.getTargetClass(bean);

        if (!TOOL_PATTERN.matcher(toolName).matches()) {
            throw new IllegalStateException(String.format(
                    "[@McpMapping] illegal name '%s' on %s#%s, must match %s",
                    toolName, beanClass.getName(), method.getName(), TOOL_PATTERN.pattern()));
        }
        if (!toolName.startsWith(expectedPrefix)) {
            throw new IllegalStateException(String.format(
                    "[@McpMapping] name '%s' on %s#%s must start with '%s' (module=%s)",
                    toolName, beanClass.getName(), method.getName(), expectedPrefix, module));
        }
        String scope = mappingAnno.scope();
        if (!scope.isEmpty() && !SCOPE_PATTERN.matcher(scope).matches()) {
            throw new IllegalStateException(String.format(
                    "[@McpMapping] illegal scope '%s' on tool '%s', must match %s",
                    scope, toolName, SCOPE_PATTERN.pattern()));
        }
        if (mappingAnno.superTenant() && !scope.contains("mcp:*")) {
            throw new IllegalStateException(String.format(
                    "[@McpMapping] tool '%s' declared superTenant=true but scope '%s' is not 'mcp:*'",
                    toolName, scope));
        }

        // 形参元数据
        List<McpMappingDefinition.ParamMeta> params = new ArrayList<>();
        Parameter[] parameters = method.getParameters();
        for (Parameter p : parameters) {
            McpParam paramAnno = p.getAnnotation(McpParam.class);
            params.add(McpMappingDefinition.ParamMeta.builder()
                    .name(p.getName())
                    .type(p.getType())
                    .parameter(p)
                    .description(paramAnno != null ? paramAnno.description() : null)
                    .required(paramAnno == null || paramAnno.required())
                    .build());
        }

        // 推导超时
        int timeout = mappingAnno.timeoutSeconds();
        if (timeout <= 0) {
            timeout = switch (mappingAnno.risk()) {
                case PRIVILEGED -> properties.getExecutor().getPrivilegedTimeoutSeconds();
                case DESTRUCTIVE -> properties.getExecutor().getDestructiveTimeoutSeconds();
                default -> properties.getExecutor().getSafeTimeoutSeconds();
            };
        }

        // 生成 inputSchema
        ObjectNode schema = buildInputSchema(params);

        return McpMappingDefinition.builder()
                .module(module)
                .name(toolName)
                .description(mappingAnno.description())
                .risk(mappingAnno.risk() == null ? RiskLevel.SAFE : mappingAnno.risk())
                .scope(scope)
                .permissions(mappingAnno.permission())
                .timeoutSeconds(timeout)
                .superTenant(mappingAnno.superTenant())
                .method(method)
                .bean(bean)
                .beanClassName(beanClass.getSimpleName())
                .methodName(method.getName())
                .params(params)
                .inputSchema(schema)
                .build();
    }

    /**
     * 简化版 JSON Schema 生成器：只识别基本类型，复杂类型一律降级为 {@code object}（不展开嵌套）。
     * <p>
     * 一期目标是能让 LLM 知道工具有哪些参数；完整 JsonSchema 推导留 Phase 2。
     */
    private ObjectNode buildInputSchema(List<McpMappingDefinition.ParamMeta> params) {
        ObjectNode schema = objectMapper.createObjectNode();
        schema.put("type", "object");
        // 单个业务对象会把整个 arguments 反序列化进去，schema 展开成表单字段
        if (params.size() == 1 && "object".equals(jsonSchemaType(params.get(0).getType()))
                && !params.get(0).getType().getName().startsWith("java.")) {
            if (params.get(0).getDescription() != null && !params.get(0).getDescription().isEmpty()) {
                schema.put("description", params.get(0).getDescription());
            }
            fillBeanSchema(schema, params.get(0).getType());
            return schema;
        }
        ObjectNode props = schema.putObject("properties");
        ArrayNode required = objectMapper.createArrayNode();
        for (McpMappingDefinition.ParamMeta meta : params) {
            ObjectNode prop = props.putObject(meta.getName());
            prop.put("type", jsonSchemaType(meta.getType()));
            if (meta.getDescription() != null && !meta.getDescription().isEmpty()) {
                prop.put("description", meta.getDescription());
            }
            if (meta.isRequired()) {
                required.add(meta.getName());
            }
        }
        if (required.size() > 0) {
            schema.set("required", required);
        }
        return schema;
    }

    /**
     * 把请求对象的字段写进 schema。标了非空注解的字段进入 required。
     */
    private void fillBeanSchema(ObjectNode schema, Class<?> type) {
        ObjectNode props = schema.putObject("properties");
        ArrayNode required = objectMapper.createArrayNode();
        Class<?> current = type;
        while (current != null && current != Object.class) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic() || props.has(field.getName())) {
                    continue;
                }
                ObjectNode prop = props.putObject(field.getName());
                prop.put("type", jsonSchemaType(field.getType()));
                applyStringLength(prop, field);
                String label = McpArgumentValidator.fieldLabel(field);
                if (label != null) {
                    prop.put("description", label);
                }
                if (McpArgumentValidator.isRequired(field)) {
                    required.add(field.getName());
                }
            }
            current = current.getSuperclass();
        }
        if (required.size() > 0) {
            schema.set("required", required);
        }
    }

    /**
     * 把字符串上的长度注解写进 schema，调用方在 tools/list 里就能看到上限。
     */
    private static void applyStringLength(ObjectNode prop, Field field) {
        Integer maxLength = McpArgumentValidator.maxLength(field);
        if (maxLength != null) {
            prop.put("maxLength", maxLength);
        }
        Integer minLength = McpArgumentValidator.minLength(field);
        if (minLength != null) {
            prop.put("minLength", minLength);
        }
    }

    private String jsonSchemaType(Class<?> type) {
        if (type == String.class) {
            return "string";
        }
        if (type == Boolean.class || type == boolean.class) {
            return "boolean";
        }
        if (Number.class.isAssignableFrom(type) || type.isPrimitive() && type != boolean.class && type != char.class) {
            // 简化：所有数值统一 number；如需 integer 单独区分可在后续扩展
            return "number";
        }
        if (type.isArray() || java.util.Collection.class.isAssignableFrom(type)) {
            return "array";
        }
        return "object";
    }
}
