package io.github.portaldalaran.kalimdor.auth.enums.logger;

import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 登录日志的类型枚举
 *
 * @author aohee@163.com
 */
@Getter
@AllArgsConstructor
public enum LoginLogTypeEnum implements BaseEnum<Integer, String> {

    /**
     * 使用账号登录
     */
    LOGIN_USERNAME(100, "账号登录"),
    /**
     * 使用社交登录
     */
    LOGIN_SOCIAL(101, "社交登录"),
    /**
     * 使用手机登陆
     */
    LOGIN_MOBILE(103, "手机登陆"),
    /**
     * 使用短信登陆
     */
    LOGIN_SMS(104, "短信登陆"),

    /**
     * 自己主动登出
     */
    LOGOUT_SELF(200, "自主登出"),
    /**
     * 强制退出
     */
    LOGOUT_DELETE(202, "强制退出"),
    ;

    /**
     * 日志类型
     */
    private final Integer type;

    private final String desc;

    @Override
    public Integer code() {
        return this.type;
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
        return Arrays.stream(values()).mapToInt(LoginLogTypeEnum::code).boxed().toArray(Integer[]::new);
    }

    public static LoginLogTypeEnum valueOf(Integer value) {
        return Arrays.stream(values()).filter(e -> e.code().equals(value)).findFirst().orElse(null);
    }
}
