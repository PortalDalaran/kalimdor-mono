package io.github.portaldalaran.kalimdor.framework.mcp.core.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * MCP {@code content[]} 中 {@code type=resource} 的资源块。
 * <p>
 * 二进制内容使用 {@link #blob}，由 {@link io.github.portaldalaran.kalimdor.framework.mcp.core.executor.McpMappingExecutor}
 * 编码为 Base64 写入响应。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class McpToolResource {

    /**
     * 资源 URI，如 {@code codegen://table/123/codegen.zip}。
     */
    private String uri;

    /**
     * MIME 类型，如 {@code application/zip}、{@code text/plain}。
     */
    private String mimeType;

    /**
     * 二进制内容（响应时转 Base64）。
     */
    private byte[] blob;

    /**
     * 文本资源内容（与 blob 二选一）。
     */
    private String text;
}
