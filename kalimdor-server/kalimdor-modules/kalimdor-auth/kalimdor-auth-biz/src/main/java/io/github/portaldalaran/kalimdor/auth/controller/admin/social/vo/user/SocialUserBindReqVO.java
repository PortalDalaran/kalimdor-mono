package io.github.portaldalaran.kalimdor.auth.controller.admin.social.vo.user;

import io.github.portaldalaran.kalimdor.auth.enums.social.SocialTypeEnum;
import io.github.portaldalaran.kalimdor.framework.core.validation.IntEnum;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 管理后台-社交绑定RequestVO，使用code授权码
 *
 * @author aohee@163.com
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SocialUserBindReqVO {

    /**
     * 社交平台类型
     *
     * @apiNote 必填，参见UserSocialTypeEnum枚举值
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
    @NotEmpty(message = "state 不能为空")
    private String state;
}
