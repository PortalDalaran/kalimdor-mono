package io.github.portaldalaran.kalimdor.framework.mcp.core.protocol;

/**
 * JSON-RPC 2.0 错误码 + MCP 自定义错误码。
 * <p>
 * 标准 JSON-RPC 错误码区间：[-32768, -32000]。
 * MCP 自定义错误码：业务相关使用 [-32099, -32000] 区段（保留 [-32999, -32100] 给协议未来扩展）。
 *
 * @author kalimdor
 */
public final class JsonRpcErrorCode {

    private JsonRpcErrorCode() {}

    // ---------------- 标准 JSON-RPC 2.0 错误码 ----------------

    /** 解析错误（请求体不是合法 JSON）。 */
    public static final int PARSE_ERROR = -32700;

    /** 请求格式不合法（缺少 jsonrpc/method 等字段）。 */
    public static final int INVALID_REQUEST = -32600;

    /** 方法不存在（method 不是 initialize / tools/list / tools/call / ping 之一）。 */
    public static final int METHOD_NOT_FOUND = -32601;

    /** 参数非法（未通过 inputSchema 校验）。 */
    public static final int INVALID_PARAMS = -32602;

    /** 服务端内部错误（兜底）。 */
    public static final int INTERNAL_ERROR = -32603;

    // ---------------- MCP 自定义错误码 ----------------

    /** Scope 不足（OAuth2 token 不包含工具要求的 scope）。 */
    public static final int UNAUTHORIZED_SCOPE = -32001;

    /** RBAC 权限不足（@PreAuthorize 等校验失败）。 */
    public static final int ACCESS_DENIED = -32002;

    /** 工具不存在或在当前 module 下不可见。 */
    public static final int TOOL_NOT_FOUND = -32003;

    /** 限流触发。 */
    public static final int RATE_LIMITED = -32004;

    /** 工具执行超时。 */
    public static final int TIMEOUT = -32005;

    /** 工具执行抛业务异常（ServiceException）。 */
    public static final int SERVICE_EXCEPTION = -32006;

    /** 跨租户工具未授权。 */
    public static final int TENANT_FORBIDDEN = -32007;
}
