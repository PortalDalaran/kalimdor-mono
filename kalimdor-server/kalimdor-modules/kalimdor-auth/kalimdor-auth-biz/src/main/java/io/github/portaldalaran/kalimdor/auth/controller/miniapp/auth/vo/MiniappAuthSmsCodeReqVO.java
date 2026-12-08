package io.github.portaldalaran.kalimdor.auth.controller.miniapp.auth.vo;

import io.github.portaldalaran.kalimdor.framework.core.validation.Mobile;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

/**
 * 小程序 - 手机号 + 短信验证码 Request VO（注册 / 短信登录）
 *
 * @author aohee@163.com
 */
@Data
public class MiniappAuthSmsCodeReqVO {

    /**
     * 手机号
     */
    @NotEmpty(message = "手机号不能为空")
    @Mobile
    private String mobile;

    /**
     * 短信验证码
     */
    @NotEmpty(message = "验证码不能为空")
    private String code;
}
