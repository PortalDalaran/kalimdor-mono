package io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2;

import io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.token.OAuth2AccessTokenPageReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.token.OAuth2McpTokenCreateReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.token.OAuth2McpTokenCreateRespVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.token.OAuth2McpTokenRespVO;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.oauth2.OAuth2AccessTokenDO;
import io.github.portaldalaran.kalimdor.auth.enums.oauth2.OAuth2ClientEnum;
import io.github.portaldalaran.kalimdor.auth.service.oauth2.OAuth2TokenService;
import io.github.portaldalaran.kalimdor.framework.core.enums.UserTypeEnum;
import io.github.portaldalaran.kalimdor.framework.core.helper.AuthenticationHolder;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;

/**
 * 管理后台 - MCP 访问令牌：签发、分页、吊销。只管理当前登录人自己的令牌。
 *
 * @author aohee@163.com
 */
@RestController
@RequestMapping("/auth/oauth2-mcp-token")
public class OAuth2McpTokenController {

    /**
     * 智能体调用地址。{@code {module}} 换成工具所在模块，例如 system。
     */
    public static final String ENDPOINT = "/mcp-api/endpoint/{module}";

    @Resource
    private OAuth2TokenService oauth2TokenService;

    /**
     * 签发 MCP 访问令牌。明文只在这次响应里出现。每人同时有效上限 5 个。
     *
     * @param reqVO 可选过期时间，默认 8 小时，最长 30 天
     * @return 令牌和入口
     */
    @PostMapping("/create")
    @PreAuthorize("@ss.hasPermission('auth:oauth2-mcp-token:create')")
    public CommonResult<OAuth2McpTokenCreateRespVO> createMcpAccessToken(
            @RequestBody(required = false) OAuth2McpTokenCreateReqVO reqVO) {
        OAuth2AccessTokenDO token = oauth2TokenService.createMcpAccessToken(reqVO);
        OAuth2McpTokenCreateRespVO resp = new OAuth2McpTokenCreateRespVO();
        resp.setAccessToken(token.getAccessToken());
        resp.setExpiresTime(token.getExpiresTime());
        resp.setEndpoint(ENDPOINT);
        resp.setHint("令牌只显示这一次。默认 8 小时，最长 30 天。同时有效最多 5 个。请配合租户请求头使用。");
        return success(resp);
    }

    /**
     * 只看自己的智能体令牌，令牌打码。
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasAnyPermissions('auth:oauth2-mcp-token:page', 'auth:oauth2-mcp-token:create', 'auth:oauth2-mcp-token:delete', 'common:query')")
    public CommonResult<PageResult<OAuth2McpTokenRespVO>> getMcpAccessTokenPage(@Valid OAuth2AccessTokenPageReqVO reqVO) {
        reqVO.setUserId(AuthenticationHolder.getLoginUserId());
        reqVO.setUserType(UserTypeEnum.MCP.getCode());
        reqVO.setClientId(OAuth2ClientEnum.MCP.code());
        PageResult<OAuth2AccessTokenDO> page = oauth2TokenService.getAccessTokenPage(reqVO);
        List<OAuth2McpTokenRespVO> list = new ArrayList<>();
        if (page.getList() != null) {
            for (OAuth2AccessTokenDO item : page.getList()) {
                OAuth2McpTokenRespVO vo = new OAuth2McpTokenRespVO();
                vo.setId(item.getId());
                vo.setAccessTokenMasked(mask(item.getAccessToken()));
                vo.setExpiresTime(item.getExpiresTime());
                vo.setCreateTime(item.getCreateTime());
                list.add(vo);
            }
        }
        return success(new PageResult<>(list, page.getTotal()));
    }

    /**
     * 按编号吊销。列表不回放完整令牌，页面用编号吊销。
     *
     * @param id 令牌编号
     */
    @DeleteMapping("/delete")
    @PreAuthorize("@ss.hasPermission('auth:oauth2-mcp-token:delete')")
    public CommonResult<Boolean> deleteMcpAccessToken(@RequestParam("id") Long id) {
        oauth2TokenService.removeMcpAccessToken(id, AuthenticationHolder.getLoginUserId());
        return success(true);
    }

    /**
     * 保留首尾各 4 位，中间打码。过短的令牌整段隐藏。
     */
    private static String mask(String token) {
        if (token == null || token.length() <= 8) {
            return "****";
        }
        return token.substring(0, 4) + "****" + token.substring(token.length() - 4);
    }

}
