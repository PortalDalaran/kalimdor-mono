package io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2;

import io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.token.OAuth2AccessTokenPageReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.token.OAuth2AccessTokenRespVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.token.OAuth2McpTokenCreateReqVO;
import io.github.portaldalaran.kalimdor.auth.convert.oauth2.OAuth2TokenConvert;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.oauth2.OAuth2AccessTokenDO;
import io.github.portaldalaran.kalimdor.auth.service.oauth2.OAuth2TokenService;
import io.github.portaldalaran.kalimdor.framework.core.enums.UserTypeEnum;
import io.github.portaldalaran.kalimdor.framework.core.helper.AuthenticationHolder;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import static io.github.portaldalaran.kalimdor.framework.core.constant.ErrorCodeGlobalConstants.BAD_REQUEST;
import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;
import static io.github.portaldalaran.kalimdor.framework.core.utils.ServiceExceptionUtils.exception0;

/**
 * 管理后台 - MCP（OAuth2）访问令牌：签发、分页、吊销
 *
 * @author aohee@163.com
 */
@RestController
@RequestMapping("/auth/oauth2-mcp-token")
public class OAuth2McpTokenController {

    @Resource
    private OAuth2TokenService oauth2TokenService;

    /**
     * 签发 MCP 访问令牌
     * <p>
     * 请求体可选：无 body 时使用 MCP 客户端配置的 {@code accessTokenValiditySeconds} 作为有效期。
     * 详见 {@link OAuth2McpTokenCreateReqVO} 与 {@link OAuth2TokenService#createMcpAccessToken}。
     */
    @PostMapping("/create")
    @PreAuthorize("@ss.hasPermission('auth:oauth2-mcp-token:create')")
    public CommonResult<OAuth2AccessTokenRespVO> createMcpAccessToken(
            @RequestBody(required = false) OAuth2McpTokenCreateReqVO reqVO) {
        OAuth2AccessTokenDO accessTokenDO = oauth2TokenService.createMcpAccessToken(reqVO);
        return success(OAuth2TokenConvert.INSTANCE.convertAccessTokenResp(accessTokenDO));
    }

    /**
     * MCP 访问令牌分页（仅 userType=MCP；仅未过期令牌，与 {@link OAuth2TokenController} 一致）
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('auth:oauth2-mcp-token:page')")
    public CommonResult<PageResult<OAuth2AccessTokenRespVO>> getMcpAccessTokenPage(@Valid OAuth2AccessTokenPageReqVO reqVO) {
        Long userId = AuthenticationHolder.getLoginUserId();
        reqVO.setUserId(userId);
        reqVO.setUserType(UserTypeEnum.MCP.getCode());
        PageResult<OAuth2AccessTokenDO> pageResult = oauth2TokenService.getAccessTokenPage(reqVO);
        return success(OAuth2TokenConvert.INSTANCE.convertPage(pageResult));
    }

    /**
     * 吊销 MCP 访问令牌
     */
    @DeleteMapping("/delete")
    @PreAuthorize("@ss.hasPermission('auth:oauth2-mcp-token:delete')")
    public CommonResult<Boolean> deleteMcpAccessToken(@RequestParam("accessToken") String accessToken) {
        OAuth2AccessTokenDO tokenDO = oauth2TokenService.getAccessToken(accessToken);
        if (tokenDO == null) {
            throw exception0(BAD_REQUEST.getCode(), "访问令牌不存在");
        }
        if (!UserTypeEnum.MCP.getCode().equals(tokenDO.getUserType())) {
            throw exception0(BAD_REQUEST.getCode(), "只能删除 MCP 类型的访问令牌");
        }
        oauth2TokenService.removeAccessToken(accessToken);
        return success(true);
    }

}
