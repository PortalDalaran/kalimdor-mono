package io.github.portaldalaran.kalimdor.auth.enums.logger;

import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 登录结果的枚举类
 *
 * @author aohee@163.com
 */
@Getter
@AllArgsConstructor
public enum LoginResultEnum implements BaseEnum<Integer, String> {

    /**
     * 登录成功
     */
    SUCCESS(0, "登录成功"),

    /**
     * 账号或密码不正确
     */
    BAD_CREDENTIALS(10, "账号或密码不正确"),

    /**
     * 用户被禁用
     */
    USER_DISABLED(20, "用户被禁用"),

    /**
     * 图片验证码不存在
     */
    CAPTCHA_NOT_FOUND(30, "验证码不存在"),

    /**
     * 图片验证码不正确
     */
    CAPTCHA_CODE_ERROR(31, "验证码不正确"),
    ;

    /**
     * 结果码
     */
    private final Integer code;

    /**
     * 结果描述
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
                .mapToInt(LoginResultEnum::code)
                .boxed()
                .toArray(Integer[]::new);
    }

    public static LoginResultEnum valueOf(Integer value) {
        return Arrays.stream(values())
                .filter(e -> e.code().equals(value))
                .findFirst()
                .orElse(null);
    }
}
