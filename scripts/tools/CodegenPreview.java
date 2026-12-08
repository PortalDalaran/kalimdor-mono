import io.github.portaldalaran.kalimdor.codegen.core.CodegenResult;
import io.github.portaldalaran.kalimdor.codegen.core.CodegenSpec;
import io.github.portaldalaran.kalimdor.codegen.core.GoldenSampleCodegen;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * 不启服务预览 codegen 产物，和 MCP 工具 {@code codegen_scaffold_entity} 走同一套核心逻辑。
 *
 * <p>先构建一次后端（{@code mvn -q -DskipTests install}），然后在仓库根目录执行：
 * <pre>
 * java -cp kalimdor-server/kalimdor-modules/kalimdor-codegen/target/classes \
 *      scripts/tools/CodegenPreview.java demo DemoItem demo_item item 演示内容 1_002_001
 * </pre>
 *
 * <p>加 {@code --out <目录>} 把产物落到指定目录（不会写进仓库源码树），便于人工比对后再决定采用。
 *
 * @author aohee@163.com
 */
public final class CodegenPreview {

    public static void main(String[] args) throws Exception {
        if (args.length < 6) {
            System.err.println("用法: CodegenPreview <module> <Entity> <table> <resource> <显示名> <errorCodeGroup> "
                    + "[--out <目录>]");
            System.exit(1);
        }
        CodegenSpec spec = new CodegenSpec(args[0], args[1], args[2], args[3], args[4], args[5]);
        Path outDir = null;
        for (int i = 6; i < args.length - 1; i++) {
            if ("--out".equals(args[i])) {
                outDir = Path.of(args[i + 1]);
            }
        }

        GoldenSampleCodegen codegen = new GoldenSampleCodegen(GoldenSampleCodegen.detectRepoRoot());
        CodegenResult result = codegen.generate(spec);

        System.out.println("=== files (" + result.files().size() + ") ===");
        result.files().keySet().forEach(p -> System.out.println("  " + p));
        System.out.println();
        System.out.println("=== menu sql ===");
        System.out.println(result.menuSql());
        System.out.println("=== next steps ===");
        result.nextSteps().forEach(s -> System.out.println("  - " + s));

        if (outDir != null) {
            for (Map.Entry<String, String> file : result.files().entrySet()) {
                Path target = outDir.resolve(file.getKey());
                Files.createDirectories(target.getParent());
                Files.writeString(target, file.getValue(), StandardCharsets.UTF_8);
            }
            Files.writeString(outDir.resolve("menu.sql"), result.menuSql(), StandardCharsets.UTF_8);
            System.out.println();
            System.out.println("written to " + outDir.toAbsolutePath());
        }
    }

    private CodegenPreview() {
    }
}
