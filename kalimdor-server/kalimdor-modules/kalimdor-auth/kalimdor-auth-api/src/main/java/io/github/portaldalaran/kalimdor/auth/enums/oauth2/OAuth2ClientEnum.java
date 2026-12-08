package io.github.portaldalaran.kalimdor.auth.enums.oauth2;

import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * OAuth2 客户端枚举
 *
 * @author aohee@163.com
 */
@Getter
@AllArgsConstructor
public enum OAuth2ClientEnum implements BaseEnum<String, String> {

    /**
     * 默认客户端
     */
    DEFAULT("default", "默认客户端"),
    MCP("mcp", "AI客户端"),
    ;

    /**
     * 客户端ID
     */
    private final String code;

    /**
     * 描述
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
                .map(OAuth2ClientEnum::code)
                .toArray(String[]::new);
    }

}