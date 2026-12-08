package io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.token;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理后台 - 访问令牌分页 Request VO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OAuth2AccessTokenPageReqVO extends PageParam {

    /**
     * 用户编号
     *
     * @apiNote 必填
     */
    private Long userId;

    /**
     * 用户类型
     *
     * @apiNote 必填，参见 UserTypeEnum 枚举
     */
    private Integer userType;

    /**
     * 客户端编号
     *
     * @apiNote 必填
     */
    private String clientId;

}
