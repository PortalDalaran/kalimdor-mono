package io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2;

import io.github.portaldalaran.kalimdor.auth.dal.dataobject.oauth2.OAuth2AccessTokenDO;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.oauth2.OAuth2ApproveDO;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.oauth2.OAuth2ClientDO;
import io.github.portaldalaran.kalimdor.auth.service.oauth2.OAuth2ApproveService;
import io.github.portaldalaran.kalimdor.auth.service.oauth2.OAuth2ClientService;
import io.github.portaldalaran.kalimdor.auth.service.oauth2.OAuth2GrantService;
import io.github.portaldalaran.kalimdor.auth.service.oauth2.OAuth2TokenService;
import io.github.portaldalaran.kalimdor.auth.support.MockMvcTestSupport;
import io.github.portaldalaran.kalimdor.framework.core.enums.UserTypeEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link OAuth2OpenController} 切片：令牌端点四种授权、吊销、校验，以及授权页。
 * 没有登录用户时用户编号是 null，用户类型固定为管理员。
 * {@code scope} 为空会在拆范围时空指针；缺少 Authorization 头也会空指针。空白 Basic 才走到「未传递客户端」的 400。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class OAuth2OpenControllerTest extends MockMvcTestSupport {

    private static final String REDIRECT = "https://example.com/cb";

    @Mock
    private OAuth2GrantService oauth2GrantService;
    @Mock
    private OAuth2ClientService oauth2ClientService;
    @Mock
    private OAuth2ApproveService oauth2ApproveService;
    @Mock
    private OAuth2TokenService oauth2TokenService;

    @InjectMocks
    private OAuth2OpenController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static String basic() {
        String raw = Base64.getEncoder().encodeToString("default:secret".getBytes(StandardCharsets.UTF_8));
        return "Basic " + raw;
    }

    private static OAuth2ClientDO client() {
        OAuth2ClientDO client = new OAuth2ClientDO();
        client.setClientId("default");
        client.setName("默认客户端");
        client.setLogo("https://example.com/logo.png");
        client.setScopes(List.of("user.read"));
        return client;
    }

    private static OAuth2AccessTokenDO token() {
        OAuth2AccessTokenDO token = new OAuth2AccessTokenDO();
        token.setAccessToken("tok-1");
        token.setScopes(List.of("user.read"));
        token.setExpiresTime(LocalDateTime.now().plusHours(1));
        return token;
    }

    private void stubClient(String grantType, String redirectUri) {
        when(oauth2ClientService.validOAuthClientFromCache(eq("default"), eq("secret"), eq(grantType),
                eq(List.of("user.read")), redirectUri == null ? isNull() : eq(redirectUri))).thenReturn(client());
    }

    @Test
    @DisplayName("未知授权类型返回 400")
    void unknownGrant() throws Exception {
        mockMvc.perform(post("/auth/oauth2/token")
                        .param("grant_type", "nope")
                        .param("scope", "user.read"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg", containsString("未知授权类型")));

        verify(oauth2GrantService, never()).grantClientCredentials(any(), any());
    }

    @Test
    @DisplayName("令牌接口拒绝 implicit")
    void implicitRejected() throws Exception {
        mockMvc.perform(post("/auth/oauth2/token")
                        .param("grant_type", "implicit")
                        .param("scope", "user.read"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg", containsString("implicit")));
    }

    @Test
    @DisplayName("缺少 Authorization 头时返回 500")
    void missingAuthorization() throws Exception {
        mockMvc.perform(post("/auth/oauth2/token")
                        .param("grant_type", "client_credentials")
                        .param("scope", "user.read"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }

    @Test
    @DisplayName("空白 Basic 且没有客户端参数时返回 400")
    void blankBasic() throws Exception {
        mockMvc.perform(post("/auth/oauth2/token")
                        .header("Authorization", "Basic ")
                        .param("grant_type", "client_credentials")
                        .param("scope", "user.read"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg", containsString("client_id")));
    }

    @Test
    @DisplayName("scope 缺失时返回 500")
    void missingScope() throws Exception {
        mockMvc.perform(post("/auth/oauth2/token")
                        .header("Authorization", basic())
                        .param("grant_type", "client_credentials"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }

    @Test
    @DisplayName("客户端模式返回访问令牌")
    void clientCredentials() throws Exception {
        stubClient("client_credentials", null);
        when(oauth2GrantService.grantClientCredentials(eq("default"), eq(List.of("user.read")))).thenReturn(token());

        mockMvc.perform(post("/auth/oauth2/token")
                        .header("Authorization", basic())
                        .param("grant_type", "client_credentials")
                        .param("scope", "user.read"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.access_token").value("tok-1"))
                .andExpect(jsonPath("$.data.token_type").value("bearer"))
                .andExpect(jsonPath("$.data.scope").value("user.read"));
    }

    @Test
    @DisplayName("密码模式把账号交给授予服务")
    void passwordGrant() throws Exception {
        stubClient("password", null);
        when(oauth2GrantService.grantPassword(eq("admin"), eq("pwd"), eq("default"), eq(List.of("user.read"))))
                .thenReturn(token());

        mockMvc.perform(post("/auth/oauth2/token")
                        .header("Authorization", basic())
                        .param("grant_type", "password")
                        .param("username", "admin")
                        .param("password", "pwd")
                        .param("scope", "user.read"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.access_token").value("tok-1"));
    }

    @Test
    @DisplayName("授权码模式把 code 交给授予服务")
    void authorizationCode() throws Exception {
        stubClient("authorization_code", REDIRECT);
        when(oauth2GrantService.grantAuthorizationCodeForAccessToken("default", "auth-code", REDIRECT, "xyz"))
                .thenReturn(token());

        mockMvc.perform(post("/auth/oauth2/token")
                        .header("Authorization", basic())
                        .param("grant_type", "authorization_code")
                        .param("code", "auth-code")
                        .param("redirect_uri", REDIRECT)
                        .param("state", "xyz")
                        .param("scope", "user.read"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.access_token").value("tok-1"));
    }

    @Test
    @DisplayName("刷新模式把刷新令牌交给授予服务")
    void refreshGrant() throws Exception {
        stubClient("refresh_token", null);
        when(oauth2GrantService.grantRefreshToken("rt-1", "default")).thenReturn(token());

        mockMvc.perform(post("/auth/oauth2/token")
                        .header("Authorization", basic())
                        .param("grant_type", "refresh_token")
                        .param("refresh_token", "rt-1")
                        .param("scope", "user.read"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.access_token").value("tok-1"));
    }

    @Test
    @DisplayName("授予结果为空时返回 500")
    void nullToken() throws Exception {
        stubClient("client_credentials", null);
        when(oauth2GrantService.grantClientCredentials(any(), any())).thenReturn(null);

        mockMvc.perform(post("/auth/oauth2/token")
                        .header("Authorization", basic())
                        .param("grant_type", "client_credentials")
                        .param("scope", "user.read"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }

    @Test
    @DisplayName("吊销令牌返回服务结果")
    void revoke() throws Exception {
        when(oauth2ClientService.validOAuthClientFromCache(eq("default"), eq("secret"), isNull(), isNull(), isNull()))
                .thenReturn(client());
        when(oauth2GrantService.revokeToken("default", "tok-1")).thenReturn(true);

        mockMvc.perform(delete("/auth/oauth2/token")
                        .header("Authorization", basic())
                        .param("token", "tok-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    @DisplayName("校验令牌时用户类型写成管理员")
    void checkToken() throws Exception {
        when(oauth2ClientService.validOAuthClientFromCache(eq("default"), eq("secret"), isNull(), isNull(), isNull()))
                .thenReturn(client());
        when(oauth2TokenService.checkAccessToken("tok-1")).thenReturn(token());

        mockMvc.perform(post("/auth/oauth2/check-token")
                        .header("Authorization", basic())
                        .param("token", "tok-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.access_token").value("tok-1"))
                .andExpect(jsonPath("$.data.user_type").value(UserTypeEnum.ADMIN.getCode()));
    }

    @Test
    @DisplayName("授权页返回客户端名和未勾选的范围")
    void authorizeInfo() throws Exception {
        when(oauth2ClientService.validOAuthClientFromCache("default")).thenReturn(client());
        OAuth2ApproveDO approve = new OAuth2ApproveDO();
        approve.setScope("user.read");
        approve.setApproved(false);
        when(oauth2ApproveService.getApproveList(isNull(), eq(UserTypeEnum.ADMIN.getCode()), eq("default")))
                .thenReturn(List.of(approve));

        mockMvc.perform(get("/auth/oauth2/authorize").param("clientId", "default"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.client.name").value("默认客户端"))
                .andExpect(jsonPath("$.data.scopes[0].key").value("user.read"))
                .andExpect(jsonPath("$.data.scopes[0].value").value(false));
    }

    @Test
    @DisplayName("不能自动授权时返回空地址")
    void autoApproveSkipped() throws Exception {
        when(oauth2ClientService.validOAuthClientFromCache(eq("default"), isNull(), eq("authorization_code"),
                any(), eq(REDIRECT))).thenReturn(client());
        when(oauth2ApproveService.checkForPreApproval(isNull(), eq(UserTypeEnum.ADMIN.getCode()), eq("default"), any()))
                .thenReturn(false);

        mockMvc.perform(post("/auth/oauth2/authorize")
                        .param("response_type", "code")
                        .param("client_id", "default")
                        .param("scope", "{\"user.read\":true}")
                        .param("redirect_uri", REDIRECT)
                        .param("auto_approve", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(nullValue()));
    }

    @Test
    @DisplayName("用户拒绝时重定向带 access_denied")
    void denied() throws Exception {
        when(oauth2ClientService.validOAuthClientFromCache(eq("default"), isNull(), eq("authorization_code"),
                any(), eq(REDIRECT))).thenReturn(client());
        when(oauth2ApproveService.updateAfterApproval(isNull(), eq(UserTypeEnum.ADMIN.getCode()), eq("default"), any()))
                .thenReturn(false);

        mockMvc.perform(post("/auth/oauth2/authorize")
                        .param("response_type", "code")
                        .param("client_id", "default")
                        .param("scope", "{\"user.read\":false}")
                        .param("redirect_uri", REDIRECT)
                        .param("auto_approve", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", containsString("access_denied")));
    }

    @Test
    @DisplayName("授权码模式重定向带上 code")
    void codeRedirect() throws Exception {
        when(oauth2ClientService.validOAuthClientFromCache(eq("default"), isNull(), eq("authorization_code"),
                any(), eq(REDIRECT))).thenReturn(client());
        when(oauth2ApproveService.updateAfterApproval(isNull(), eq(UserTypeEnum.ADMIN.getCode()), eq("default"), any()))
                .thenReturn(true);
        when(oauth2GrantService.grantAuthorizationCodeForCode(isNull(), eq(UserTypeEnum.ADMIN.getCode()),
                eq("default"), eq(List.of("user.read")), eq(REDIRECT), isNull())).thenReturn("code-1");

        mockMvc.perform(post("/auth/oauth2/authorize")
                        .param("response_type", "code")
                        .param("client_id", "default")
                        .param("scope", "{\"user.read\":true}")
                        .param("redirect_uri", REDIRECT)
                        .param("auto_approve", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", containsString("code=code-1")));
    }

    @Test
    @DisplayName("简化模式重定向带上 access_token")
    void implicitRedirect() throws Exception {
        when(oauth2ClientService.validOAuthClientFromCache(eq("default"), isNull(), eq("implicit"),
                any(), eq(REDIRECT))).thenReturn(client());
        when(oauth2ApproveService.updateAfterApproval(isNull(), eq(UserTypeEnum.ADMIN.getCode()), eq("default"), any()))
                .thenReturn(true);
        when(oauth2GrantService.grantImplicit(isNull(), eq(UserTypeEnum.ADMIN.getCode()), eq("default"),
                eq(List.of("user.read")))).thenReturn(token());

        mockMvc.perform(post("/auth/oauth2/authorize")
                        .param("response_type", "token")
                        .param("client_id", "default")
                        .param("scope", "{\"user.read\":true}")
                        .param("redirect_uri", REDIRECT)
                        .param("auto_approve", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", containsString("access_token=tok-1")));
    }

    @Test
    @DisplayName("response_type 不是 code 或 token 时返回 400")
    void badResponseType() throws Exception {
        mockMvc.perform(post("/auth/oauth2/authorize")
                        .param("response_type", "foo")
                        .param("client_id", "default")
                        .param("redirect_uri", REDIRECT)
                        .param("auto_approve", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg", containsString("response_type")));
    }
}
