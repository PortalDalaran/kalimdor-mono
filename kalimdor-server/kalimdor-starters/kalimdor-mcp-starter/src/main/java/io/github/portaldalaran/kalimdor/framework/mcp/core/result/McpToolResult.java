package io.github.portaldalaran.kalimdor.framework.mcp.core.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Singular;

import java.util.ArrayList;
import java.util.List;

/**
 * MCP 工具返回值：由 {@link io.github.portaldalaran.kalimdor.framework.mcp.core.executor.McpMappingExecutor}
 * 组装为标准的 {@code content[]} + 轻量 {@code structuredContent}。
 * <p>
 * 适用于代码生成等「清单 + 大文件」场景：文本仅摘要，大块走 {@link McpToolResource}。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class McpToolResult {

    /**
     * {@code type=text} 的文本片段（建议为摘要，勿重复 structuredContent 全文）。
     */
    @Singular("textPart")
    private List<String> textParts;

    /**
     * {@code type=resource} 的资源列表。
     */
    @Singular
    private List<McpToolResource> resources;

    /**
     * 结构化元数据（清单、统计等），写入响应 {@code structuredContent}。
     */
    private Object structuredContent;

    /**
     * 是否为错误结果。
     */
    @Builder.Default
    private boolean error = false;

    public static McpToolResult ofTextAndStructured(String text, Object structured) {
        return McpToolResult.builder()
                .textPart(text)
                .structuredContent(structured)
                .build();
    }

    public List<String> safeTextParts() {
        return textParts != null ? textParts : List.of();
    }

    public List<McpToolResource> safeResources() {
        return resources != null ? resources : List.of();
    }
}
