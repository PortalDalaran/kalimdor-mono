package io.github.portaldalaran.kalimdor.codegen.mcp;

import io.github.portaldalaran.kalimdor.codegen.config.CodegenProperties;
import io.github.portaldalaran.kalimdor.codegen.core.CodegenResult;
import io.github.portaldalaran.kalimdor.codegen.core.CodegenSpec;
import io.github.portaldalaran.kalimdor.codegen.core.GoldenSampleCodegen;
import io.github.portaldalaran.kalimdor.framework.mcp.core.annotation.McpMapping;
import io.github.portaldalaran.kalimdor.framework.mcp.core.annotation.McpModule;
import io.github.portaldalaran.kalimdor.framework.mcp.core.annotation.McpParam;
import io.github.portaldalaran.kalimdor.framework.mcp.core.annotation.RiskLevel;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.List;

/**
 * Codegen MCP：按金样例产出新实体的三端源码。
 *
 * <p>工具名以 {@code codegen_} 开头。生成结果只是文本，由 Agent 自行落盘，
 * 因此风险等级为 SAFE；落盘后必须跑 {@code scripts/verify}。
 *
 * @author aohee@163.com
 */
@McpModule("codegen")
@Component
public class CodegenMcpAction {

    @Resource
    private CodegenProperties codegenProperties;

    /**
     * 列出金样例模板文件清单。
     *
     * @return 仓库相对路径列表
     */
    @McpMapping(
            name = "codegen_list_golden_sample",
            description = "List the golden-sample files that codegen uses as templates (repo-relative paths).",
            risk = RiskLevel.SAFE)
    @PreAuthorize("isAuthenticated()")
    public List<String> listGoldenSample() {
        return codegen().listTemplateFiles();
    }

    /**
     * 生成新实体的三端源码。
     *
     * @param module         模块名，小写，如 demo
     * @param entity         实体 PascalCase，如 DemoItem
     * @param table          表名，如 demo_item
     * @param resource       资源段，如 item
     * @param displayName    中文显示名，如 演示内容
     * @param errorCodeGroup 错误码段，如 1_002_001
     * @return 路径 → 源码，附菜单 SQL 与待办清单
     */
    @McpMapping(
            name = "codegen_scaffold_entity",
            description = "Generate a full three-tier vertical slice (server + admin-ui + miniapp) by renaming the "
                    + "kalimdor-sample golden sample. Returns repo-relative path->source, menu SQL and next steps.",
            risk = RiskLevel.SAFE)
    @PreAuthorize("isAuthenticated()")
    public CodegenResult scaffoldEntity(
            @McpParam(description = "module name lower-case, e.g. demo") String module,
            @McpParam(description = "entity PascalCase, e.g. DemoItem") String entity,
            @McpParam(description = "table name lower_snake_case, e.g. demo_item") String table,
            @McpParam(description = "resource segment used in permission code and URL, e.g. item") String resource,
            @McpParam(description = "Chinese display name written into comments and menu, e.g. 演示内容")
            String displayName,
            @McpParam(description = "error code group, e.g. 1_002_001") String errorCodeGroup) {
        CodegenSpec spec = new CodegenSpec(module, entity, table, resource, displayName, errorCodeGroup);
        return codegen().generate(spec);
    }

    /** 按配置或探测结果定位仓库根目录 */
    private GoldenSampleCodegen codegen() {
        String configured = codegenProperties.getRepoRoot();
        Path root = (configured == null || configured.isBlank())
                ? GoldenSampleCodegen.detectRepoRoot()
                : Path.of(configured);
        return new GoldenSampleCodegen(root);
    }
}
