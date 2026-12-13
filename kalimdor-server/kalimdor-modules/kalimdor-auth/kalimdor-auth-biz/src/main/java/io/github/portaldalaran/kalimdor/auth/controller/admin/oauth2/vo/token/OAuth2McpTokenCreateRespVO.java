package io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.token;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 智能体令牌签发响应。明文只在签发时返回一次，不含刷新令牌。
 *
 * @author aohee@163.com
 */
@Data
public class OAuth2McpTokenCreateRespVO {

    /**
     * 访问令牌
     */
    private String accessToken;

    /**
     * 过期时间
     */
    private LocalDateTime expiresTime;

    /**
     * 调用地址。{@code {module}} 换成工具所在模块，例如 system
     */
    private String endpoint;

    /**
     * 给页面展示的说明
     */
    private String hint;

}
