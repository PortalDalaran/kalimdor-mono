package io.github.portaldalaran.kalimdor.auth.controller.admin.social.vo.client;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.github.portaldalaran.kalimdor.auth.enums.social.SocialTypeEnum;
import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.enums.UserTypeEnum;
import io.github.portaldalaran.kalimdor.framework.core.validation.IntEnum;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * 管理后台 - 社交客户端创建/修改Request VO
 *
 * @author aohee@163.com
 */
@Data
public class SocialClientSaveReqVO {

    /**
     * 编号
     */
    private Long id;

    /**
     * 应用名
     *
     * @apiNote 必填
     */
    @NotNull(message = "应用名不能为空")
    private String name;

    /**
     * 社交平台的类型
     *
     * @apiNote 必填
     */
    @NotNull(message = "社交平台的类型不能为空")
    @IntEnum(SocialTypeEnum.class)
    private Integer socialType;

    /**
     * 用户类型
     *
     * @apiNote 必填
     */
    @NotNull(message = "用户类型不能为空")
    @IntEnum(UserTypeEnum.class)
    private Integer userType;

    /**
     * 客户端编号
     *
     * @apiNote 必填
     */
    @NotNull(message = "客户端编号不能为空")
    private String clientId;

    /**
     * 客户端密钥
     *
     * @apiNote 必填
     */
    @NotNull(message = "客户端密钥不能为空")
    private String clientSecret;

    /**
     * 授权方的网页应用编号
     *
     * @apiNote 必填
     */
    private String agentId;

    /**
     * 状态
     *
     * @apiNote 必填
     */
    @NotNull(message = "状态不能为空")
    @IntEnum(CommonStatusEnum.class)
    private Integer status;

    @AssertTrue(message = "agentId 不能为空")
    @JsonIgnore
    public boolean isAgentIdValid() {
        // 如果是企业微信，必须填写 agentId 属性
        return !Objects.equals(socialType, SocialTypeEnum.WECHAT_ENTERPRISE.getType())
                || !StringUtils.isBlank(agentId);
    }
}
