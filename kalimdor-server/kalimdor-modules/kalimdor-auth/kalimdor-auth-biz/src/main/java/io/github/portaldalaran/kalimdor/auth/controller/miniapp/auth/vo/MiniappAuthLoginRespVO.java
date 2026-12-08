package io.github.portaldalaran.kalimdor.auth.controller.miniapp.auth.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 小程序 - 登录 Response VO
 *
 * @author aohee@163.com
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MiniappAuthLoginRespVO {

    /**
     * 会员编号
     */
    private Long userId;

    /**
     * 访问令牌
     */
    private String accessToken;

    /**
     * 刷新令牌
     */
    private String refreshToken;

    /**
     * 访问令牌过期时间
     */
    private LocalDateTime expiresTime;

    /**
     * 微信登录后是否仍需绑定手机号（前端可引导至绑手机页）
     */
    private Boolean needBindPhone;
}
