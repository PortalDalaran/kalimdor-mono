package io.github.portaldalaran.kalimdor.auth.controller.miniapp.auth.vo;

import io.github.portaldalaran.kalimdor.framework.core.validation.Mobile;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

/**
 * 小程序 - 短信重置登录密码 Request VO
 *
 * @author aohee@163.com
 */
@Data
public class MiniappAuthResetPasswordReqVO {

    /**
     * 手机号
     */
    @NotEmpty(message = "手机号不能为空")
    @Mobile
    private String mobile;

    /**
     * 短信验证码（场景 {@link io.github.portaldalaran.kalimdor.infra.enums.sms.SmsSceneEnum#MINIAPP_RESET_PASSWORD}）
     */
    @NotEmpty(message = "验证码不能为空")
    private String code;

    /**
     * 新登录密码
     */
    @NotEmpty(message = "密码不能为空")
    @Length(min = 4, max = 16, message = "密码长度为 4-16 位")
    private String password;
}
