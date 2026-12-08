package io.github.portaldalaran.kalimdor.auth.controller.admin.auth.vo;

import io.github.portaldalaran.kalimdor.auth.enums.social.SocialTypeEnum;
import io.github.portaldalaran.kalimdor.framework.core.validation.IntEnum;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 管理后台 - 社交绑定登录 Request VO，使用 code 授权码 + 账号密码
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthSocialLoginReqVO {

    /**
     * 社交平台类型
     *
     * @apiNote 必填，参见 {@link SocialTypeEnum} 枚举类
     */
    @IntEnum(SocialTypeEnum.class)
    @NotNull(message = "社交平台的类型不能为空")
    private Integer type;

    /**
     * 授权码
     *
     * @apiNote 必填
     */
    @NotEmpty(message = "授权码不能为空")
    private String code;

    /**
     * state
     *
     * @apiNote 必填
     */
    @NotEmpty(message = "state不能为空")
    private String state;

}