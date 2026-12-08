package io.github.portaldalaran.kalimdor.system.enums.permission;

import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 角色标识枚举
 *
 * @author aohee@163.com
 */
@Getter
@AllArgsConstructor
public enum RoleCodeEnum implements BaseEnum<String, String> {

    /**
     * 超级管理员
     */
    SUPER_ADMIN("super_admin", "超级管理员"),

    /**
     * 租户管理员
     */
    TENANT_ADMIN("tenant_admin", "租户管理员"),

    /**
     * CRM管理员
     */
    CRM_ADMIN("crm_admin", "CRM管理员"),
    ;

    /**
     * 角色编码
     */
    private final String code;

    /**
     * 角色描述
     */
    private final String desc;

    @Override
    public String code() {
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
    public String[] array() {
        return Arrays.stream(values())
                .map(RoleCodeEnum::code)
                .toArray(String[]::new);
    }


    public static boolean isSuperAdmin(String code) {
        return SUPER_ADMIN.code().equals(code);
    }
}
