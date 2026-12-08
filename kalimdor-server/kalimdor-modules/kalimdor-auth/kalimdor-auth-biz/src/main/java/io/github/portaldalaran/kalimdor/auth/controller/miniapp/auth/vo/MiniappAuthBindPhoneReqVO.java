package io.github.portaldalaran.kalimdor.auth.controller.miniapp.auth.vo;

import io.github.portaldalaran.kalimdor.framework.core.validation.Mobile;
import lombok.Data;

/**
 * 小程序 - 绑定手机号 Request VO
 * <p>
 * 二选一：微信 {@code getPhoneNumber} 的 phoneCode，或 mobile + code 短信验证。
 *
 * @author aohee@163.com
 */
@Data
public class MiniappAuthBindPhoneReqVO {

    /**
     * 微信手机号授权 code（open-type=getPhoneNumber）
     */
    private String phoneCode;

    /**
     * 手机号（短信绑定时必填）
     */
    @Mobile
    private String mobile;

    /**
     * 短信验证码（短信绑定时必填，场景 {@link io.github.portaldalaran.kalimdor.infra.enums.sms.SmsSceneEnum#MINIAPP_BIND}）
     */
    private String code;
}
