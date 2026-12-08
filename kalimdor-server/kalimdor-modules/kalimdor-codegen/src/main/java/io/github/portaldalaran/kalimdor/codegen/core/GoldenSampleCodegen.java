package io.github.portaldalaran.kalimdor.codegen.core;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * 以 kalimdor-sample 金样例源码为模板产出三端竖切代码。
 *
 * <p>不内置任何代码模板：模板就是仓库里的金样例本身，逐文件读出来做标识符替换。
 * 因此金样例改了写法，生成结果自动跟着改，不存在模板与样例漂移的问题。
 *
 * <p>本类只用 JDK API，不依赖 Spring，便于脱离容器验证。
 *
 * @author aohee@163.com
 */
public class GoldenSampleCodegen {

    /** 金样例的模块名，也是被替换掉的模板标识 */
    private static final String SAMPLE_MODULE = "sample";
    /** 金样例的实体名 */
    private static final String SAMPLE_ENTITY = "SampleItem";
    /** 金样例的资源段（权限码与 URL 的第二段） */
    private static final String SAMPLE_RESOURCE = "item";
    /** 金样例的中文显示名 */
    private static final String SAMPLE_DISPLAY_NAME = "示例内容";
    /** 金样例的错误码段 */
    private static final String SAMPLE_ERROR_CODE_GROUP = "1_001_001";

    /** 只在金样例里成立、抄到新模块会误导人的提示语：整段括注一并去掉 */
    private static final Pattern GOLDEN_SAMPLE_NOTE = Pattern.compile("（[^）]*金样例[^）]*）");
    /** 逐字替换的提示语 */
    private static final Map<String, String> SAMPLE_ONLY_HINTS = Map.of(
            "// 实体名（codegen / useCrudSchemas 约定）", "// 实体名（useCrudSchemas 约定）");

    /** 后端模板根：模块目录名 -> 是否需要按文件名过滤 */
    private static final String SERVER_MODULE_DIR = "kalimdor-server/kalimdor-modules/kalimdor-sample";
    private static final String ADMIN_UI_DIR = "kalimdor-admin-ui/src";
    private static final String MINIAPP_DIR = "kalimdor-miniapp";

    private final Path repoRoot;

    /**
     * @param repoRoot 仓库根目录，需包含 kalimdor-server 与 kalimdor-admin-ui
     */
    public GoldenSampleCodegen(Path repoRoot) {
        this.repoRoot = repoRoot.toAbsolutePath().normalize();
        if (!Files.isDirectory(this.repoRoot.resolve("kalimdor-server"))
                || !Files.isDirectory(this.repoRoot.resolve(ADMIN_UI_DIR))) {
            throw new IllegalStateException("repoRoot 不像 kalimdor 仓库根目录：" + this.repoRoot);
        }
    }

    /**
     * 生成新实体的三端源码。
     *
     * @param spec 生成入参
     * @return 仓库相对路径 → 源码，附菜单 SQL 与待办
     */
    public CodegenResult generate(CodegenSpec spec) {
        if (SAMPLE_MODULE.equals(spec.module())) {
            throw new IllegalArgumentException("module 不能叫 sample，那是金样例自己");
        }
        Map<String, String> files = new LinkedHashMap<>();
        for (Path source : collectTemplateFiles()) {
            String relative = relative(source);
            String content = read(source);
            if (relative.endsWith("ErrorCodeConstants.java")) {
                content = trimErrorCodes(content);
            }
            files.put(rewritePath(relative, spec), rewriteContent(content, spec));
        }
        if (files.isEmpty()) {
            throw new IllegalStateException("金样例模板文件一个都没找到，检查 repoRoot：" + repoRoot);
        }
        return new CodegenResult(files, menuSql(spec), nextSteps(spec));
    }

    /** 列出金样例模板文件清单（供 Agent 先看清要抄什么） */
    public List<String> listTemplateFiles() {
        return collectTemplateFiles().stream().map(this::relative).toList();
    }

    /**
     * 收集模板文件：后端取文件名含 SampleItem 的 + 模块三个 pom + 错误码常量，
     * 前端与小程序取 sample 目录整棵树。member 相关文件属于 auth 依赖示例，不参与实体生成。
     */
    private List<Path> collectTemplateFiles() {
        List<Path> result = new ArrayList<>();
        collect(repoRoot.resolve(SERVER_MODULE_DIR), p -> {
            String name = p.getFileName().toString();
            if (name.equals(".flattened-pom.xml")) {
                return false;
            }
            return name.equals("pom.xml")
                    || name.contains(SAMPLE_ENTITY)
                    || name.equals("ErrorCodeConstants.java");
        }, result);
        collect(repoRoot.resolve(ADMIN_UI_DIR).resolve("api").resolve(SAMPLE_MODULE), p -> true, result);
        collect(repoRoot.resolve(ADMIN_UI_DIR).resolve("views").resolve(SAMPLE_MODULE), p -> true, result);
        collect(repoRoot.resolve(MINIAPP_DIR).resolve("pages").resolve(SAMPLE_MODULE), p -> true, result);
        Path miniService = repoRoot.resolve(MINIAPP_DIR).resolve("services").resolve(SAMPLE_MODULE + ".ts");
        if (Files.isRegularFile(miniService)) {
            result.add(miniService);
        }
        return result;
    }

    private void collect(Path root, java.util.function.Predicate<Path> filter, List<Path> sink) {
        if (!Files.isDirectory(root)) {
            return;
        }
        try (Stream<Path> walk = Files.walk(root)) {
            walk.filter(Files::isRegularFile)
                    .filter(p -> !p.toString().replace('\\', '/').contains("/target/"))
                    .filter(filter)
                    .sorted()
                    .forEach(sink::add);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * 目标路径：把等于 sample / item 的路径段换成新模块与新资源，文件名里的 SampleItem 换成新实体。
     */
    private String rewritePath(String relative, CodegenSpec spec) {
        String[] segments = relative.split("/");
        List<String> rewritten = new ArrayList<>(segments.length);
        for (int i = 0; i < segments.length; i++) {
            String segment = segments[i];
            boolean last = i == segments.length - 1;
            if (segment.equals("kalimdor-" + SAMPLE_MODULE)) {
                segment = "kalimdor-" + spec.module();
            } else if (segment.startsWith("kalimdor-" + SAMPLE_MODULE + "-")) {
                segment = segment.replace("kalimdor-" + SAMPLE_MODULE + "-", "kalimdor-" + spec.module() + "-");
            } else if (segment.equals(SAMPLE_MODULE)) {
                segment = spec.module();
            } else if (segment.equals(SAMPLE_RESOURCE) && !last) {
                segment = spec.resource();
            } else if (last) {
                segment = segment
                        .replace(SAMPLE_ENTITY, spec.entity())
                        .replace(SAMPLE_MODULE + ".ts", spec.module() + ".ts");
            }
            rewritten.add(segment);
        }
        return String.join("/", rewritten);
    }

    /**
     * 内容替换：顺序敏感，先长后短，最后才处理裸 sample 词。
     */
    private String rewriteContent(String content, CodegenSpec spec) {
        String out = content
                .replace("kalimdor-" + SAMPLE_MODULE, "kalimdor-" + spec.module())
                .replace("kalimdor." + SAMPLE_MODULE, "kalimdor." + spec.module())
                .replace(SAMPLE_ENTITY, spec.entity())
                .replace(lowerFirst(SAMPLE_ENTITY), spec.entityCamel())
                .replace(upperSnake(SAMPLE_ENTITY), spec.entityUpperSnake())
                .replace(SAMPLE_MODULE + "_" + SAMPLE_RESOURCE, spec.table())
                .replace(SAMPLE_MODULE + ":" + SAMPLE_RESOURCE, spec.permissionPrefix())
                .replace("/" + SAMPLE_MODULE + "/" + SAMPLE_RESOURCE, spec.urlPath())
                .replace(SAMPLE_MODULE + "/" + SAMPLE_RESOURCE, spec.module() + "/" + spec.resource())
                .replace(SAMPLE_DISPLAY_NAME, spec.displayName())
                .replace(SAMPLE_ERROR_CODE_GROUP, spec.errorCodeGroup())
                .replace("段 " + SAMPLE_ERROR_CODE_GROUP.replace('_', '-').substring(0, 5) + "-xxx",
                        "段 " + spec.errorCodeGroup().replace('_', '-'))
                .replaceAll("\\b" + SAMPLE_MODULE + "\\b", spec.module());
        for (Map.Entry<String, String> hint : SAMPLE_ONLY_HINTS.entrySet()) {
            out = out.replace(hint.getKey(), hint.getValue());
        }
        return GOLDEN_SAMPLE_NOTE.matcher(out).replaceAll("");
    }

    /**
     * 错误码常量只保留实体自己那条：member 的三条属于金样例与 auth 的联动示例。
     */
    private String trimErrorCodes(String content) {
        List<String> kept = new ArrayList<>();
        String previous = "";
        for (String line : content.split("\n", -1)) {
            if (line.contains("MEMBER_")) {
                continue;
            }
            if (line.isBlank() && previous.isBlank()) {
                continue; // 删完 member 之后不留连续空行
            }
            kept.add(line);
            previous = line;
        }
        return String.join("\n", kept);
    }

    /**
     * 菜单与按钮权限脚本：父菜单编号由调用方在 SQL 里指定，跑一次即可。
     */
    private String menuSql(CodegenSpec spec) {
        String perm = spec.permissionPrefix();
        return """
                -- %s 菜单与按钮权限（跑一次；@parent_id 换成实际父目录编号，0 表示挂到根）
                SET @parent_id = 0;

                INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`)
                VALUES ('%s', '%s:query', 2, 100, @parent_id, '%s', '', '%s/%s/index', '%s', 0, b'1', b'1', b'0');
                SET @menu_id = LAST_INSERT_ID();

                INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`)
                VALUES
                  ('%s查询', '%s:query', 3, 1, @menu_id, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
                  ('%s新增', '%s:create', 3, 2, @menu_id, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
                  ('%s修改', '%s:update', 3, 3, @menu_id, '', '', NULL, NULL, 0, b'1', b'1', b'0'),
                  ('%s删除', '%s:delete', 3, 4, @menu_id, '', '', NULL, NULL, 0, b'1', b'1', b'0');
                """.formatted(
                spec.displayName(),
                spec.displayName(), perm, spec.resource(), spec.module(), spec.resource(), spec.entity(),
                spec.displayName(), perm,
                spec.displayName(), perm,
                spec.displayName(), perm,
                spec.displayName(), perm);
    }

    /** 落盘后仍需人工确认的事项 */
    private List<String> nextSteps(CodegenSpec spec) {
        return List.of(
                "把 kalimdor-%s-biz 加进 kalimdor-launcher/pom.xml 依赖，并在 kalimdor-modules/pom.xml 注册 kalimdor-%s"
                        .formatted(spec.module(), spec.module()),
                "按业务字段改 %sDO 与三个 VO，然后跑 java scripts/tools/DdlExporter.java 生成建表脚本"
                        .formatted(spec.entity()),
                "执行返回的 menuSql（先确认 @parent_id）",
                "确认 errorCodeGroup=%s 未与既有模块冲突".formatted(spec.errorCodeGroup()),
                "在 kalimdor-design/current/modules/ 新建 %s.md 并编 F 编号，README 表格加一行".formatted(spec.module()),
                "跑 scripts/verify 收口");
    }

    private String relative(Path file) {
        return repoRoot.relativize(file).toString().replace('\\', '/');
    }

    private String read(Path file) {
        try {
            return Files.readString(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("读模板失败：" + file, e);
        }
    }

    private static String lowerFirst(String s) {
        return Character.toLowerCase(s.charAt(0)) + s.substring(1);
    }

    private static String upperSnake(String s) {
        return s.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toUpperCase(Locale.ROOT);
    }

    /**
     * 从工作目录逐级向上找仓库根，供未配置 kalimdor.codegen.repo-root 时兜底。
     *
     * @return 仓库根目录
     */
    public static Path detectRepoRoot() {
        Path current = Path.of("").toAbsolutePath();
        for (Path p = current; p != null; p = p.getParent()) {
            if (Files.isDirectory(p.resolve("kalimdor-server")) && Files.isDirectory(p.resolve(ADMIN_UI_DIR))) {
                return p;
            }
        }
        throw new IllegalStateException("未找到仓库根目录，请配置 kalimdor.codegen.repo-root。查找起点：" + current
                + "，向上各级目录都不含 " + Arrays.toString(new String[]{"kalimdor-server", ADMIN_UI_DIR}));
    }
}
