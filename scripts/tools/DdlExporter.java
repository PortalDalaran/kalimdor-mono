import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * 从 DO 源码反推 MySQL 建表脚本。
 *
 * <p>用法（仓库根目录，需 JDK 22+ 的单文件源码执行）：
 * <pre>java scripts/tools/DdlExporter.java</pre>
 *
 * <p>扫描 {@code kalimdor-server/kalimdor-modules/**\/dal/dataobject/**\/*.java}，
 * 按模块输出到 {@code kalimdor-design/current/sql/{module}.sql}。
 * DO 字段变化后重跑本工具即可刷新脚本，不要手改生成结果。
 *
 * <p>sample 模块的建表脚本是手写的（含索引与菜单注释），故不在生成范围内。
 *
 * @author aohee@163.com
 */
public final class DdlExporter {

    /** 生成范围：模块目录名 -> 输出文件名 */
    private static final Map<String, String> MODULES = Map.of(
            "kalimdor-system", "system.sql",
            "kalimdor-infra", "infra.sql",
            "kalimdor-auth", "auth.sql");

    private static final Pattern TABLE_NAME =
            Pattern.compile("@TableName\\(\\s*(?:value\\s*=\\s*)?\"([^\"]+)\"");

    /** 字段：可选 Javadoc + 可选注解 + private 声明 */
    private static final Pattern FIELD = Pattern.compile(
            "(?:/\\*\\*(?<doc>.*?)\\*/\\s*)?(?<annos>(?:@\\w+(?:\\([^)]*\\))?\\s+)*)"
                    + "private\\s+(?<type>[\\w.<>,\\[\\]\\s]+?)\\s+(?<name>\\w+)\\s*;",
            Pattern.DOTALL);

    private static final Pattern EXPLICIT_COLUMN =
            Pattern.compile("@TableField\\(\\s*\"([^\"]+)\"\\s*\\)");

    public static void main(String[] args) throws IOException {
        Path root = Path.of("").toAbsolutePath();
        Path modules = root.resolve("kalimdor-server/kalimdor-modules");
        if (!Files.isDirectory(modules)) {
            throw new IllegalStateException("请在仓库根目录执行：" + modules + " 不存在");
        }

        Map<String, List<String>> output = new LinkedHashMap<>();
        MODULES.values().forEach(file -> output.put(file, new ArrayList<>()));

        try (Stream<Path> walk = Files.walk(modules)) {
            List<Path> dos = walk.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .filter(p -> p.toString().replace('\\', '/').contains("/dal/dataobject/"))
                    .filter(p -> !p.toString().replace('\\', '/').contains("/target/"))
                    .sorted()
                    .toList();
            for (Path p : dos) {
                String module = moduleOf(p);
                if (module == null) {
                    continue;
                }
                String ddl = toDdl(Files.readString(p, StandardCharsets.UTF_8));
                if (ddl != null) {
                    output.get(MODULES.get(module)).add(ddl);
                }
            }
        }

        Path sqlDir = root.resolve("kalimdor-design/current/sql");
        Files.createDirectories(sqlDir);
        for (Map.Entry<String, List<String>> e : output.entrySet()) {
            if (e.getValue().isEmpty()) {
                continue;
            }
            String header = """
                    -- %s 模块建表脚本
                    -- 由 scripts/tools/DdlExporter.java 从 DO 源码生成，请勿手改；DO 变更后重跑
                    -- MySQL 8+

                    SET NAMES utf8mb4;

                    """.formatted(e.getKey().replace(".sql", ""));
            Files.writeString(sqlDir.resolve(e.getKey()),
                    header + String.join("\n", e.getValue()), StandardCharsets.UTF_8);
            System.out.printf("wrote %s (%d tables)%n", e.getKey(), e.getValue().size());
        }
    }

    /** 判断 DO 属于哪个受支持模块 */
    private static String moduleOf(Path p) {
        String s = p.toString().replace('\\', '/');
        return MODULES.keySet().stream().filter(m -> s.contains("/" + m + "/")).findFirst().orElse(null);
    }

    /** 单个 DO 源码转 CREATE TABLE；非 DO（无 @TableName）或模板占位返回 null */
    private static String toDdl(String src) {
        Matcher tm = TABLE_NAME.matcher(src);
        if (!tm.find()) {
            return null;
        }
        String table = tm.group(1);
        if (table.contains("%")) {
            return null;
        }
        boolean tenant = src.contains("extends TenantBaseDO");
        boolean audit = tenant || src.contains("extends BaseDO");

        StringBuilder sb = new StringBuilder();
        sb.append("CREATE TABLE IF NOT EXISTS `").append(table).append("` (\n");

        List<String> cols = new ArrayList<>();
        String pk = null;
        int bodyStart = src.indexOf('{', tm.end());
        Matcher fm = FIELD.matcher(bodyStart < 0 ? src : src.substring(bodyStart));
        while (fm.find()) {
            String annos = nullToEmpty(fm.group("annos"));
            if (annos.contains("exist = false")) {
                continue;
            }
            String type = fm.group("type").trim();
            String name = fm.group("name");
            if (type.startsWith("static") || "serialVersionUID".equals(name)) {
                continue;
            }
            String column = column(annos, name);
            String comment = comment(fm.group("doc"));
            if (annos.contains("@TableId")) {
                pk = column;
                cols.add("  `%s` bigint NOT NULL AUTO_INCREMENT COMMENT '%s'"
                        .formatted(column, comment.isEmpty() ? "编号" : comment));
                continue;
            }
            cols.add("  `%s` %s DEFAULT NULL COMMENT '%s'".formatted(column, sqlType(type, name, annos), comment));
        }

        // 兜底：DO 未标 @TableId 但有 id 字段时，仍按自增主键处理
        if (pk == null) {
            for (int i = 0; i < cols.size(); i++) {
                if (cols.get(i).startsWith("  `id` ")) {
                    pk = "id";
                    cols.set(i, cols.get(i).replaceFirst("bigint DEFAULT NULL", "bigint NOT NULL AUTO_INCREMENT"));
                    break;
                }
            }
        }

        if (audit) {
            cols.add("  `creator` varchar(64) DEFAULT '' COMMENT '创建者'");
            cols.add("  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'");
            cols.add("  `updater` varchar(64) DEFAULT '' COMMENT '更新者'");
            cols.add("  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP "
                    + "ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'");
            cols.add("  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除'");
        }
        if (tenant) {
            cols.add("  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号'");
        }
        if (pk != null) {
            cols.add("  PRIMARY KEY (`" + pk + "`)");
        }

        sb.append(String.join(",\n", cols)).append("\n) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='")
                .append(classComment(src)).append("';\n");
        return sb.toString();
    }

    /** 列名：优先 @TableField("x")，否则驼峰转下划线 */
    private static String column(String annos, String field) {
        Matcher m = EXPLICIT_COLUMN.matcher(annos);
        if (m.find()) {
            return m.group(1);
        }
        return field.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase();
    }

    /** Java 类型 + 字段名 -> MySQL 列类型（长度按字段名语义估算，必要时人工调整） */
    private static String sqlType(String type, String field, String annos) {
        String t = type.replaceAll("\\s+", "");
        String f = field.toLowerCase();
        if (annos.contains("typeHandler")) {
            return "varchar(1024)"; // JSON 序列化字段
        }
        if (t.startsWith("Set<") || t.startsWith("List<") || t.startsWith("Map<") || t.startsWith("Collection<")) {
            return "varchar(1024)";
        }
        return switch (t) {
            case "Long", "long" -> "bigint";
            case "Integer", "int" -> "int";
            case "Short", "short" -> "smallint";
            case "Byte", "byte" -> "tinyint";
            case "Boolean", "boolean" -> "bit(1)";
            case "LocalDateTime", "Date", "LocalDate", "LocalTime" -> "datetime";
            case "BigDecimal" -> "decimal(18,2)";
            case "Double", "double", "Float", "float" -> "double";
            case "Duration" -> "bigint";
            case "byte[]" -> "longblob";
            case "String" -> stringType(f);
            default -> "varchar(255)";
        };
    }

    /** 字符串列长度：按字段语义分档，避免一律 varchar(255) */
    private static String stringType(String f) {
        if (f.contains("content") || f.contains("stack") || f.contains("params")
                || f.contains("result") || f.contains("body") || f.contains("detail")
                || f.contains("scopes") || f.contains("handler")) {
            return "text";
        }
        if (f.contains("url") || f.contains("avatar") || f.contains("icon") || f.contains("path")
                || f.contains("component") || f.contains("cover") || f.contains("image")
                || f.contains("domain") || f.contains("website")) {
            return "varchar(512)";
        }
        if (f.contains("remark") || f.contains("description") || f.contains("message")
                || f.contains("reason") || f.contains("title") || f.contains("nickname")) {
            return "varchar(500)";
        }
        if (f.equals("password") || f.contains("secret") || f.contains("token")) {
            return "varchar(256)";
        }
        if (f.contains("phone") || f.contains("mobile") || f.contains("ip")
                || f.contains("code") || f.contains("type") || f.contains("status")) {
            return "varchar(64)";
        }
        return "varchar(255)";
    }

    /** 类 Javadoc 首行作为表注释 */
    private static String classComment(String src) {
        Matcher m = Pattern.compile("/\\*\\*(.*?)\\*/\\s*(?:@\\w+[^\\n]*\\n\\s*)*@TableName", Pattern.DOTALL)
                .matcher(src);
        return m.find() ? comment(m.group(1)) : "";
    }

    /** Javadoc 块取首行中文说明，去掉 {@link} 与 <p> 之后的内容 */
    private static String comment(String doc) {
        if (doc == null) {
            return "";
        }
        for (String raw : doc.split("\n")) {
            String line = raw.trim().replaceFirst("^\\*+", "").trim();
            if (line.isEmpty() || line.startsWith("@") || line.startsWith("<p>")) {
                continue;
            }
            return line.replaceAll("\\{@link[^}]*}", "").replace("'", "").replace("\\", "").trim();
        }
        return "";
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    private DdlExporter() {
    }
}
