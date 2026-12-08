package io.github.portaldalaran.kalimdor.auth.controller.admin.auth.vo;

import io.github.portaldalaran.kalimdor.framework.core.validation.IntEnum;
import io.github.portaldalaran.kalimdor.framework.core.validation.Mobile;
import io.github.portaldalaran.kalimdor.infra.enums.sms.SmsSceneEnum;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 管理后台 - 发送手机验证码 Request VO
 *
 * @author aohee@163.com
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthSmsSendReqVO extends CaptchaVerificationReqVO {

    /**
     * 手机号
     */
    @NotEmpty(message = "手机号不能为空")
    @Mobile
    private String mobile;

    /**
     * 短信场景
     */
    @NotNull(message = "发送场景不能为空")
    @IntEnum(SmsSceneEnum.class)
    private Integer scene;
}
