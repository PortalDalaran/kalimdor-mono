package io.github.portaldalaran.kalimdor.framework.mcp.core.protocol;

/**
 * MCP JSON-RPC 方法常量。
 *
 * @author kalimdor
 */
public final class McpMethodConstants {

    private McpMethodConstants() {}

    public static final String INITIALIZE = "initialize";

    public static final String INITIALIZED_NOTIFICATION = "notifications/initialized";

    public static final String TOOLS_LIST = "tools/list";

    public static final String TOOLS_CALL = "tools/call";

    public static final String PING = "ping";
}
