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
import io.github.portaldalaran.kalimdor.framework.core.enums.UserTypeEnum;
import io.github.portaldalaran.kalimdor.framework.core.exception.ServiceException;
import io.github.portaldalaran.kalimdor.framework.core.helper.AuthenticationHolder;
import io.github.portaldalaran.kalimdor.framework.core.pojo.LoginUser;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.sample.api.member.MemberAuthApi;
import io.github.portaldalaran.kalimdor.sample.api.member.dto.MemberRespDTO;
import io.github.portaldalaran.kalimdor.system.api.user.AdminUserApi;
import io.github.portaldalaran.kalimdor.system.api.user.dto.AdminUserRespDTO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link OAuth2TokenServiceImpl} 窄测——覆盖签发、读取、校验、刷新、移除与 MCP 令牌分支。
 */
@ExtendWith(MockitoExtension.class)
class OAuth2TokenServiceImplTest {

    @InjectMocks
    private OAuth2TokenServiceImpl service;

    @Mock
    private OAuth2AccessTokenMapper oauth2AccessTokenMapper;
    @Mock
    private OAuth2RefreshTokenMapper oauth2RefreshTokenMapper;
    @Mock
    private OAuth2AccessTokenRedisDAO oauth2AccessTokenRedisDAO;
    @Mock
    private OAuth2ClientService oauth2ClientService;
    @Mock
    private AdminUserApi adminUserApi;
    @Mock
    private MemberAuthApi memberAuthApi;

    private MockHttpServletRequest request;

    @BeforeEach
    void setUp() {
        request = new MockHttpServletRequest();
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    private OAuth2ClientDO client(String clientId, int accessSeconds, int refreshSeconds) {
        OAuth2ClientDO client = new OAuth2ClientDO();
        client.setId(1L);
        client.setClientId(clientId);
        client.setAccessTokenValiditySeconds(accessSeconds);
        client.setRefreshTokenValiditySeconds(refreshSeconds);
        client.setScopes(List.of("read"));
        return client;
    }

    private OAuth2RefreshTokenDO refreshToken(String value, String clientId, LocalDateTime expiresTime) {
        OAuth2RefreshTokenDO token = new OAuth2RefreshTokenDO();
        token.setId(3L);
        token.setRefreshToken(value);
        token.setClientId(clientId);
        token.setUserId(9L);
        token.setUserType(UserTypeEnum.ADMIN.getCode());
        token.setExpiresTime(expiresTime);
        return token;
    }

    private OAuth2AccessTokenDO accessToken(String value, LocalDateTime expiresTime) {
        OAuth2AccessTokenDO token = new OAuth2AccessTokenDO();
        token.setId(1L);
        token.setAccessToken(value);
        token.setRefreshToken("refresh");
        token.setUserId(9L);
        token.setUserType(UserTypeEnum.ADMIN.getCode());
        token.setExpiresTime(expiresTime);
        return token;
    }

    private void mockAdminUser() {
        AdminUserRespDTO user = new AdminUserRespDTO();
        user.setId(9L);
        user.setNickname("管理员");
        user.setDeptId(10L);
        when(adminUserApi.getUser(9L)).thenReturn(user);
    }

    // ========== createAccessToken ==========

    @Nested
    @DisplayName("createAccessToken")
    class Create {

        @Test
        @DisplayName("普通签发 → 先插入刷新令牌，再插入访问令牌并写 Redis")
        void success() {
            when(oauth2ClientService.validOAuthClientFromCache("default"))
                    .thenReturn(client("default", 3600, 7200));
            mockAdminUser();

            OAuth2AccessTokenDO result = service.createAccessToken(9L, UserTypeEnum.ADMIN.getCode(), "default", List.of("read"));

            ArgumentCaptor<OAuth2RefreshTokenDO> refreshCaptor = ArgumentCaptor.forClass(OAuth2RefreshTokenDO.class);
            verify(oauth2RefreshTokenMapper).insert(refreshCaptor.capture());
            assertThat(refreshCaptor.getValue().getClientId()).isEqualTo("default");
            assertThat(refreshCaptor.getValue().getScopes()).containsExactly("read");

            ArgumentCaptor<OAuth2AccessTokenDO> accessCaptor = ArgumentCaptor.forClass(OAuth2AccessTokenDO.class);
            verify(oauth2AccessTokenMapper).insert(accessCaptor.capture());
            OAuth2AccessTokenDO inserted = accessCaptor.getValue();
            assertThat(inserted.getAccessToken()).isNotBlank();
            assertThat(inserted.getRefreshToken()).isEqualTo(refreshCaptor.getValue().getRefreshToken());
            assertThat(inserted.getUserInfo().get(LoginUser.INFO_KEY_NICKNAME)).isEqualTo("管理员");
            assertThat(inserted.getUserInfo().get(LoginUser.INFO_KEY_DEPT_ID)).isEqualTo("10");
            assertThat(result).isSameAs(inserted);
        }

        @Test
        @DisplayName("用户编号为 0 → 不加载用户信息")
        void zeroUserId_emptyUserInfo() {
            when(oauth2ClientService.validOAuthClientFromCache("default"))
                    .thenReturn(client("default", 3600, 7200));

            service.createAccessToken(0L, UserTypeEnum.ADMIN.getCode(), "default", null);

            verify(adminUserApi, never()).getUser(any());
        }

        @Test
        @DisplayName("会员不存在 → 用户信息为空 Map")
        void memberMissing_emptyUserInfo() {
            when(oauth2ClientService.validOAuthClientFromCache("default"))
                    .thenReturn(client("default", 3600, 7200));
            when(memberAuthApi.getMember(9L)).thenReturn(null);

            service.createAccessToken(9L, UserTypeEnum.MEMBER.getCode(), "default", null);

            ArgumentCaptor<OAuth2AccessTokenDO> captor = ArgumentCaptor.forClass(OAuth2AccessTokenDO.class);
            verify(oauth2AccessTokenMapper).insert(captor.capture());
            assertThat(captor.getValue().getUserInfo()).isEmpty();
        }

        @Test
        @DisplayName("小程序会员昵称为 null → 昵称写空串")
        void miniappNicknameNull_blank() {
            when(oauth2ClientService.validOAuthClientFromCache("default"))
                    .thenReturn(client("default", 3600, 7200));
            MemberRespDTO member = new MemberRespDTO();
            member.setId(9L);
            when(memberAuthApi.getMember(9L)).thenReturn(member);

            service.createAccessToken(9L, UserTypeEnum.MINI_APP.getCode(), "default", null);

            ArgumentCaptor<OAuth2AccessTokenDO> captor = ArgumentCaptor.forClass(OAuth2AccessTokenDO.class);
            verify(oauth2AccessTokenMapper).insert(captor.capture());
            assertThat(captor.getValue().getUserInfo().get(LoginUser.INFO_KEY_NICKNAME)).isEmpty();
        }

        @Test
        @DisplayName("MCP 用户类型 → 不查询用户信息")
        void mcp_emptyUserInfo() {
            when(oauth2ClientService.validOAuthClientFromCache("default"))
                    .thenReturn(client("default", 3600, 7200));

            service.createAccessToken(9L, UserTypeEnum.MCP.getCode(), "default", null);

            ArgumentCaptor<OAuth2AccessTokenDO> captor = ArgumentCaptor.forClass(OAuth2AccessTokenDO.class);
            verify(oauth2AccessTokenMapper).insert(captor.capture());
            assertThat(captor.getValue().getUserInfo()).isEmpty();
            verify(adminUserApi, never()).getUser(any());
        }

        @Test
        @DisplayName("未知用户类型 → IllegalArgumentException")
        void unknownUserType_throws() {
            when(oauth2ClientService.validOAuthClientFromCache("default"))
                    .thenReturn(client("default", 3600, 7200));

            assertThatThrownBy(() -> service.createAccessToken(9L, 99, "default", null))
                    .isInstanceOf(IllegalArgumentException.class);
            verify(oauth2AccessTokenMapper, never()).insert(any(OAuth2AccessTokenDO.class));
        }
    }

    // ========== getAccessToken / checkAccessToken ==========

    @Nested
    @DisplayName("getAccessToken / checkAccessToken")
    class GetAndCheck {

        @Test
        @DisplayName("Redis 命中 → 直接返回，不查库")
        void redisHit() {
            OAuth2AccessTokenDO cached = accessToken("t", LocalDateTime.now().plusHours(1));
            when(oauth2AccessTokenRedisDAO.get("t")).thenReturn(cached);

            assertThat(service.getAccessToken("t")).isSameAs(cached);
            verify(oauth2AccessTokenMapper, never()).selectByAccessToken("t");
        }

        @Test
        @DisplayName("Redis 未命中且库中存在未过期 → 回写 Redis")
        void dbHit_notExpired_cached() {
            OAuth2AccessTokenDO db = accessToken("t", LocalDateTime.now().plusHours(1));
            when(oauth2AccessTokenMapper.selectByAccessToken("t")).thenReturn(db);

            assertThat(service.getAccessToken("t")).isSameAs(db);
            verify(oauth2AccessTokenRedisDAO).set(db);
        }

        @Test
        @DisplayName("库中存在但已过期 → 返回但不回写 Redis")
        void dbHit_expired_notCached() {
            OAuth2AccessTokenDO db = accessToken("t", LocalDateTime.now().minusMinutes(1));
            when(oauth2AccessTokenMapper.selectByAccessToken("t")).thenReturn(db);

            assertThat(service.getAccessToken("t")).isSameAs(db);
            verify(oauth2AccessTokenRedisDAO, never()).set(any());
        }

        @Test
        @DisplayName("访问令牌不存在但刷新令牌有效 → 用刷新令牌兑换")
        void refreshTokenFallback() {
            when(oauth2AccessTokenMapper.selectByAccessToken("r")).thenReturn(null);
            when(oauth2RefreshTokenMapper.selectByRefreshToken("r"))
                    .thenReturn(refreshToken("r", "default", LocalDateTime.now().plusHours(1)));
            mockAdminUser();

            OAuth2AccessTokenDO result = service.getAccessToken("r");

            assertThat(result).isNotNull();
            assertThat(result.getAccessToken()).isEqualTo("r");
            verify(oauth2AccessTokenRedisDAO).set(result);
        }

        @Test
        @DisplayName("刷新令牌也已过期 → 返回 null")
        void refreshTokenExpired_null() {
            when(oauth2AccessTokenMapper.selectByAccessToken("r")).thenReturn(null);
            when(oauth2RefreshTokenMapper.selectByRefreshToken("r"))
                    .thenReturn(refreshToken("r", "default", LocalDateTime.now().minusMinutes(1)));

            assertThat(service.getAccessToken("r")).isNull();
            verify(oauth2AccessTokenRedisDAO, never()).set(any());
        }

        @Test
        @DisplayName("check：令牌不存在 → UNAUTHORIZED")
        void checkMissing() {
            when(oauth2AccessTokenMapper.selectByAccessToken("t")).thenReturn(null);

            assertThatThrownBy(() -> service.checkAccessToken("t"))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getCode())
                    .isEqualTo(401);
        }

        @Test
        @DisplayName("check：令牌已过期 → UNAUTHORIZED")
        void checkExpired() {
            OAuth2AccessTokenDO expired = accessToken("t", LocalDateTime.now().minusMinutes(1));
            when(oauth2AccessTokenRedisDAO.get("t")).thenReturn(expired);

            assertThatThrownBy(() -> service.checkAccessToken("t"))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getCode())
                    .isEqualTo(401);
        }

        @Test
        @DisplayName("check：令牌有效 → 原样返回")
        void checkOk() {
            OAuth2AccessTokenDO valid = accessToken("t", LocalDateTime.now().plusHours(1));
            when(oauth2AccessTokenRedisDAO.get("t")).thenReturn(valid);

            assertThat(service.checkAccessToken("t")).isSameAs(valid);
        }
    }

    // ========== remove / page ==========

    @Nested
    @DisplayName("removeAccessToken / getAccessTokenPage")
    class RemoveAndPage {

        @Test
        @DisplayName("令牌不存在 → 返回 null，不删任何数据")
        void missing() {
            when(oauth2AccessTokenMapper.selectByAccessToken("t")).thenReturn(null);

            assertThat(service.removeAccessToken("t")).isNull();
            verify(oauth2AccessTokenMapper, never()).deleteById(any(Serializable.class));
        }

        @Test
        @DisplayName("令牌存在 → 删访问令牌、Redis 与刷新令牌")
        void success() {
            OAuth2AccessTokenDO token = accessToken("t", LocalDateTime.now().plusHours(1));
            when(oauth2AccessTokenMapper.selectByAccessToken("t")).thenReturn(token);

            assertThat(service.removeAccessToken("t")).isSameAs(token);

            verify(oauth2AccessTokenMapper).deleteById(1L);
            verify(oauth2AccessTokenRedisDAO).delete("t");
            verify(oauth2RefreshTokenMapper).deleteByRefreshToken("refresh");
        }

        @Test
        @DisplayName("分页查询直接透传 mapper")
        void pagePassthrough() {
            OAuth2AccessTokenPageReqVO reqVO = new OAuth2AccessTokenPageReqVO();
            PageResult<OAuth2AccessTokenDO> page = new PageResult<>(Collections.emptyList(), 0L);
            when(oauth2AccessTokenMapper.selectPage(reqVO)).thenReturn(page);

            assertThat(service.getAccessTokenPage(reqVO)).isSameAs(page);
        }
    }

    // ========== refreshAccessToken ==========

    @Nested
    @DisplayName("refreshAccessToken")
    class Refresh {

        @Test
        @DisplayName("刷新令牌不存在 → BAD_REQUEST")
        void missing() {
            when(oauth2RefreshTokenMapper.selectByRefreshToken("r")).thenReturn(null);

            assertThatThrownBy(() -> service.refreshAccessToken("r", "default"))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getCode())
                    .isEqualTo(400);
        }

        @Test
        @DisplayName("客户端编号不匹配 → BAD_REQUEST")
        void clientMismatch() {
            when(oauth2RefreshTokenMapper.selectByRefreshToken("r"))
                    .thenReturn(refreshToken("r", "other", LocalDateTime.now().plusHours(1)));
            when(oauth2ClientService.validOAuthClientFromCache("default"))
                    .thenReturn(client("default", 3600, 7200));

            assertThatThrownBy(() -> service.refreshAccessToken("r", "default"))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getCode())
                    .isEqualTo(400);
        }

        @Test
        @DisplayName("刷新令牌过期 → 删除刷新令牌并抛 UNAUTHORIZED")
        void expired() {
            OAuth2RefreshTokenDO refresh = refreshToken("r", "default", LocalDateTime.now().minusMinutes(1));
            when(oauth2RefreshTokenMapper.selectByRefreshToken("r")).thenReturn(refresh);
            when(oauth2ClientService.validOAuthClientFromCache("default"))
                    .thenReturn(client("default", 3600, 7200));
            when(oauth2AccessTokenMapper.selectListByRefreshToken("r")).thenReturn(Collections.emptyList());

            assertThatThrownBy(() -> service.refreshAccessToken("r", "default"))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getCode())
                    .isEqualTo(401);
            verify(oauth2RefreshTokenMapper).deleteById(3L);
        }

        @Test
        @DisplayName("刷新成功 → 删除旧访问令牌后签发新令牌")
        void success() {
            OAuth2RefreshTokenDO refresh = refreshToken("r", "default", LocalDateTime.now().plusHours(1));
            when(oauth2RefreshTokenMapper.selectByRefreshToken("r")).thenReturn(refresh);
            when(oauth2ClientService.validOAuthClientFromCache("default"))
                    .thenReturn(client("default", 3600, 7200));
            OAuth2AccessTokenDO old = accessToken("old", LocalDateTime.now().plusHours(1));
            when(oauth2AccessTokenMapper.selectListByRefreshToken("r")).thenReturn(List.of(old));
            mockAdminUser();

            OAuth2AccessTokenDO result = service.refreshAccessToken("r", "default");

            verify(oauth2AccessTokenMapper).deleteByIds(anyCollection());
            verify(oauth2AccessTokenRedisDAO).deleteList(anyCollection());
            assertThat(result.getAccessToken()).isNotEqualTo("old");
            verify(oauth2AccessTokenRedisDAO).set(result);
        }
    }

    // ========== createMcpAccessToken ==========

    @Nested
    @DisplayName("createMcpAccessToken")
    class Mcp {

        @BeforeEach
        void setUp() {
            AuthenticationHolder.setLoginUserId(request, 9L);
        }

        private void mockMcpClient(int accessSeconds, int refreshSeconds) {
            when(oauth2ClientService.validOAuthClientFromCache(OAuth2ClientEnum.MCP.code()))
                    .thenReturn(client(OAuth2ClientEnum.MCP.code(), accessSeconds, refreshSeconds));
        }

        @Test
        @DisplayName("请求体为 null → 默认 8 小时，刷新令牌与访问令牌同时截止")
        void nullReqVO_defaults() {
            mockMcpClient(600, 1200);

            OAuth2AccessTokenDO result = service.createMcpAccessToken(null);

            assertThat(result.getUserType()).isEqualTo(UserTypeEnum.MCP.getCode());
            assertThat(result.getExpiresTime()).isAfter(LocalDateTime.now().plusHours(7));
            assertThat(result.getExpiresTime()).isBefore(LocalDateTime.now().plusHours(9));
            ArgumentCaptor<OAuth2RefreshTokenDO> captor = ArgumentCaptor.forClass(OAuth2RefreshTokenDO.class);
            verify(oauth2RefreshTokenMapper).insert(captor.capture());
            assertThat(captor.getValue().getExpiresTime()).isEqualTo(result.getExpiresTime());
        }

        @Test
        @DisplayName("显式过期时间晚于当前 → 直接使用")
        void explicitFutureExpires() {
            mockMcpClient(600, 1200);
            LocalDateTime expires = LocalDateTime.now().plusDays(1);
            OAuth2McpTokenCreateReqVO reqVO = new OAuth2McpTokenCreateReqVO();
            reqVO.setExpiresTime(expires);

            assertThat(service.createMcpAccessToken(reqVO).getExpiresTime()).isEqualTo(expires);
        }

        @Test
        @DisplayName("显式过期时间不晚于当前 → BAD_REQUEST")
        void explicitPastExpires() {
            mockMcpClient(600, 1200);
            OAuth2McpTokenCreateReqVO reqVO = new OAuth2McpTokenCreateReqVO();
            reqVO.setExpiresTime(LocalDateTime.now().minusMinutes(1));

            assertThatThrownBy(() -> service.createMcpAccessToken(reqVO))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getCode())
                    .isEqualTo(400);
            verify(oauth2RefreshTokenMapper, never()).insert(any(OAuth2RefreshTokenDO.class));
        }

        @Test
        @DisplayName("显式过期时间超过 30 天 → BAD_REQUEST")
        void explicitBeyond30Days() {
            mockMcpClient(600, 1200);
            OAuth2McpTokenCreateReqVO reqVO = new OAuth2McpTokenCreateReqVO();
            reqVO.setExpiresTime(LocalDateTime.now().plusDays(31));

            assertThatThrownBy(() -> service.createMcpAccessToken(reqVO))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getCode())
                    .isEqualTo(400);
            verify(oauth2RefreshTokenMapper, never()).insert(any(OAuth2RefreshTokenDO.class));
        }

        @Test
        @DisplayName("同时有效已有 5 个 → 拒绝再签发")
        void rejectWhenFiveActive() {
            mockMcpClient(600, 1200);
            when(oauth2AccessTokenMapper.selectActiveCount(9L, UserTypeEnum.MCP.getCode(), OAuth2ClientEnum.MCP.code()))
                    .thenReturn(5L);

            assertThatThrownBy(() -> service.createMcpAccessToken(null))
                    .isInstanceOf(ServiceException.class)
                    .hasMessageContaining("5");
            verify(oauth2RefreshTokenMapper, never()).insert(any(OAuth2RefreshTokenDO.class));
        }
    }
}
