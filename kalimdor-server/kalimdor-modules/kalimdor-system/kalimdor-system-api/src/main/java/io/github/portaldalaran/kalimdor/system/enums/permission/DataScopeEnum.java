package io.github.portaldalaran.kalimdor.system.enums.permission;

import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 数据范围枚举类
 *
 * @author aohee@163.com
 */
@Getter
@AllArgsConstructor
public enum DataScopeEnum implements BaseEnum<Integer, String> {

    /**
     * 全部数据权限
     */
    ALL(1, "全部数据权限"),

    /**
     * 指定部门数据权限
     */
    DEPT_CUSTOM(2, "指定部门数据权限"),

    /**
     * 部门数据权限
     */
    DEPT_ONLY(3, "部门数据权限"),

    /**
     * 部门及以下数据权限
     */
    DEPT_AND_CHILD(4, "部门及以下数据权限"),

    /**
     * 仅本人数据权限
     */
    SELF(5, "仅本人数据权限"),
    ;

    /**
     * 范围编码
     */
    private final Integer code;

    /**
     * 范围描述
     */
    private final String desc;

    @Override
    public Integer code() {
        return this.code;
    }

    @Override
    public String desc() {
        return this.desc;
    }

    @Override
    public String getName() {
        return name();
    }

    @Override
    public Integer[] array() {
        return Arrays.stream(values())
                .mapToInt(DataScopeEnum::code)
                .boxed()
                .toArray(Integer[]::new);
    }

    public static DataScopeEnum valueOf(Integer value) {
        return Arrays.stream(values())
                .filter(e -> e.code().equals(value))
                .findFirst()
                .orElse(null);
    }
}
