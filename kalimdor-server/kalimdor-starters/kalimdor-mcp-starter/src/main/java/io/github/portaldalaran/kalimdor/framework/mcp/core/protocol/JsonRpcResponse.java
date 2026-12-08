package io.github.portaldalaran.kalimdor.framework.mcp.core.protocol;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * JSON-RPC 2.0 响应体。
 *
 * <p>{@code result} 与 {@code error} 互斥。
 *
 * @author kalimdor
 */
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class JsonRpcResponse {

    private String jsonrpc = "2.0";

    private JsonNode id;

    private Object result;

    private Error error;

    public static JsonRpcResponse success(JsonNode id, Object result) {
        JsonRpcResponse resp = new JsonRpcResponse();
        resp.setId(id);
        resp.setResult(result);
        return resp;
    }

    public static JsonRpcResponse error(JsonNode id, int code, String message) {
        return error(id, code, message, null);
    }

    public static JsonRpcResponse error(JsonNode id, int code, String message, Object data) {
        JsonRpcResponse resp = new JsonRpcResponse();
        resp.setId(id);
        Error err = new Error();
        err.setCode(code);
        err.setMessage(message);
        err.setData(data);
        resp.setError(err);
        return resp;
    }

    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Error {

        private int code;

        private String message;

        private Object data;
    }
}
