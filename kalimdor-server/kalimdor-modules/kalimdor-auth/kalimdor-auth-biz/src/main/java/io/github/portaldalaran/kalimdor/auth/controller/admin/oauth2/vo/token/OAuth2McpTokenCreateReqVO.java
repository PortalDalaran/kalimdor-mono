package io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.token;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理后台 - MCP 访问令牌创建 Request VO
 * <p>
 * 对应接口 {@code POST /auth/oauth2-mcp-token/create}，与
 * {@link io.github.portaldalaran.kalimdor.auth.service.oauth2.OAuth2TokenService#createMcpAccessToken} 的入参一致。
 */
@Data
public class OAuth2McpTokenCreateReqVO {

    /**
     * 访问令牌过期时间（绝对时间）
     * <p>
     * 未指定时，按客户端 {@code accessTokenValiditySeconds} 计算相对过期时间。
     * JSON 中可为毫秒时间戳（数字），或字符串 {@code yyyy-MM-dd HH:mm:ss} / ISO-8601（{@code 2026-05-17T10:25:07}）。
     */
    private LocalDateTime expiresTime;

}
