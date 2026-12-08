package io.github.portaldalaran.kalimdor.framework.mcp.controller.mcp;

import io.github.portaldalaran.kalimdor.framework.mcp.config.McpProperties;
import io.github.portaldalaran.kalimdor.framework.mcp.core.executor.McpMappingExecutor;
import io.github.portaldalaran.kalimdor.framework.mcp.core.protocol.JsonRpcErrorCode;
import io.github.portaldalaran.kalimdor.framework.mcp.core.protocol.JsonRpcRequest;
import io.github.portaldalaran.kalimdor.framework.mcp.core.protocol.JsonRpcResponse;
import io.github.portaldalaran.kalimdor.framework.mcp.core.registry.McpMappingRegistry;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.async.DeferredResult;

import java.util.Map;

/**
 * MCP 协议入口。
 * <p>
 * 路由：
 * <ul>
 *   <li>{@code POST /mcp-api/endpoint/{module}} 处理 JSON-RPC 请求（Streamable HTTP / 兼容裸 JSON-RPC）</li>
 *   <li>{@code GET  /mcp-api/endpoint/{module}} 一期返回简单 JSON 健康信息（Phase 2 升级为 SSE 流）</li>
 *   <li>{@code GET  /mcp-api/endpoint/.well-known} 返回服务发现元数据（不含模块与工具清单）</li>
 * </ul>
 *
 * <p>受 Spring Security {@code authenticated()} 保护（由 {@code McpAuthorizeRequestsCustomizer} 注入）。
 *
 * @author kalimdor
 * @todo 先放这里，后边迁移单独的mcp-module里
 */
@Slf4j
@RestController
@RequestMapping("/endpoint")
@RequiredArgsConstructor
public class McpEndpointController {

    private final McpMappingExecutor executor;

    private final McpMappingRegistry registry;

    private final McpProperties properties;

    @PostMapping(value = "/{module}", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public DeferredResult<JsonRpcResponse> dispatch(@PathVariable String module,
                                                    @RequestBody JsonRpcRequest req,
                                                    HttpServletRequest httpRequest) {
        long timeoutMs = (properties.getExecutor().getDestructiveTimeoutSeconds() + 5L) * 1000L;
        DeferredResult<JsonRpcResponse> deferred = new DeferredResult<>(timeoutMs);

        if (!registry.hasModule(module)) {
            deferred.setResult(JsonRpcResponse.error(req == null ? null : req.getId(),
                    JsonRpcErrorCode.INVALID_REQUEST,
                    "Unknown MCP module: " + module));
            return deferred;
        }

        // 兜底超时：DeferredResult 自身超时（极少触发，工具级超时已在 Executor 内处理）
        deferred.onTimeout(() -> deferred.setResult(JsonRpcResponse.error(
                req == null ? null : req.getId(),
                JsonRpcErrorCode.TIMEOUT,
                "Request handling timeout")));

        try {
            executor.dispatch(module, req, httpRequest, deferred);
        } catch (Exception ex) {
            log.error("[McpEndpointController] dispatch error module={}", module, ex);
            if (!deferred.isSetOrExpired()) {
                deferred.setResult(JsonRpcResponse.error(
                        req == null ? null : req.getId(),
                        JsonRpcErrorCode.INTERNAL_ERROR,
                        "Internal error: " + ex.getClass().getSimpleName()));
            }
        }
        return deferred;
    }

    /**
     * 模块健康信息。只返回数量与传输方式；类名和工具清单改为需登录的 {@code tools/list}。
     */
    @GetMapping(value = "/{module}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> moduleInfo(@PathVariable String module) {
        if (!registry.hasModule(module)) {
            return ResponseEntity.status(404).body(Map.of(
                    "error", "Unknown MCP module: " + module));
        }
        return ResponseEntity.ok(Map.of(
                "module", module,
                "toolCount", registry.getToolsByModule(module).size(),
                "transport", "streamable_http",
                "rpcEndpoint", "POST " + module));
    }

    /**
     * 服务发现：只返回入口元数据，不列模块名。工具清单走需登录的 {@code tools/list}。
     */
    @GetMapping(value = "/.well-known", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> wellKnown() {
        return Map.of(
                "serverName", properties.getServerName(),
                "serverVersion", properties.getServerVersion(),
                "protocolVersion", properties.getProtocolVersion(),
                "transport", "streamable_http",
                "rpcEndpoint", "POST /mcp-api/endpoint/{module}");
    }
}
