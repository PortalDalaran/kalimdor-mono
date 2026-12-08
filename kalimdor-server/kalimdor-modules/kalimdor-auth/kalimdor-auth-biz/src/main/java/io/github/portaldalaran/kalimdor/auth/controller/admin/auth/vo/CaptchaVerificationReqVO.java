package io.github.portaldalaran.kalimdor.auth.controller.admin.auth.vo;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

/**
 * 管理后台 - 验证码 Request VO
 *
 * @author aohee@163.com
 */
@Data
public class CaptchaVerificationReqVO {

    /**
     * 验证码
     */
    @NotEmpty(message = "验证码不能为空", groups = CodeEnableGroup.class)
    private String captchaVerification;

    /**
     * 开启验证码的
     */
    public interface CodeEnableGroup {
    }
}
