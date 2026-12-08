package io.github.portaldalaran.kalimdor.codegen.core;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * 代码生成入参。
 *
 * <p>字段命名对齐金样例 `sample_item`：module=sample、entity=SampleItem、
 * table=sample_item、permissionPrefix=sample:item、displayName=示例内容。
 *
 * @param module         模块名，小写字母数字，如 {@code demo}
 * @param entity         实体名 PascalCase，如 {@code DemoItem}
 * @param table          表名 lower_snake_case，如 {@code demo_item}
 * @param resource       权限码与 URL 里的资源段，如 {@code item}
 * @param displayName    中文显示名，写进注释、菜单名与 Swagger，如 {@code 演示内容}
 * @param errorCodeGroup 错误码段，如 {@code 1_002_001}（须与既有模块不冲突）
 * @author aohee@163.com
 */
public record CodegenSpec(
        String module,
        String entity,
        String table,
        String resource,
        String displayName,
        String errorCodeGroup) {

    private static final Pattern MODULE = Pattern.compile("^[a-z][a-z0-9]{0,31}$");
    private static final Pattern ENTITY = Pattern.compile("^[A-Z][A-Za-z0-9]{0,63}$");
    private static final Pattern TABLE = Pattern.compile("^[a-z][a-z0-9_]{0,63}$");
    private static final Pattern RESOURCE = Pattern.compile("^[a-z][a-z0-9-]{0,31}$");
    private static final Pattern ERROR_CODE_GROUP = Pattern.compile("^\\d_\\d{3}_\\d{3}$");

    /**
     * 校验入参；不合约定直接抛异常，不做静默兜底，避免生出半对的代码。
     */
    public CodegenSpec {
        require(module != null && MODULE.matcher(module).matches(),
                "module 需匹配 ^[a-z][a-z0-9]{0,31}$，如 demo");
        require(entity != null && ENTITY.matcher(entity).matches(),
                "entity 需为 PascalCase，如 DemoItem");
        require(table != null && TABLE.matcher(table).matches(),
                "table 需为 lower_snake_case，如 demo_item");
        require(resource != null && RESOURCE.matcher(resource).matches(),
                "resource 需为小写短横线串，如 item");
        require(displayName != null && !displayName.isBlank(),
                "displayName 不能为空，它会写进注释、菜单名与接口文档");
        require(errorCodeGroup != null && ERROR_CODE_GROUP.matcher(errorCodeGroup).matches(),
                "errorCodeGroup 形如 1_002_001");
    }

    private static void require(boolean ok, String message) {
        if (!ok) {
            throw new IllegalArgumentException(message);
        }
    }

    /** 实体名首字母小写，如 demoItem */
    public String entityCamel() {
        return Character.toLowerCase(entity.charAt(0)) + entity.substring(1);
    }

    /** 实体名全大写下划线，如 DEMO_ITEM */
    public String entityUpperSnake() {
        return entity.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toUpperCase(Locale.ROOT);
    }

    /** 权限前缀，如 demo:item */
    public String permissionPrefix() {
        return module + ":" + resource;
    }

    /** 接口路径前缀，如 /demo/item */
    public String urlPath() {
        return "/" + module + "/" + resource;
    }
}
