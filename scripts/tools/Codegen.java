import io.github.portaldalaran.kalimdor.codegen.core.CodegenResult;
import io.github.portaldalaran.kalimdor.codegen.core.CodegenSpec;
import io.github.portaldalaran.kalimdor.codegen.core.GoldenSampleCodegen;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * 按范例替换标识符，产出新实体的三端源码。
 *
 * <p>先构建一次后端（{@code mvn -q -DskipTests install}），然后在仓库根目录执行：
 * <pre>
 * java -cp kalimdor-server/kalimdor-modules/kalimdor-codegen/target/classes \
 *      scripts/tools/Codegen.java demo DemoItem demo_item item 演示内容 1_002_001
 * </pre>
 *
 * <p>默认打印文件清单、菜单 SQL 与待办。加 {@code --out <目录>} 把源码写到该目录，不写进仓库源码树。
 *
 * @author aohee@163.com
 */
public final class Codegen {

    public static void main(String[] args) throws Exception {
        if (args.length < 6) {
            System.err.println("用法: Codegen <module> <Entity> <table> <resource> <显示名> <errorCodeGroup> "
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

    private Codegen() {
    }
}
