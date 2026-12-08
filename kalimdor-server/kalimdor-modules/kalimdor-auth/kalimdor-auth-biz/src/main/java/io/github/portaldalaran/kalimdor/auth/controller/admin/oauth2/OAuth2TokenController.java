package io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2;

import io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.token.OAuth2AccessTokenPageReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.token.OAuth2AccessTokenRespVO;
import io.github.portaldalaran.kalimdor.auth.convert.oauth2.OAuth2TokenConvert;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.oauth2.OAuth2AccessTokenDO;
import io.github.portaldalaran.kalimdor.auth.enums.logger.LoginLogTypeEnum;
import io.github.portaldalaran.kalimdor.auth.service.auth.AdminAuthService;
import io.github.portaldalaran.kalimdor.auth.service.oauth2.OAuth2TokenService;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;

/**
 * 管理后台 - OAuth2.0 令牌
 * @author aohee@163.com
 */
@RestController
@RequestMapping("/auth/oauth2-token")
public class OAuth2TokenController {

    @Resource
    private OAuth2TokenService oauth2TokenService;
    @Resource
    private AdminAuthService authService;

    /**
     * 获得访问令牌分页
     *
     * @apiNote 只返回有效期内的
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('auth:oauth2-token:page')")
    public CommonResult<PageResult<OAuth2AccessTokenRespVO>> getAccessTokenPage(@Valid OAuth2AccessTokenPageReqVO reqVO) {
        PageResult<OAuth2AccessTokenDO> pageResult = oauth2TokenService.getAccessTokenPage(reqVO);
        PageResult<OAuth2AccessTokenRespVO> result = OAuth2TokenConvert.INSTANCE.convertPage(pageResult);
        return success(result);
    }

    /**
     * 删除访问令牌
     *
     * @param accessToken 访问令牌
     * @apiNote 必填
     */
    @DeleteMapping("/delete")
    @PreAuthorize("@ss.hasPermission('auth:oauth2-token:delete')")
    public CommonResult<Boolean> deleteAccessToken(@RequestParam("accessToken") String accessToken) {
        authService.logout(accessToken, LoginLogTypeEnum.LOGOUT_DELETE.getType());
        return success(true);
    }

}