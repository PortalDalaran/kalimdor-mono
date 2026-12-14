package io.github.portaldalaran.kalimdor.codegen.core;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link GoldenSampleCodegen} 用仓库里的范例做标识符替换。
 * 不连库：模板就是源码文件。
 *
 * @author aohee@163.com
 */
class GoldenSampleCodegenTest {

    private static final String CONTROLLER =
            "kalimdor-server/kalimdor-modules/kalimdor-demo/kalimdor-demo-biz/src/main/java/"
                    + "io/github/portaldalaran/kalimdor/demo/controller/admin/demo/DemoItemController.java";
    private static final String API = "kalimdor-admin-ui/src/api/demo/item/index.ts";
    private static final String MINI_SERVICE = "kalimdor-miniapp/services/demo.ts";
    private static final String ERROR_CODES =
            "kalimdor-server/kalimdor-modules/kalimdor-demo/kalimdor-demo-api/src/main/java/"
                    + "io/github/portaldalaran/kalimdor/demo/constants/ErrorCodeConstants.java";

    @Test
    @DisplayName("仓库根缺少 server 或 admin-ui 时拒绝")
    void rejectRoot(@TempDir Path dir) {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> new GoldenSampleCodegen(dir));
        assertTrue(ex.getMessage().contains("repoRoot"));
    }

    @Test
    @DisplayName("范例一个文件都没有时拒绝生成")
    void emptyTemplates(@TempDir Path dir) throws Exception {
        Files.createDirectories(dir.resolve("kalimdor-server"));
        Files.createDirectories(dir.resolve("kalimdor-admin-ui/src"));
        GoldenSampleCodegen codegen = new GoldenSampleCodegen(dir);

        assertTrue(codegen.listTemplateFiles().isEmpty());
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> codegen.generate(CodegenSpecTest.demo()));
        assertTrue(ex.getMessage().contains("模板文件"));
    }

    @Test
    @DisplayName("module 叫 sample 时拒绝，那是范例自己")
    void rejectSampleModule() {
        GoldenSampleCodegen codegen = new GoldenSampleCodegen(GoldenSampleCodegen.detectRepoRoot());
        CodegenSpec spec = new CodegenSpec("sample", "DemoItem", "demo_item", "item", "演示内容", "1_002_001");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> codegen.generate(spec));
        assertTrue(ex.getMessage().contains("sample"));
    }

    @Test
    @DisplayName("路径、权限、URL 和显示名按范例替换")
    void rewriteIdentifiers() {
        CodegenResult result = new GoldenSampleCodegen(GoldenSampleCodegen.detectRepoRoot())
                .generate(CodegenSpecTest.demo());

        assertTrue(result.files().containsKey(CONTROLLER));
        assertTrue(result.files().containsKey(API));
        assertTrue(result.files().containsKey(MINI_SERVICE));
        String controller = result.files().get(CONTROLLER);
        assertTrue(controller.contains("package io.github.portaldalaran.kalimdor.demo.controller.admin.demo;"));
        assertTrue(controller.contains("@RequestMapping(\"/demo/item\")"));
        assertTrue(controller.contains("demo:item:create"));
        assertTrue(controller.contains("class DemoItemController"));
        assertFalse(controller.contains("范例"));
        String parentPom = result.files().get("kalimdor-server/kalimdor-modules/kalimdor-demo/pom.xml");
        assertTrue(parentPom.contains("业务实体竖切"));
        assertFalse(parentPom.contains("范例"));
        String api = result.files().get(API);
        assertTrue(api.contains("export const entity = 'DemoItem'"));
        assertTrue(api.contains("// 实体名（useCrudSchemas 约定）"));
        assertFalse(api.contains("codegen / useCrudSchemas"));
        result.files().forEach((path, content) -> {
            assertFalse(content.contains("SampleItem"), path);
            assertFalse(content.contains("sample_item"), path);
            assertFalse(content.contains("sample:item"), path);
            assertFalse(content.contains("示例内容"), path);
            assertFalse(content.contains("范例"), path);
        });
    }

    @Test
    @DisplayName("错误码去掉会员三条，并改到新错误码段")
    void trimErrorCodes() {
        CodegenResult result = new GoldenSampleCodegen(GoldenSampleCodegen.detectRepoRoot())
                .generate(CodegenSpecTest.demo());

        String errors = result.files().get(ERROR_CODES);
        assertTrue(errors.contains("DEMO_ITEM_NOT_EXISTS"));
        assertTrue(errors.contains("1_002_001_001"));
        assertTrue(errors.contains("演示内容不存在"));
        assertTrue(errors.contains("段 1-002-001"));
        assertFalse(errors.contains("MEMBER_"));
        assertFalse(errors.contains("1_001_001"));
    }

    @Test
    @DisplayName("菜单 SQL 和待办带上新模块")
    void menuAndNextSteps() {
        CodegenResult result = new GoldenSampleCodegen(GoldenSampleCodegen.detectRepoRoot())
                .generate(CodegenSpecTest.demo());

        assertTrue(result.menuSql().contains("演示内容"));
        assertTrue(result.menuSql().contains("demo:item:query"));
        assertTrue(result.menuSql().contains("demo:item:delete"));
        assertTrue(result.menuSql().contains("demo/item/index"));
        assertTrue(result.menuSql().contains("'DemoItem'"));
        assertTrue(result.nextSteps().stream().anyMatch(step -> step.contains("kalimdor-demo-biz")));
        assertTrue(result.nextSteps().stream().anyMatch(step -> step.contains("1_002_001")));
    }

    @Test
    @DisplayName("模板清单用正斜杠，不含 target 和 member")
    void listTemplates() {
        var files = new GoldenSampleCodegen(GoldenSampleCodegen.detectRepoRoot()).listTemplateFiles();

        assertFalse(files.isEmpty());
        assertTrue(files.stream().anyMatch(path -> path.endsWith("SampleItemController.java")));
        assertTrue(files.stream().noneMatch(path -> path.contains("\\") || path.contains("/target/")));
        assertTrue(files.stream().noneMatch(path -> path.toLowerCase().contains("member")));
    }

    @Test
    @DisplayName("从模块目录向上能找到仓库根")
    void detectRepoRoot() {
        Path root = GoldenSampleCodegen.detectRepoRoot();

        assertTrue(Files.isDirectory(root.resolve("kalimdor-server")));
        assertTrue(Files.isDirectory(root.resolve("kalimdor-admin-ui/src")));
    }
}
