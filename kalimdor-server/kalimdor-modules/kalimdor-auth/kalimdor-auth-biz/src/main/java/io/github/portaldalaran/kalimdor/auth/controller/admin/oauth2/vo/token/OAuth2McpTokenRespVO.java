package io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.token;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 已签发的智能体令牌。列表不回放完整令牌。
 *
 * @author aohee@163.com
 */
@Data
public class OAuth2McpTokenRespVO {

    /**
     * 编号，吊销时使用
     */
    private Long id;

    /**
     * 打码后的令牌
     */
    private String accessTokenMasked;

    /**
     * 过期时间
     */
    private LocalDateTime expiresTime;

    /**
     * 签发时间
     */
    private LocalDateTime createTime;

}
