package io.github.portaldalaran.kalimdor.auth.controller.admin.auth.vo;

import io.github.portaldalaran.kalimdor.auth.enums.social.SocialTypeEnum;
import io.github.portaldalaran.kalimdor.framework.core.validation.IntEnum;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.validator.constraints.Length;

/**
 * 管理后台 - 账号密码登录RequestVO
 *
 * @author aohee@163.com
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthLoginReqVO extends CaptchaVerificationReqVO {

    /**
     * 账号
     *
     * @apiNote 必填，长度为4-16位，仅包含数字以及字母
     */
    @NotEmpty(message = "登录账号不能为空")
    @Length(min = 4, max = 16, message = "账号长度为 4-16 位")
    @Pattern(regexp = "^[A-Za-z0-9]+$", message = "账号格式为数字以及字母")
    private String username;

    /**
     * 密码
     *
     * @apiNote 必填，长度为4-16位
     */
    @NotEmpty(message = "密码不能为空")
    @Length(min = 4, max = 16, message = "密码长度为4-16位")
    private String password;

    /**
     * 社交平台类型
     *
     * @apiNote 绑定社交登录时必填，参见{@link SocialTypeEnum}枚举值
     */
    @IntEnum(SocialTypeEnum.class)
    private Integer socialType;

    /**
     * 社交平台授权码
     *
     * @apiNote 绑定社交登录时必填
     */
    private String socialCode;

    /**
     * 社交平台授state
     *
     * @apiNote 绑定社交登录时必填
     * 示例值：9b2ffbc1-7425-4155-9894-9d5c08541d62
     */
    private String socialState;

    @AssertTrue(message = "授权码不能为空")
    public boolean isSocialCodeValid() {
        return socialType == null || StringUtils.isNotBlank(socialCode);
    }

    @AssertTrue(message = "授权 state 不能为空")
    public boolean isSocialState() {
        return socialType == null || StringUtils.isNotBlank(socialState);
    }
}