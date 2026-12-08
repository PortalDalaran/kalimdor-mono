package io.github.portaldalaran.kalimdor.framework.mcp.core.registry;

import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MCP 映射（{@code @McpMapping}）注册中心。
 * <p>
 * 启动期由 {@link McpModuleRegistrar} 调用 {@link #register(McpMappingDefinition)} 完成填充，
 * 运行期只读。一条映射对应 MCP 协议层暴露的一个 tool。
 *
 * @author kalimdor
 */
@Slf4j
public class McpMappingRegistry {

    /**
     * module -> (toolName -> definition)。LinkedHashMap 保持注册顺序，方便 tools/list 输出稳定。
     */
    private final Map<String, Map<String, McpMappingDefinition>> moduleToTools = new ConcurrentHashMap<>();

    /**
     * 全量 toolName -> definition，用于检测重名。
     */
    private final Map<String, McpMappingDefinition> allTools = new ConcurrentHashMap<>();

    public synchronized void register(McpMappingDefinition def) {
        Objects.requireNonNull(def, "mapping definition must not be null");
        Objects.requireNonNull(def.getModule(), "module must not be null");
        Objects.requireNonNull(def.getName(), "tool name must not be null");

        if (allTools.containsKey(def.getName())) {
            McpMappingDefinition exist = allTools.get(def.getName());
            // 多 Bean 同 module 撞名时，原先错误信息退化成 "module=system and module=system"
            // 看不出冲突的具体 Action 类。这里把 beanClassName + methodName 一并带出，
            // 让 Spring 启动失败 stack 上能直接看到是哪两个 Action 的同名 @McpMapping。
            throw new IllegalStateException(String.format(
                    "[McpMappingRegistry] duplicate tool name '%s' first registered by %s#%s (module=%s), "
                            + "now attempted by %s#%s (module=%s)",
                    def.getName(),
                    safeBean(exist), safeMethod(exist), exist.getModule(),
                    safeBean(def), safeMethod(def), def.getModule()));
        }

        moduleToTools.computeIfAbsent(def.getModule(), k -> new LinkedHashMap<>())
                .put(def.getName(), def);
        allTools.put(def.getName(), def);
        log.info("[McpMappingRegistry] registered tool name={} module={} risk={} scope={} from {}#{}",
                def.getName(), def.getModule(), def.getRisk(), def.getScope(),
                safeBean(def), safeMethod(def));
    }

    private static String safeBean(McpMappingDefinition def) {
        return def.getBeanClassName() == null ? "<unknown-bean>" : def.getBeanClassName();
    }

    private static String safeMethod(McpMappingDefinition def) {
        return def.getMethodName() == null ? "<unknown-method>" : def.getMethodName();
    }

    public Collection<McpMappingDefinition> getToolsByModule(String module) {
        Map<String, McpMappingDefinition> tools = moduleToTools.get(module);
        return tools == null ? Collections.emptyList() : tools.values();
    }

    public McpMappingDefinition findTool(String module, String toolName) {
        Map<String, McpMappingDefinition> tools = moduleToTools.get(module);
        if (tools == null) {
            return null;
        }
        return tools.get(toolName);
    }

    public boolean hasModule(String module) {
        return moduleToTools.containsKey(module);
    }

    public Set<String> moduleNames() {
        return Collections.unmodifiableSet(moduleToTools.keySet());
    }

    public int totalToolCount() {
        return allTools.size();
    }

    /**
     * 按 Bean 类名分组返回某个 module 下的工具，用于运维诊断接口展示
     * "哪些 Action 类各自贡献了哪些 tool"。
     * <p>
     * 返回 {@link LinkedHashMap} 保持注册顺序（{@link McpModuleRegistrar} 已按类名排序），
     * 多次调用结果稳定。
     *
     * @param module 模块名
     * @return beanClassName -> 该 Bean 下的工具定义列表；module 不存在时返回空 Map
     */
    public Map<String, List<McpMappingDefinition>> getToolsGroupedByBean(String module) {
        Map<String, McpMappingDefinition> tools = moduleToTools.get(module);
        if (tools == null || tools.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, List<McpMappingDefinition>> grouped = new LinkedHashMap<>();
        for (McpMappingDefinition def : tools.values()) {
            String beanKey = def.getBeanClassName() == null ? "<unknown-bean>" : def.getBeanClassName();
            grouped.computeIfAbsent(beanKey, k -> new ArrayList<>()).add(def);
        }
        return grouped;
    }
}
