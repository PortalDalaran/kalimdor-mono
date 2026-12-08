package io.github.portaldalaran.kalimdor.infra.enums.sms;

import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 用户短信验证码发送场景的枚举
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum SmsSceneEnum implements BaseEnum<Integer, String> {

    MEMBER_LOGIN(1, "user-sms-login", "会员用户 - 手机号登陆"),
    MEMBER_UPDATE_MOBILE(2, "user-update-mobile", "会员用户 - 修改手机"),
    MEMBER_UPDATE_PASSWORD(3, "user-update-password", "会员用户 - 修改密码"),
    MEMBER_RESET_PASSWORD(4, "user-reset-password", "会员用户 - 忘记密码"),

    /** 小程序登录验证码（登录接口未注册则自动建档，仍用本场景） */
    MINIAPP_LOGIN(11, "miniapp-sms-login", "小程序登录验证码"),
    /** 小程序显式注册 */
    MINIAPP_REGISTER(12, "miniapp-sms-register", "小程序注册验证码"),
    /** 小程序绑定 / 改绑手机 */
    MINIAPP_BIND(13, "miniapp-sms-bind", "小程序绑定手机"),
    /** 小程序找回密码 */
    MINIAPP_RESET_PASSWORD(14, "miniapp-sms-reset-pwd", "小程序找回密码"),

    ADMIN_MEMBER_LOGIN(21, "admin-sms-login", "后台用户 - 手机号登录"),
    ADMIN_MEMBER_REGISTER(22, "admin-sms-register", "后台用户 - 手机号注册"),
    ADMIN_MEMBER_RESET_PASSWORD(23, "admin-reset-password", "后台用户 - 忘记密码");

    /**
     * 验证场景的编号
     */
    private final Integer code;
    /**
     * 模版编码
     */
    private final String templateCode;
    /**
     * 描述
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
        return Arrays.stream(values()).mapToInt(SmsSceneEnum::code).boxed().toArray(Integer[]::new);
    }

    public static SmsSceneEnum valueOf(Integer value) {
        return Arrays.stream(values()).filter(e -> e.code().equals(value)).findFirst().orElse(MEMBER_LOGIN);
    }

    /**
     * 是否为小程序端短信场景（11–14）。小程序发码接口只允许这些编号，避免误发后台模板。
     *
     * @param scene 场景编号
     * @return true 表示登录 / 注册 / 绑手机 / 找回密码之一
     */
    public static boolean isMiniappScene(Integer scene) {
        return MINIAPP_LOGIN.code.equals(scene)
                || MINIAPP_REGISTER.code.equals(scene)
                || MINIAPP_BIND.code.equals(scene)
                || MINIAPP_RESET_PASSWORD.code.equals(scene);
    }

}
