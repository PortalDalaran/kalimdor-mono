package io.github.portaldalaran.kalimdor.codegen.mcp;

import io.github.portaldalaran.kalimdor.codegen.config.CodegenProperties;
import io.github.portaldalaran.kalimdor.codegen.core.CodegenResult;
import io.github.portaldalaran.kalimdor.codegen.core.GoldenSampleCodegen;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link CodegenMcpAction} 用配置的仓库根，留空则向上探测。
 *
 * @author aohee@163.com
 */
class CodegenMcpActionTest {

    @Test
    @DisplayName("仓库根留空时列出金样例模板")
    void blankRootListsTemplates() {
        CodegenMcpAction action = actionWithRoot("  ");

        assertFalse(action.listGoldenSample().isEmpty());
    }

    @Test
    @DisplayName("配置的仓库根不是本仓库时拒绝")
    void configuredRootMustBeRepo(@TempDir Path dir) {
        CodegenMcpAction action = actionWithRoot(dir.toString());

        assertThrows(IllegalStateException.class, action::listGoldenSample);
    }

    @Test
    @DisplayName("按配置的仓库根生成三端源码")
    void scaffoldUsesConfiguredRoot() {
        CodegenMcpAction action = actionWithRoot(GoldenSampleCodegen.detectRepoRoot().toString());

        CodegenResult result = action.scaffoldEntity(
                "demo", "DemoItem", "demo_item", "item", "演示内容", "1_002_001");

        assertTrue(result.menuSql().contains("demo:item:create"));
        assertTrue(result.files().keySet().stream().anyMatch(path -> path.endsWith("DemoItemController.java")));
        assertFalse(result.nextSteps().isEmpty());
    }

    private static CodegenMcpAction actionWithRoot(String repoRoot) {
        CodegenProperties properties = new CodegenProperties();
        properties.setRepoRoot(repoRoot);
        CodegenMcpAction action = new CodegenMcpAction();
        ReflectionTestUtils.setField(action, "codegenProperties", properties);
        return action;
    }
}
