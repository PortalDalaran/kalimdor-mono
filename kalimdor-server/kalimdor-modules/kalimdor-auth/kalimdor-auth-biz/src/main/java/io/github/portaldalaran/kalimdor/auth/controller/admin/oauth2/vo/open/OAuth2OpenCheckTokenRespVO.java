package io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.open;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 管理后台 - 【开放接口】校验令牌 Response VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OAuth2OpenCheckTokenRespVO {

    /**
     * 用户编号
     *
     * @apiNote 必填
     */
    @JsonProperty("user_id")
    private Long userId;

    /**
     * 用户类型，参见 UserTypeEnum 枚举
     *
     * @apiNote 必填
     */
    @JsonProperty("user_type")
    private Integer userType;

    /**
     * 租户编号
     *
     * @apiNote 必填
     */
    @JsonProperty("tenant_id")
    private Long tenantId;

    /**
     * 客户端编号
     *
     * @apiNote 必填
     */
    @JsonProperty("client_id")
    private String clientId;

    /**
     * 授权范围
     *
     * @apiNote 必填
     */
    private List<String> scopes;

    /**
     * 访问令牌
     *
     * @apiNote 必填
     */
    @JsonProperty("access_token")
    private String accessToken;

    /**
     * 过期时间
     *
     * @apiNote 必填，时间戳 / 1000，即单位：秒
     */
    private Long exp;

}
