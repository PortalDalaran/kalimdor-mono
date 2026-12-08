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
 * 管理后台-取消社交绑定RequestVO
 *
 * @author aohee@163.com
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SocialUserUnbindReqVO {

    /**
     * 社交平类型
     *
     * @apiNote 必填，参见UserSocialTypeEnum枚举值
     */
    @IntEnum(SocialTypeEnum.class)
    @NotNull(message = "社交平台的类型不能为空")
    private Integer type;

    /**
     * 社交用户openid
     *
     * @apiNote 必填
     */
    @NotEmpty(message = "社交用户的 openid 不能为空")
    private String openid;
}
