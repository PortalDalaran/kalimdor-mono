package io.github.portaldalaran.kalimdor.auth.controller.miniapp.auth.vo;

import io.github.portaldalaran.kalimdor.framework.core.validation.Mobile;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

/**
 * 小程序 - 微信登录 Request VO
 *
 * @author aohee@163.com
 */
@Data
public class MiniappAuthWechatLoginReqVO {

    /**
     * {@code wx.login} 返回的临时登录凭证
     */
    @NotEmpty(message = "微信 code 不能为空")
    private String code;

    /**
     * 绑定用的手机号（与 smsCode 成对传入）
     */
    @Mobile
    private String mobile;

    /**
     * 绑定用的短信验证码（场景 {@link io.github.portaldalaran.kalimdor.infra.enums.sms.SmsSceneEnum#MINIAPP_BIND}）
     */
    private String smsCode;

    /**
     * 微信 {@code getPhoneNumber} 返回的 phoneCode，与 {@code code} 同时传入即可一次登录并按手机号更新账号
     */
    private String phoneCode;
}
