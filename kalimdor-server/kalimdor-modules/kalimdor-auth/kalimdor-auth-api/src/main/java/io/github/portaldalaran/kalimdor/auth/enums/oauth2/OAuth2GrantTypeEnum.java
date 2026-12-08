package io.github.portaldalaran.kalimdor.auth.enums.oauth2;

import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * OAuth2 授权类型枚举
 *
 * @author aohee@163.com
 */
@Getter
@AllArgsConstructor
public enum OAuth2GrantTypeEnum implements BaseEnum<String, String> {

    /**
     * 密码模式
     */
    PASSWORD("password", "密码模式"),

    /**
     * 授权码模式
     */
    AUTHORIZATION_CODE("authorization_code", "授权码模式"),

    /**
     * 简化模式
     */
    IMPLICIT("implicit", "简化模式"),

    /**
     * 客户端模式
     */
    CLIENT_CREDENTIALS("client_credentials", "客户端模式"),

    /**
     * 刷新模式
     */
    REFRESH_TOKEN("refresh_token", "刷新模式"),
    ;

    /**
     * 授权类型
     */
    private final String code;

    /**
     * 类型描述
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
                .map(OAuth2GrantTypeEnum::code)
                .toArray(String[]::new);
    }

    public static OAuth2GrantTypeEnum getByType(String code) {
        return Arrays.stream(values())
                .filter(grantType -> grantType.getCode().equals(code))
                .findFirst().orElse(null);
    }
}
