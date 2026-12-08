package io.github.portaldalaran.kalimdor.framework.mcp.controller.mcp;

import io.github.portaldalaran.kalimdor.framework.mcp.config.McpProperties;
import io.github.portaldalaran.kalimdor.framework.mcp.core.executor.McpMappingExecutor;
import io.github.portaldalaran.kalimdor.framework.mcp.core.protocol.JsonRpcErrorCode;
import io.github.portaldalaran.kalimdor.framework.mcp.core.protocol.JsonRpcRequest;
import io.github.portaldalaran.kalimdor.framework.mcp.core.protocol.JsonRpcResponse;
import io.github.portaldalaran.kalimdor.framework.mcp.core.registry.McpMappingDefinition;
import io.github.portaldalaran.kalimdor.framework.mcp.core.registry.McpMappingRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.context.request.async.DeferredResult;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

/**
 * {@link McpEndpointController} 切片：未知模块、交给执行器、执行失败不覆盖已写出的结果、健康信息与服务发现。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class McpEndpointControllerTest {

    private McpMappingExecutor executor;

    private McpMappingRegistry registry;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        executor = mock(McpMappingExecutor.class);
        registry = mock(McpMappingRegistry.class);
        McpProperties properties = new McpProperties();
        properties.getExecutor().setDestructiveTimeoutSeconds(1);
        mockMvc = standaloneSetup(new McpEndpointController(executor, registry, properties))
                .setMessageConverters(new MappingJackson2HttpMessageConverter(
                        Jackson2ObjectMapperBuilder.json().build()))
                .build();
    }

    @Test
    @DisplayName("未知模块直接返回非法请求，不调用执行器")
    void unknownModule() throws Exception {
        when(registry.hasModule("missing")).thenReturn(false);

        dispatch(post("/endpoint/missing")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"jsonrpc\":\"2.0\",\"id\":7,\"method\":\"ping\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.error.code").value(JsonRpcErrorCode.INVALID_REQUEST))
                .andExpect(jsonPath("$.error.message").value("Unknown MCP module: missing"));

        verify(executor, never()).dispatch(any(), any(), any(), any());
    }

    @Test
    @DisplayName("已知模块把请求交给执行器，并返回执行器写出的结果")
    void dispatchWritesExecutorResult() throws Exception {
        when(registry.hasModule("codegen")).thenReturn(true);
        doAnswer(invocation -> {
            JsonRpcRequest req = invocation.getArgument(1);
            DeferredResult<JsonRpcResponse> deferred = invocation.getArgument(3);
            deferred.setResult(JsonRpcResponse.success(req.getId(), Map.of("ok", true)));
            return null;
        }).when(executor).dispatch(eq("codegen"), any(), any(), any());

        dispatch(post("/endpoint/codegen")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"jsonrpc\":\"2.0\",\"id\":7,\"method\":\"ping\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.ok").value(true))
                .andExpect(jsonPath("$.error").doesNotExist());
    }

    @Test
    @DisplayName("执行器抛错且还没写出结果时返回内部错误")
    void dispatchFailure() throws Exception {
        when(registry.hasModule("codegen")).thenReturn(true);
        doThrow(new IllegalStateException("boom")).when(executor)
                .dispatch(eq("codegen"), any(), any(), any());

        dispatch(post("/endpoint/codegen")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"jsonrpc\":\"2.0\",\"id\":7,\"method\":\"ping\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.error.code").value(JsonRpcErrorCode.INTERNAL_ERROR))
                .andExpect(jsonPath("$.error.message").value("Internal error: IllegalStateException"));
    }

    @Test
    @DisplayName("执行器已经写出结果后再抛错，不覆盖原结果")
    void dispatchFailureKeepsResult() throws Exception {
        when(registry.hasModule("codegen")).thenReturn(true);
        doAnswer(invocation -> {
            JsonRpcRequest req = invocation.getArgument(1);
            DeferredResult<JsonRpcResponse> deferred = invocation.getArgument(3);
            deferred.setResult(JsonRpcResponse.success(req.getId(), Map.of("ok", true)));
            throw new IllegalStateException("late");
        }).when(executor).dispatch(eq("codegen"), any(), any(), any());

        dispatch(post("/endpoint/codegen")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"jsonrpc\":\"2.0\",\"id\":7,\"method\":\"ping\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.ok").value(true))
                .andExpect(jsonPath("$.error").doesNotExist());
    }

    @Test
    @DisplayName("未知模块的健康检查返回 404")
    void moduleInfoMissing() throws Exception {
        when(registry.hasModule("missing")).thenReturn(false);

        mockMvc.perform(get("/endpoint/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Unknown MCP module: missing"));
    }

    @Test
    @DisplayName("健康检查只返回工具数量和传输方式")
    void moduleInfo() throws Exception {
        when(registry.hasModule("codegen")).thenReturn(true);
        when(registry.getToolsByModule("codegen")).thenReturn(List.of(
                mock(McpMappingDefinition.class), mock(McpMappingDefinition.class)));

        mockMvc.perform(get("/endpoint/codegen"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.module").value("codegen"))
                .andExpect(jsonPath("$.toolCount").value(2))
                .andExpect(jsonPath("$.transport").value("streamable_http"))
                .andExpect(jsonPath("$.rpcEndpoint").value("POST codegen"));
    }

    @Test
    @DisplayName("服务发现只返回入口元数据，不列模块")
    void wellKnown() throws Exception {
        mockMvc.perform(get("/endpoint/.well-known"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.serverName").value("kalimdor-mcp"))
                .andExpect(jsonPath("$.serverVersion").value("0.0.1"))
                .andExpect(jsonPath("$.protocolVersion").value("2024-11-05"))
                .andExpect(jsonPath("$.transport").value("streamable_http"))
                .andExpect(jsonPath("$.rpcEndpoint").value("POST /mcp-api/endpoint/{module}"))
                .andExpect(jsonPath("$.modules").doesNotExist());
    }

    /**
     * POST 返回 {@link DeferredResult}，先等异步开始再取结果。
     */
    private ResultActions dispatch(org.springframework.test.web.servlet.RequestBuilder request) throws Exception {
        MvcResult started = mockMvc.perform(request).andExpect(request().asyncStarted()).andReturn();
        return mockMvc.perform(asyncDispatch(started));
    }
}
