package io.github.portaldalaran.kalimdor.auth.controller.miniapp.auth.vo;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

/**
 * 小程序 - 刷新令牌 Request VO
 *
 * @author aohee@163.com
 */
@Data
public class MiniappAuthRefreshTokenReqVO {

    /**
     * OAuth2 刷新令牌
     */
    @NotEmpty(message = "刷新令牌不能为空")
    private String refreshToken;
}
