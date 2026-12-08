package io.github.portaldalaran.kalimdor.framework.mcp.core.executor;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.github.portaldalaran.kalimdor.framework.core.exception.ServiceException;
import io.github.portaldalaran.kalimdor.framework.core.helper.AuthenticationHolder;
import io.github.portaldalaran.kalimdor.framework.core.pojo.LoginUser;
import io.github.portaldalaran.kalimdor.framework.mcp.config.McpProperties;
import io.github.portaldalaran.kalimdor.framework.mcp.core.annotation.RiskLevel;
import io.github.portaldalaran.kalimdor.framework.mcp.core.audit.McpAuditService;
import io.github.portaldalaran.kalimdor.framework.mcp.core.protocol.JsonRpcErrorCode;
import io.github.portaldalaran.kalimdor.framework.mcp.core.protocol.JsonRpcRequest;
import io.github.portaldalaran.kalimdor.framework.mcp.core.protocol.JsonRpcResponse;
import io.github.portaldalaran.kalimdor.framework.mcp.core.protocol.McpMethodConstants;
import io.github.portaldalaran.kalimdor.framework.mcp.core.registry.McpMappingDefinition;
import io.github.portaldalaran.kalimdor.framework.mcp.core.registry.McpMappingRegistry;
import io.github.portaldalaran.kalimdor.framework.mcp.core.result.McpToolResource;
import io.github.portaldalaran.kalimdor.framework.mcp.core.result.McpToolResult;
import io.github.portaldalaran.kalimdor.framework.mcp.core.security.McpRateLimiter;
import io.github.portaldalaran.kalimdor.framework.mcp.core.security.McpScopeChecker;
import io.github.portaldalaran.kalimdor.framework.mcp.core.validation.McpArgumentValidator;
import io.github.portaldalaran.kalimdor.framework.security.core.service.SecurityFrameworkService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.async.DeferredResult;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Base64;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.Collectors;

import static io.github.portaldalaran.kalimdor.framework.core.constant.ErrorCodeGlobalConstants.BAD_REQUEST;

/**
 * MCP JSON-RPC 调度核心：解析 method、找映射、校验、提交线程池、超时控制、审计。
 * <p>
 * 调度对象是启动期由 {@link McpMappingRegistry} 收集的 {@code @McpMapping} 方法 ——
 * 命名上保留 "Mapping" 强调与 Spring binding 层一致，调度逻辑对外仍按 MCP 协议的
 * {@code tools/call} 暴露。
 *
 * @author kalimdor
 */
@Slf4j
@RequiredArgsConstructor
public class McpMappingExecutor {

    /** 工具调用缺少菜单权限时返回给智能体的文案。 */
    private static final String NO_PERMISSION = "无权限";

    private final McpMappingRegistry registry;
    private final McpExecutors executors;
    private final McpScopeChecker scopeChecker;
    private final McpRateLimiter rateLimiter;
    private final McpAuditService auditService;
    private final McpProperties properties;
    private final ObjectMapper objectMapper;
    private final SecurityFrameworkService securityFrameworkService;
    private final Validator validator;
    /**
     * 非空时覆盖 initialize 里的服务名。同一套执行器服务多个入口时用它区分。
     */
    private final String serverNameOverride;

    /**
     * 处理 JSON-RPC 请求并把结果写入 {@link DeferredResult}。
     */
    public void dispatch(String module,
                         JsonRpcRequest req,
                         HttpServletRequest httpRequest,
                         DeferredResult<JsonRpcResponse> deferred) {
        if (req == null || req.getMethod() == null) {
            deferred.setResult(JsonRpcResponse.error(req == null ? null : req.getId(),
                    JsonRpcErrorCode.INVALID_REQUEST, "missing method"));
            return;
        }
        switch (req.getMethod()) {
            case McpMethodConstants.INITIALIZE -> handleInitialize(req, deferred);
            case McpMethodConstants.PING ->
                    deferred.setResult(JsonRpcResponse.success(req.getId(), objectMapper.createObjectNode()));
            case McpMethodConstants.TOOLS_LIST -> handleToolsList(module, req, deferred);
            case McpMethodConstants.TOOLS_CALL -> handleToolsCall(module, req, httpRequest, deferred);
            case McpMethodConstants.INITIALIZED_NOTIFICATION -> {
                // 通知类，无需响应
                deferred.setResult(null);
            }
            default -> deferred.setResult(JsonRpcResponse.error(req.getId(),
                    JsonRpcErrorCode.METHOD_NOT_FOUND,
                    "Method not found: " + req.getMethod()));
        }
    }

    // ---------------- initialize ----------------

    private void handleInitialize(JsonRpcRequest req, DeferredResult<JsonRpcResponse> deferred) {
        ObjectNode result = objectMapper.createObjectNode();
        result.put("protocolVersion", properties.getProtocolVersion());
        ObjectNode capabilities = result.putObject("capabilities");
        capabilities.putObject("tools").put("listChanged", false);
        ObjectNode serverInfo = result.putObject("serverInfo");
        serverInfo.put("name", serverNameOverride != null ? serverNameOverride : properties.getServerName());
        serverInfo.put("version", properties.getServerVersion());
        deferred.setResult(JsonRpcResponse.success(req.getId(), result));
    }

    // ---------------- tools/list ----------------

    private void handleToolsList(String module, JsonRpcRequest req, DeferredResult<JsonRpcResponse> deferred) {
        if (!registry.hasModule(module)) {
            deferred.setResult(JsonRpcResponse.error(req.getId(),
                    JsonRpcErrorCode.INVALID_REQUEST,
                    "Unknown MCP module: " + module));
            return;
        }
        LoginUser loginUser = AuthenticationHolder.getLoginUser();
        ArrayNode tools = objectMapper.createArrayNode();
        for (McpMappingDefinition def : registry.getToolsByModule(module)) {
            // scope 过滤：用户没 scope 的不暴露
            if (!scopeChecker.check(loginUser, def.getScope()) || !hasToolPermission(def)) {
                continue;
            }
            ObjectNode item = tools.addObject();
            item.put("name", def.getName());
            item.put("description", def.getDescription());
            item.set("inputSchema", def.getInputSchema());
        }
        ObjectNode result = objectMapper.createObjectNode();
        result.set("tools", tools);
        deferred.setResult(JsonRpcResponse.success(req.getId(), result));
    }

    // ---------------- tools/call ----------------

    private void handleToolsCall(String module,
                                 JsonRpcRequest req,
                                 HttpServletRequest httpRequest,
                                 DeferredResult<JsonRpcResponse> deferred) {
        JsonNode params = req.getParams();
        if (params == null || !params.hasNonNull("name")) {
            deferred.setResult(JsonRpcResponse.error(req.getId(),
                    JsonRpcErrorCode.INVALID_PARAMS,
                    "tools/call requires params.name"));
            return;
        }
        String toolName = params.get("name").asText();
        JsonNode arguments = params.has("arguments") ? params.get("arguments") : objectMapper.createObjectNode();

        McpMappingDefinition def = registry.findTool(module, toolName);
        if (def == null) {
            deferred.setResult(JsonRpcResponse.error(req.getId(),
                    JsonRpcErrorCode.TOOL_NOT_FOUND,
                    "Tool not found in module '" + module + "': " + toolName));
            return;
        }

        LoginUser loginUser = AuthenticationHolder.getLoginUser();

        // 菜单权限与网页同一套。有权限就执行；没有则返回「无权限」。空权限码只要登录即可。
        if (!hasToolPermission(def)) {
            auditService.audit(def, loginUser, arguments, httpRequest, 0L,
                    McpAuditService.Status.DENIED, JsonRpcErrorCode.ACCESS_DENIED,
                    NO_PERMISSION);
            deferred.setResult(JsonRpcResponse.error(req.getId(),
                    JsonRpcErrorCode.ACCESS_DENIED,
                    NO_PERMISSION));
            return;
        }

        // L2: scope 校验
        if (!scopeChecker.check(loginUser, def.getScope())) {
            auditService.audit(def, loginUser, arguments, httpRequest, 0L,
                    McpAuditService.Status.DENIED, JsonRpcErrorCode.UNAUTHORIZED_SCOPE,
                    "missing scope: " + def.getScope());
            deferred.setResult(JsonRpcResponse.error(req.getId(),
                    JsonRpcErrorCode.UNAUTHORIZED_SCOPE,
                    "Missing required scope: " + def.getScope()));
            return;
        }

        // 限流
        String clientKey = clientKeyOf(loginUser);
        if (!rateLimiter.tryAcquire(clientKey, def.getRisk())) {
            auditService.audit(def, loginUser, arguments, httpRequest, 0L,
                    McpAuditService.Status.RATE_LIMITED, JsonRpcErrorCode.RATE_LIMITED,
                    "rate limit exceeded");
            deferred.setResult(JsonRpcResponse.error(req.getId(),
                    JsonRpcErrorCode.RATE_LIMITED,
                    "Rate limit exceeded for risk=" + def.getRisk()));
            return;
        }

        ExecutorService pool = executors.forRisk(def.getRisk());
        long startNanos = System.nanoTime();
        try {
            Future<Object> future = submitToolReflect(def, arguments, pool);
            Object result;
            try {
                result = future.get(def.getTimeoutSeconds(), TimeUnit.SECONDS);
            } catch (TimeoutException te) {
                // 写入类工具可能已落库；不 interrupt，避免事务状态不确定后智能体盲目重试
                if (def.getRisk() == RiskLevel.SAFE) {
                    future.cancel(true);
                } else {
                    future.cancel(false);
                }
                long durMs = (System.nanoTime() - startNanos) / 1_000_000L;
                String timeoutMsg = def.getRisk() == RiskLevel.SAFE
                        ? "Tool execution timeout: " + def.getTimeoutSeconds() + "s"
                        : "Tool execution timeout: result unknown, query before retry";
                auditService.audit(def, loginUser, arguments, httpRequest, durMs,
                        McpAuditService.Status.TIMEOUT, JsonRpcErrorCode.TIMEOUT, timeoutMsg);
                deferred.setResult(JsonRpcResponse.error(req.getId(),
                        JsonRpcErrorCode.TIMEOUT, timeoutMsg));
                return;
            }

            long durMs = (System.nanoTime() - startNanos) / 1_000_000L;
            auditService.audit(def, loginUser, arguments, httpRequest, durMs,
                    McpAuditService.Status.SUCCESS, null, null);
            deferred.setResult(JsonRpcResponse.success(req.getId(), wrapToolResult(result)));

        } catch (RejectedExecutionException re) {
            long durMs = (System.nanoTime() - startNanos) / 1_000_000L;
            auditService.audit(def, loginUser, arguments, httpRequest, durMs,
                    McpAuditService.Status.RATE_LIMITED, JsonRpcErrorCode.RATE_LIMITED,
                    "thread pool saturated");
            deferred.setResult(JsonRpcResponse.error(req.getId(),
                    JsonRpcErrorCode.RATE_LIMITED,
                    "Thread pool saturated for risk=" + def.getRisk()));
        } catch (Exception ex) {
            handleInvocationException(req, def, loginUser, arguments, httpRequest, deferred, startNanos, ex);
        }
    }

    private void handleInvocationException(JsonRpcRequest req,
                                           McpMappingDefinition def,
                                           LoginUser loginUser,
                                           JsonNode arguments,
                                           HttpServletRequest httpRequest,
                                           DeferredResult<JsonRpcResponse> deferred,
                                           long startNanos,
                                           Throwable ex) {
        long durMs = (System.nanoTime() - startNanos) / 1_000_000L;
        Throwable root = ex;
        // 解开 ExecutionException / InvocationTargetException 包装
        while (root.getCause() != null && (root instanceof java.util.concurrent.ExecutionException
                || root instanceof InvocationTargetException)) {
            root = root.getCause();
        }
        if (root instanceof AccessDeniedException) {
            auditService.audit(def, loginUser, arguments, httpRequest, durMs,
                    McpAuditService.Status.DENIED, JsonRpcErrorCode.ACCESS_DENIED, NO_PERMISSION);
            deferred.setResult(JsonRpcResponse.error(req.getId(),
                    JsonRpcErrorCode.ACCESS_DENIED, NO_PERMISSION));
            return;
        }
        if (root instanceof ConstraintViolationException cve) {
            String message = cve.getConstraintViolations().stream()
                    .map(ConstraintViolation::getMessage)
                    .distinct()
                    .collect(Collectors.joining("；"));
            auditService.audit(def, loginUser, arguments, httpRequest, durMs,
                    McpAuditService.Status.FAIL, JsonRpcErrorCode.SERVICE_EXCEPTION, message);
            deferred.setResult(JsonRpcResponse.error(req.getId(),
                    JsonRpcErrorCode.SERVICE_EXCEPTION, message,
                    objectMapper.createObjectNode().put("bizCode", BAD_REQUEST.getCode())));
            return;
        }
        if (root instanceof ServiceException se) {
            auditService.audit(def, loginUser, arguments, httpRequest, durMs,
                    McpAuditService.Status.FAIL, JsonRpcErrorCode.SERVICE_EXCEPTION,
                    se.getCode() + " " + se.getMessage());
            deferred.setResult(JsonRpcResponse.error(req.getId(),
                    JsonRpcErrorCode.SERVICE_EXCEPTION,
                    se.getMessage(),
                    objectMapper.createObjectNode().put("bizCode", se.getCode())));
            return;
        }
        log.error("[McpMappingExecutor] tool '{}' invocation error", def.getName(), root);
        auditService.audit(def, loginUser, arguments, httpRequest, durMs,
                McpAuditService.Status.FAIL, JsonRpcErrorCode.INTERNAL_ERROR,
                root.getClass().getSimpleName() + ": " + root.getMessage());
        deferred.setResult(JsonRpcResponse.error(req.getId(),
                JsonRpcErrorCode.INTERNAL_ERROR,
                "Internal error: " + root.getClass().getSimpleName()));
    }

    /**
     * 在线程池中执行工具反射调用，并恢复与 Tomcat 请求线程一致的 Web / Security 上下文。
     * <p>
     * {@link RequestContextHolder} 默认不随 {@link ExecutorService} 传递，导致
     * {@link AuthenticationHolder#getRequest()} 等在工具内为 null；此处从提交线程捕获并在 worker 内 set。
     */
    private Future<Object> submitToolReflect(McpMappingDefinition def, JsonNode arguments, ExecutorService pool) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        return pool.submit(() -> {
            RequestAttributes previousAttributes = RequestContextHolder.getRequestAttributes();
            SecurityContext previousContext = SecurityContextHolder.getContext();
            try {
                SecurityContext ctx = SecurityContextHolder.createEmptyContext();
                ctx.setAuthentication(authentication);
                SecurityContextHolder.setContext(ctx);
                if (requestAttributes != null) {
                    RequestContextHolder.setRequestAttributes(requestAttributes, false);
                }
                return reflectInvoke(def, arguments);
            } finally {
                SecurityContextHolder.setContext(previousContext);
                RequestContextHolder.setRequestAttributes(previousAttributes, false);
            }
        });
    }

    /**
     * 反射调用工具方法。
     * <p>
     * 参数解析规则：
     * <ol>
     *   <li>形参为 0 → 直接调用</li>
     *   <li>形参 = 1 且类型不是 String/Number/Boolean/集合 → 把整个 arguments 当作该 POJO 反序列化（兼容 Spring 风格 VO）</li>
     *   <li>否则按形参名从 arguments 中取每个字段并按 type 反序列化</li>
     * </ol>
     */
    private Object reflectInvoke(McpMappingDefinition def, JsonNode arguments) throws Exception {
        Method method = def.getMethod();
        method.setAccessible(true);
        List<McpMappingDefinition.ParamMeta> metas = def.getParams();
        Object[] args;
        if (metas.isEmpty()) {
            args = new Object[0];
        } else if (metas.size() == 1 && !isPrimitiveLike(metas.get(0).getType())) {
            JsonNode body = arguments == null || arguments.isNull() ? objectMapper.createObjectNode() : arguments;
            Object bean = treeToParamValue(body, metas.get(0));
            McpArgumentValidator.validate(validator, bean);
            args = new Object[]{bean};
        } else {
            args = new Object[metas.size()];
            for (int i = 0; i < metas.size(); i++) {
                McpMappingDefinition.ParamMeta m = metas.get(i);
                JsonNode v = arguments != null ? arguments.get(m.getName()) : null;
                if (v == null || v.isNull()) {
                    if (m.isRequired() && !m.getType().isPrimitive()) {
                        String label = m.getDescription() == null || m.getDescription().isBlank()
                                ? m.getName() : m.getDescription();
                        throw new ServiceException(BAD_REQUEST.getCode(), label + "不能为空");
                    }
                    args[i] = defaultValue(m.getType());
                } else {
                    args[i] = treeToParamValue(v, m);
                    if (!isPrimitiveLike(m.getType())) {
                        McpArgumentValidator.validate(validator, args[i]);
                    }
                }
            }
        }
        return method.invoke(def.getBean(), args);
    }

    /**
     * 按方法形参的完整声明类型反序列化，保留 List / Map 的泛型。
     */
    private Object treeToParamValue(JsonNode node, McpMappingDefinition.ParamMeta meta) throws Exception {
        JavaType javaType = objectMapper.getTypeFactory().constructType(meta.getParameter().getParameterizedType());
        return objectMapper.readerFor(javaType).readValue(node);
    }

    /**
     * 工具声明了权限码时，当前登录人必须具备其中任一码。
     */
    private boolean hasToolPermission(McpMappingDefinition def) {
        String[] permissions = def.getPermissions();
        if (permissions == null || permissions.length == 0) {
            return true;
        }
        return securityFrameworkService.hasAnyPermissions(permissions);
    }

    private static boolean isPrimitiveLike(Class<?> type) {
        return type.isPrimitive() || type == String.class
                || Number.class.isAssignableFrom(type)
                || type == Boolean.class
                || type.isArray()
                || java.util.Collection.class.isAssignableFrom(type)
                || java.util.Map.class.isAssignableFrom(type);
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) return false;
        if (type == int.class || type == short.class || type == byte.class) return 0;
        if (type == long.class) return 0L;
        if (type == float.class) return 0F;
        if (type == double.class) return 0D;
        if (type == char.class) return '\0';
        return null;
    }

    /**
     * 把工具返回值包装成 MCP 标准的 {@code content} 数组。
     * <p>
     * Cursor 要求 structuredContent 为 JSON 对象；List 和数组包装为 {@code {"items": [...]}}。
     * 返回 {@link McpToolResult} 时按 text / resource 分片，structuredContent 只放轻量元数据。
     */
    private ObjectNode wrapToolResult(Object result) {
        if (result instanceof McpToolResult mcpToolResult) {
            return wrapMcpToolResult(mcpToolResult);
        }
        return wrapPlainToolResult(result);
    }

    private ObjectNode wrapMcpToolResult(McpToolResult mcpToolResult) {
        ObjectNode wrapper = objectMapper.createObjectNode();
        ArrayNode content = wrapper.putArray("content");
        long maxBytes = properties.getToolResult().getMaxResourceBytes();

        for (String text : mcpToolResult.safeTextParts()) {
            if (text == null || text.isBlank()) {
                continue;
            }
            ObjectNode part = content.addObject();
            part.put("type", "text");
            part.put("text", text);
        }

        for (McpToolResource resource : mcpToolResult.safeResources()) {
            ObjectNode part = content.addObject();
            part.put("type", "resource");
            ObjectNode resourceNode = part.putObject("resource");
            if (resource.getUri() != null) {
                resourceNode.put("uri", resource.getUri());
            }
            if (resource.getMimeType() != null) {
                resourceNode.put("mimeType", resource.getMimeType());
            }
            if (resource.getBlob() != null) {
                if (resource.getBlob().length > maxBytes) {
                    log.warn("[McpMappingExecutor] resource blob omitted: {} bytes > max {}",
                            resource.getBlob().length, maxBytes);
                    ObjectNode omit = content.addObject();
                    omit.put("type", "text");
                    omit.put("text", "Resource omitted: blob size " + resource.getBlob().length
                            + " exceeds max " + maxBytes);
                    continue;
                }
                resourceNode.put("blob", Base64.getEncoder().encodeToString(resource.getBlob()));
            } else if (resource.getText() != null) {
                resourceNode.put("text", resource.getText());
            }
        }

        if (content.isEmpty()) {
            ObjectNode part = content.addObject();
            part.put("type", "text");
            part.put("text", "");
        }

        wrapper.put("isError", mcpToolResult.isError());
        if (mcpToolResult.getStructuredContent() != null) {
            wrapper.set("structuredContent", toStructuredContent(mcpToolResult.getStructuredContent()));
        }
        return wrapper;
    }

    private ObjectNode wrapPlainToolResult(Object result) {
        ObjectNode wrapper = objectMapper.createObjectNode();
        ArrayNode content = wrapper.putArray("content");
        ObjectNode part = content.addObject();
        part.put("type", "text");
        try {
            String text = objectMapper.writeValueAsString(result);
            part.put("text", text);
        } catch (Exception e) {
            part.put("text", String.valueOf(result));
        }
        wrapper.put("isError", false);
        wrapper.set("structuredContent", toStructuredContent(result));
        return wrapper;
    }

    /**
     * 将工具返回值转为 Cursor 兼容的 structuredContent（必须为 JSON 对象）。
     */
    private JsonNode toStructuredContent(Object result) {
        if (result == null) {
            return objectMapper.createObjectNode();
        }
        if (result instanceof Collection<?> collection) {
            ObjectNode node = objectMapper.createObjectNode();
            node.set("items", objectMapper.valueToTree(collection));
            return node;
        }
        if (result.getClass().isArray()) {
            ObjectNode node = objectMapper.createObjectNode();
            node.set("items", objectMapper.valueToTree(result));
            return node;
        }
        JsonNode tree = objectMapper.valueToTree(result);
        if (tree.isObject()) {
            return tree;
        }
        ObjectNode node = objectMapper.createObjectNode();
        node.set("value", tree);
        return node;
    }

    private String clientKeyOf(LoginUser loginUser) {
        if (loginUser == null || loginUser.getId() == null) {
            return "anon";
        }
        // 当前以 userId 作为 client 维度；OAuth2Client 信息暂不在 LoginUser 中，Phase 2 引入
        return "u:" + loginUser.getId();
    }
}
