package io.github.portaldalaran.kalimdor.auth.service.oauth2;

import io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.token.OAuth2AccessTokenPageReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.token.OAuth2McpTokenCreateReqVO;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.oauth2.OAuth2AccessTokenDO;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.oauth2.OAuth2ClientDO;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.oauth2.OAuth2RefreshTokenDO;
import io.github.portaldalaran.kalimdor.auth.dal.mysql.oauth2.OAuth2AccessTokenMapper;
import io.github.portaldalaran.kalimdor.auth.dal.mysql.oauth2.OAuth2RefreshTokenMapper;
import io.github.portaldalaran.kalimdor.auth.enums.oauth2.OAuth2ClientEnum;
import io.github.portaldalaran.kalimdor.auth.redis.oauth2.OAuth2AccessTokenRedisDAO;
import io.github.portaldalaran.kalimdor.framework.commons.collection.CollectionUtils;
import io.github.portaldalaran.kalimdor.framework.commons.date.DateUtils;
import io.github.portaldalaran.kalimdor.framework.commons.utils.BeanUtils;
import io.github.portaldalaran.kalimdor.framework.commons.utils.UUIDUtils;
import io.github.portaldalaran.kalimdor.framework.core.constant.ErrorCodeGlobalConstants;
import io.github.portaldalaran.kalimdor.framework.core.enums.UserTypeEnum;
import io.github.portaldalaran.kalimdor.framework.core.helper.AuthenticationHolder;
import io.github.portaldalaran.kalimdor.framework.core.pojo.LoginUser;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.tenant.core.context.TenantContextHolder;
import io.github.portaldalaran.kalimdor.framework.tenant.core.util.TenantUtils;
import io.github.portaldalaran.kalimdor.sample.api.member.MemberAuthApi;
import io.github.portaldalaran.kalimdor.sample.api.member.dto.MemberRespDTO;
import io.github.portaldalaran.kalimdor.system.api.user.AdminUserApi;
import io.github.portaldalaran.kalimdor.system.api.user.dto.AdminUserRespDTO;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.github.portaldalaran.kalimdor.framework.core.utils.ServiceExceptionUtils.exception0;

/**
 * OAuth2.0 Token Service 实现类
 *
 * @author 芋道源码
 */
@Service
public class OAuth2TokenServiceImpl implements OAuth2TokenService {

    @Resource
    private OAuth2AccessTokenMapper oauth2AccessTokenMapper;
    @Resource
    private OAuth2RefreshTokenMapper oauth2RefreshTokenMapper;

    @Resource
    private OAuth2AccessTokenRedisDAO oauth2AccessTokenRedisDAO;

    @Resource
    private OAuth2ClientService oauth2ClientService;
    @Resource
    private AdminUserApi adminUserApi;
    @Resource
    private MemberAuthApi memberAuthApi;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OAuth2AccessTokenDO createAccessToken(Long userId, Integer userType, String clientId, List<String> scopes) {
        OAuth2ClientDO clientDO = oauth2ClientService.validOAuthClientFromCache(clientId);
        // 创建刷新令牌
        OAuth2RefreshTokenDO refreshTokenDO = createOAuth2RefreshToken(userId, userType, clientDO, scopes);
        // 创建访问令牌
        return createOAuth2AccessToken(refreshTokenDO, clientDO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OAuth2AccessTokenDO refreshAccessToken(String refreshToken, String clientId) {
        // 查询访问令牌
        OAuth2RefreshTokenDO refreshTokenDO = oauth2RefreshTokenMapper.selectByRefreshToken(refreshToken);
        if (refreshTokenDO == null) {
            throw exception0(ErrorCodeGlobalConstants.BAD_REQUEST.getCode(), "无效的刷新令牌");
        }

        // 校验 Client 匹配
        OAuth2ClientDO clientDO = oauth2ClientService.validOAuthClientFromCache(clientId);
        if (ObjectUtils.notEqual(clientId, refreshTokenDO.getClientId())) {
            throw exception0(ErrorCodeGlobalConstants.BAD_REQUEST.getCode(), "刷新令牌的客户端编号不正确");
        }

        // 移除相关的访问令牌
        List<OAuth2AccessTokenDO> accessTokenDOs = oauth2AccessTokenMapper.selectListByRefreshToken(refreshToken);
        if (CollectionUtils.isNotEmpty(accessTokenDOs)) {
            oauth2AccessTokenMapper.deleteByIds(CollectionUtils.convertSet(accessTokenDOs, OAuth2AccessTokenDO::getId));
            oauth2AccessTokenRedisDAO.deleteList(CollectionUtils.convertSet(accessTokenDOs, OAuth2AccessTokenDO::getAccessToken));
        }

        // 已过期的情况下，删除刷新令牌
        if (DateUtils.isExpired(refreshTokenDO.getExpiresTime())) {
            oauth2RefreshTokenMapper.deleteById(refreshTokenDO.getId());
            throw exception0(ErrorCodeGlobalConstants.UNAUTHORIZED.getCode(), "刷新令牌已过期");
        }

        // 创建访问令牌
        return createOAuth2AccessToken(refreshTokenDO, clientDO);
    }

    @Override
    public OAuth2AccessTokenDO getAccessToken(String accessToken) {
        // 优先从 Redis 中获取
        OAuth2AccessTokenDO accessTokenDO = oauth2AccessTokenRedisDAO.get(accessToken);
        if (accessTokenDO != null) {
            return accessTokenDO;
        }

        // 获取不到，从 MySQL 中获取访问令牌
        accessTokenDO = oauth2AccessTokenMapper.selectByAccessToken(accessToken);
        if (accessTokenDO == null) {
            // 特殊：从 MySQL 中获取刷新令牌。原因：解决部分场景不方便刷新访问令牌场景
            // 例如说，积木报表只允许传递 token，不允许传递 refresh_token，导致无法刷新访问令牌
            // 再例如说，前端 WebSocket 的 token 直接跟在 url 上，无法传递 refresh_token
            OAuth2RefreshTokenDO refreshTokenDO = oauth2RefreshTokenMapper.selectByRefreshToken(accessToken);
            if (refreshTokenDO != null && !DateUtils.isExpired(refreshTokenDO.getExpiresTime())) {
                accessTokenDO = convertToAccessToken(refreshTokenDO);
            }
        }

        // 如果在 MySQL 存在，则往 Redis 中写入
        if (accessTokenDO != null && !DateUtils.isExpired(accessTokenDO.getExpiresTime())) {
            oauth2AccessTokenRedisDAO.set(accessTokenDO);
        }
        return accessTokenDO;
    }

    @Override
    public OAuth2AccessTokenDO checkAccessToken(String accessToken) {
        OAuth2AccessTokenDO accessTokenDO = getAccessToken(accessToken);
        if (accessTokenDO == null) {
            throw exception0(ErrorCodeGlobalConstants.UNAUTHORIZED.getCode(), "访问令牌不存在");
        }
        if (DateUtils.isExpired(accessTokenDO.getExpiresTime())) {
            throw exception0(ErrorCodeGlobalConstants.UNAUTHORIZED.getCode(), "访问令牌已过期");
        }
        return accessTokenDO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OAuth2AccessTokenDO removeAccessToken(String accessToken) {
        // 删除访问令牌
        OAuth2AccessTokenDO accessTokenDO = oauth2AccessTokenMapper.selectByAccessToken(accessToken);
        if (accessTokenDO == null) {
            return null;
        }
        oauth2AccessTokenMapper.deleteById(accessTokenDO.getId());
        oauth2AccessTokenRedisDAO.delete(accessToken);
        // 删除刷新令牌
        oauth2RefreshTokenMapper.deleteByRefreshToken(accessTokenDO.getRefreshToken());
        return accessTokenDO;
    }

    @Override
    public PageResult<OAuth2AccessTokenDO> getAccessTokenPage(OAuth2AccessTokenPageReqVO reqVO) {
        return oauth2AccessTokenMapper.selectPage(reqVO);
    }

    /**
     * 每人同时有效的智能体令牌上限。
     */
    private static final int MCP_TOKEN_MAX_ACTIVE = 5;

    /**
     * 管理后台签发 MCP 令牌。默认 8 小时，最长 30 天。刷新记录仍落库，但不交给智能体。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OAuth2AccessTokenDO createMcpAccessToken(OAuth2McpTokenCreateReqVO reqVO) {
        OAuth2ClientDO clientDO = oauth2ClientService.validOAuthClientFromCache(OAuth2ClientEnum.MCP.code());
        Long userId = AuthenticationHolder.getLoginUserId();
        Integer userType = UserTypeEnum.MCP.getCode();
        Long active = oauth2AccessTokenMapper.selectActiveCount(userId, userType, OAuth2ClientEnum.MCP.code());
        if (active != null && active >= MCP_TOKEN_MAX_ACTIVE) {
            throw exception0(ErrorCodeGlobalConstants.BAD_REQUEST.getCode(),
                    "同时有效的智能体令牌不能超过 " + MCP_TOKEN_MAX_ACTIVE + " 个，请先吊销旧令牌");
        }
        LocalDateTime accessExpiresTime = resolveMcpExpiresTime(reqVO);
        return TenantUtils.execute(TenantContextHolder.getTenantId(), () -> {
            OAuth2RefreshTokenDO refreshTokenDO = createOAuth2RefreshToken(userId, userType, clientDO, clientDO.getScopes(),
                    accessExpiresTime);
            return createOAuth2AccessToken(refreshTokenDO, clientDO, accessExpiresTime);
        });
    }

    /**
     * 按编号吊销当前用户自己的智能体令牌。
     */
    @Override
    public void removeMcpAccessToken(Long id, Long userId) {
        OAuth2AccessTokenDO token = oauth2AccessTokenMapper.selectById(id);
        if (token == null
                || !UserTypeEnum.MCP.getCode().equals(token.getUserType())
                || !OAuth2ClientEnum.MCP.code().equals(token.getClientId())
                || userId == null
                || !userId.equals(token.getUserId())) {
            throw exception0(ErrorCodeGlobalConstants.BAD_REQUEST.getCode(), "只能吊销自己的智能体令牌");
        }
        removeAccessToken(token.getAccessToken());
    }

    /**
     * 不传过期时间时 8 小时；显式时间必须晚于现在，且不超过 30 天。
     */
    private LocalDateTime resolveMcpExpiresTime(OAuth2McpTokenCreateReqVO reqVO) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expires = reqVO == null || reqVO.getExpiresTime() == null
                ? now.plusHours(8) : reqVO.getExpiresTime();
        if (!expires.isAfter(now)) {
            throw exception0(ErrorCodeGlobalConstants.BAD_REQUEST.getCode(), "过期时间必须晚于当前时间");
        }
        if (expires.isAfter(now.plusDays(30))) {
            throw exception0(ErrorCodeGlobalConstants.BAD_REQUEST.getCode(), "过期时间不能超过 30 天");
        }
        return expires;
    }

    /**
     * 普通 OAuth2 流程：访问令牌有效期 = 客户端 accessTokenValiditySeconds
     */
    private OAuth2AccessTokenDO createOAuth2AccessToken(OAuth2RefreshTokenDO refreshTokenDO, OAuth2ClientDO clientDO) {
        return createOAuth2AccessToken(refreshTokenDO, clientDO,
                LocalDateTime.now().plusSeconds(clientDO.getAccessTokenValiditySeconds()));
    }

    /**
     * MCP 等场景可指定访问令牌绝对过期时间，否则通过 {@link #createOAuth2AccessToken(OAuth2RefreshTokenDO, OAuth2ClientDO)} 使用客户端秒数
     */
    private OAuth2AccessTokenDO createOAuth2AccessToken(OAuth2RefreshTokenDO refreshTokenDO, OAuth2ClientDO clientDO,
                                                        LocalDateTime accessExpiresTime) {
        OAuth2AccessTokenDO accessTokenDO = new OAuth2AccessTokenDO().setAccessToken(generateAccessToken())
                .setUserId(refreshTokenDO.getUserId()).setUserType(refreshTokenDO.getUserType())
                .setUserInfo(buildUserInfo(refreshTokenDO.getUserId(), refreshTokenDO.getUserType()))
                .setClientId(clientDO.getClientId()).setScopes(refreshTokenDO.getScopes())
                .setRefreshToken(refreshTokenDO.getRefreshToken())
                .setExpiresTime(accessExpiresTime);
        // 手动设置租户编号，避免缓存到 Redis 的时候，无对应的租户编号
        accessTokenDO.setTenantId(TenantContextHolder.getTenantId());
        oauth2AccessTokenMapper.insert(accessTokenDO);
        // 记录到 Redis 中
        oauth2AccessTokenRedisDAO.set(accessTokenDO);
        return accessTokenDO;
    }

    /**
     * 普通 OAuth2 流程：刷新令牌有效期 = 客户端 refreshTokenValiditySeconds
     */
    private OAuth2RefreshTokenDO createOAuth2RefreshToken(Long userId, Integer userType, OAuth2ClientDO clientDO, List<String> scopes) {
        return createOAuth2RefreshToken(userId, userType, clientDO, scopes,
                LocalDateTime.now().plusSeconds(clientDO.getRefreshTokenValiditySeconds()));
    }

    private OAuth2RefreshTokenDO createOAuth2RefreshToken(Long userId, Integer userType, OAuth2ClientDO clientDO, List<String> scopes,
                                                          LocalDateTime refreshExpiresTime) {
        OAuth2RefreshTokenDO refreshToken = new OAuth2RefreshTokenDO().setRefreshToken(generateRefreshToken())
                .setUserId(userId).setUserType(userType)
                .setClientId(clientDO.getClientId()).setScopes(scopes)
                .setExpiresTime(refreshExpiresTime);
        oauth2RefreshTokenMapper.insert(refreshToken);
        return refreshToken;
    }

    private OAuth2AccessTokenDO convertToAccessToken(OAuth2RefreshTokenDO refreshTokenDO) {
        OAuth2AccessTokenDO accessTokenDO = BeanUtils.toBean(refreshTokenDO, OAuth2AccessTokenDO.class)
                .setAccessToken(refreshTokenDO.getRefreshToken());
        TenantUtils.execute(refreshTokenDO.getTenantId(),
                () -> accessTokenDO.setUserInfo(buildUserInfo(refreshTokenDO.getUserId(), refreshTokenDO.getUserType())));
        return accessTokenDO;
    }

    /**
     * 加载用户信息，方便 {@link LoginUser} 获取到昵称、部门等信息
     *
     * @param userId   用户编号
     * @param userType 用户类型
     * @return 用户信息
     */
    private Map<String, String> buildUserInfo(Long userId, Integer userType) {
        if (userId == null || userId <= 0) {
            return Collections.emptyMap();
        }
        if (userType.equals(UserTypeEnum.ADMIN.getCode())) {
            AdminUserRespDTO user = adminUserApi.getUser(userId);
            Map<String, String> map = new HashMap<>();
            map.put(LoginUser.INFO_KEY_NICKNAME, user.getNickname());
            map.put(LoginUser.INFO_KEY_DEPT_ID, String.valueOf(user.getDeptId()));
            return map;
        } else if (userType.equals(UserTypeEnum.MEMBER.getCode())
                || userType.equals(UserTypeEnum.MINI_APP.getCode())) {
            if (memberAuthApi == null) {
                return Collections.emptyMap();
            }
            MemberRespDTO member = memberAuthApi.getMember(userId);
            if (member == null) {
                return Collections.emptyMap();
            }
            Map<String, String> map = new HashMap<>();
            map.put(LoginUser.INFO_KEY_NICKNAME, member.getNickname() != null ? member.getNickname() : "");
            return map;
        } else if (userType.equals(UserTypeEnum.MCP.getCode())) {
            return Collections.emptyMap();
        }
        throw new IllegalArgumentException("未知用户类型：" + userType);
    }

    private static String generateAccessToken() {
        return UUIDUtils.get();
    }

    private static String generateRefreshToken() {
        return UUIDUtils.get();
    }

}
