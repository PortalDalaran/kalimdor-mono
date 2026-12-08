package io.github.portaldalaran.kalimdor.auth.api.oauth2;

import io.github.portaldalaran.kalimdor.auth.convert.oauth2.OAuth2TokenConvert;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.oauth2.OAuth2AccessTokenDO;
import io.github.portaldalaran.kalimdor.auth.service.oauth2.OAuth2TokenService;
import io.github.portaldalaran.kalimdor.framework.core.api.oauth2.OAuth2TokenCommonApi;
import io.github.portaldalaran.kalimdor.framework.core.api.oauth2.dto.OAuth2AccessTokenCheckRespDTO;
import io.github.portaldalaran.kalimdor.framework.core.api.oauth2.dto.OAuth2AccessTokenCreateReqDTO;
import io.github.portaldalaran.kalimdor.framework.core.api.oauth2.dto.OAuth2AccessTokenRespDTO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * OAuth2.0 令牌公共服务实现类
 *
 * @author aohee@163.com
 */
@Service
public class OAuth2TokenCommonApiImpl implements OAuth2TokenCommonApi {
    @Resource
    private OAuth2TokenService oauth2TokenService;

    @Override
    public OAuth2AccessTokenRespDTO createAccessToken(OAuth2AccessTokenCreateReqDTO reqDTO) {
        OAuth2AccessTokenDO accessTokenDO = oauth2TokenService.createAccessToken(
                reqDTO.getUserId(), reqDTO.getUserType(), reqDTO.getClientId(), reqDTO.getScopes());
        return OAuth2TokenConvert.INSTANCE.convertResp(accessTokenDO);
    }

    @Override
    public OAuth2AccessTokenCheckRespDTO checkAccessToken(String accessToken) {
        OAuth2AccessTokenDO accessTokenDO = oauth2TokenService.checkAccessToken(accessToken);
        return OAuth2TokenConvert.INSTANCE.convertCheckResp(accessTokenDO);
    }

    @Override
    public OAuth2AccessTokenRespDTO removeAccessToken(String accessToken) {
        OAuth2AccessTokenDO accessTokenDO = oauth2TokenService.removeAccessToken(accessToken);
        return OAuth2TokenConvert.INSTANCE.convertResp(accessTokenDO);
    }

    @Override
    public OAuth2AccessTokenRespDTO refreshAccessToken(String refreshToken, String clientId) {
        OAuth2AccessTokenDO accessTokenDO = oauth2TokenService.refreshAccessToken(refreshToken, clientId);
        return OAuth2TokenConvert.INSTANCE.convertResp(accessTokenDO);
    }
}
