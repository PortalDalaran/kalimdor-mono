package io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.token;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 管理后台 - 访问令牌 Response VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OAuth2AccessTokenRespVO {

    /**
     * 编号
     *
     * @apiNote 必填
     */
    private Long id;

    /**
     * 访问令牌
     *
     * @apiNote 必填
     */
    private String accessToken;

    /**
     * 刷新令牌
     *
     * @apiNote 必填
     */
    private String refreshToken;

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

    /**
     * 创建时间
     *
     * @apiNote 必填
     */
    private LocalDateTime createTime;

    /**
     * 过期时间
     *
     * @apiNote 必填
     */
    private LocalDateTime expiresTime;

}
