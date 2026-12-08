package io.github.portaldalaran.kalimdor.auth.controller.miniapp.auth.vo;

import io.github.portaldalaran.kalimdor.framework.core.validation.IntEnum;
import io.github.portaldalaran.kalimdor.framework.core.validation.Mobile;
import io.github.portaldalaran.kalimdor.infra.enums.sms.SmsSceneEnum;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 小程序 - 发送短信验证码 Request VO
 *
 * @author aohee@163.com
 */
@Data
public class MiniappAuthSmsSendReqVO {

    /**
     * 手机号
     */
    @NotEmpty(message = "手机号不能为空")
    @Mobile
    private String mobile;

    /**
     * 短信场景，见 {@link SmsSceneEnum}：11 登录 / 12 注册 / 13 绑手机 / 14 找回密码
     */
    @NotNull(message = "发送场景不能为空")
    @IntEnum(SmsSceneEnum.class)
    private Integer scene;
}
