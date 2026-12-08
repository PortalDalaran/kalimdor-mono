package io.github.portaldalaran.kalimdor.system.enums.permission;

import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 角色类型枚举
 *
 * @author aohee@163.com
 */
@Getter
@AllArgsConstructor
public enum RoleTypeEnum implements BaseEnum<Integer, String> {

    /**
     * 内置角色
     */
    SYSTEM(1, "内置角色"),

    /**
     * 自定义角色
     */
    CUSTOM(2, "自定义角色"),
    ;

    /**
     * 类型编码
     */
    private final Integer code;

    /**
     * 类型描述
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
                .mapToInt(RoleTypeEnum::code)
                .boxed()
                .toArray(Integer[]::new);
    }

    public static RoleTypeEnum valueOf(Integer value) {
        return Arrays.stream(values())
                .filter(e -> e.code().equals(value))
                .findFirst()
                .orElse(null);
    }
}
