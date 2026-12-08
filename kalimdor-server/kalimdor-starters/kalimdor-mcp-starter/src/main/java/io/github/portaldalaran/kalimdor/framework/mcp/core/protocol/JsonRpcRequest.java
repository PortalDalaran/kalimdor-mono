package io.github.portaldalaran.kalimdor.framework.mcp.core.protocol;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;

/**
 * JSON-RPC 2.0 请求体。
 * <p>
 * 字段：
 * <ul>
 *   <li>{@code jsonrpc} 固定为 "2.0"</li>
 *   <li>{@code id} 请求标识，可为 String / Number / null（notification 时为 null）</li>
 *   <li>{@code method} 方法名：initialize / tools/list / tools/call / ping</li>
 *   <li>{@code params} 方法参数，结构由 method 决定</li>
 * </ul>
 *
 * @author kalimdor
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class JsonRpcRequest {

    private String jsonrpc;

    private JsonNode id;

    private String method;

    private JsonNode params;
}
