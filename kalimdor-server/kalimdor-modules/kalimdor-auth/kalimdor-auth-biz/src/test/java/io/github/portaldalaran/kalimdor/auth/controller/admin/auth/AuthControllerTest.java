package io.github.portaldalaran.kalimdor.auth.controller.admin.auth;

import io.github.portaldalaran.kalimdor.auth.controller.admin.auth.vo.AuthLoginReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.auth.vo.AuthLoginRespVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.auth.vo.AuthPermissionInfoRespVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.auth.vo.AuthRegisterReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.auth.vo.AuthResetPasswordReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.auth.vo.AuthSmsLoginReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.auth.vo.AuthSmsSendReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.auth.vo.AuthSocialLoginReqVO;
import io.github.portaldalaran.kalimdor.auth.enums.logger.LoginLogTypeEnum;
import io.github.portaldalaran.kalimdor.auth.enums.social.SocialTypeEnum;
import io.github.portaldalaran.kalimdor.auth.service.auth.AdminAuthService;
import io.github.portaldalaran.kalimdor.auth.service.social.SocialClientService;
import io.github.portaldalaran.kalimdor.auth.support.MockMvcTestSupport;
import io.github.portaldalaran.kalimdor.framework.core.enums.UserTypeEnum;
import io.github.portaldalaran.kalimdor.framework.security.config.SecurityProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Set;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link AuthController} 切片测试——请求校验、参数绑定与统一异常返回。
 */
@ExtendWith(MockitoExtension.class)
class AuthControllerTest extends MockMvcTestSupport {

    @Mock
    private AdminAuthService authService;

    @Mock
    private SocialClientService socialClientService;

    @InjectMocks
    private AuthController controller;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(controller, "securityProperties", new SecurityProperties());
        initMockMvc(controller);
    }

    private static AuthLoginRespVO loginResp() {
        return AuthLoginRespVO.builder()
                .userId(1L).accessToken("at").refreshToken("rt").build();
    }

    @Nested
    @DisplayName("POST /auth/login")
    class Login {

        @Test
        @DisplayName("合法请求 → 返回令牌")
        void success() throws Exception {
            when(authService.login(any())).thenReturn(loginResp());
            AuthLoginReqVO req = AuthLoginReqVO.builder().username("admin").password("123456").build();

            mockMvc.perform(post("/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json(req)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.data.accessToken").value("at"))
                    .andExpect(jsonPath("$.data.refreshToken").value("rt"));

            verify(authService).login(any());
        }

        @Test
        @DisplayName("账号含非法字符 → 400 且提示账号格式")
        void invalidUsername() throws Exception {
            mockMvc.perform(post("/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"username\":\"abcde!\",\"password\":\"123456\"}"))
                    .andExpect(jsonPath("$.code").value(400))
                    .andExpect(jsonPath("$.msg", containsString("账号格式为数字以及字母")));

            verify(authService, never()).login(any());
        }

        @Test
        @DisplayName("传了 socialType + socialState 但没传 socialCode → 400")
        void missingSocialCode() throws Exception {
            mockMvc.perform(post("/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"username\":\"admin\",\"password\":\"123456\",\"socialType\":10,\"socialState\":\"st\"}"))
                    .andExpect(jsonPath("$.code").value(400))
                    .andExpect(jsonPath("$.msg", containsString("授权码不能为空")));
        }

        @Test
        @DisplayName("传了 socialType + socialCode 但没传 socialState → 400")
        void missingSocialState() throws Exception {
            mockMvc.perform(post("/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"username\":\"admin\",\"password\":\"123456\",\"socialType\":10,\"socialCode\":\"cd\"}"))
                    .andExpect(jsonPath("$.code").value(400))
                    .andExpect(jsonPath("$.msg", containsString("授权 state 不能为空")));
        }
    }

    @Nested
    @DisplayName("POST /auth/logout")
    class Logout {

        @Test
        @DisplayName("带 Bearer 令牌 → 调 Service 并去掉前缀")
        void withToken() throws Exception {
            mockMvc.perform(post("/auth/logout").header("Authorization", "Bearer token-1"))
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.data").value(true));

            verify(authService).logout("token-1", LoginLogTypeEnum.LOGOUT_SELF.getType());
        }

        @Test
        @DisplayName("没有令牌 → 不调 Service，仍返回成功")
        void withoutToken() throws Exception {
            mockMvc.perform(post("/auth/logout"))
                    .andExpect(jsonPath("$.code").value(0));

            verify(authService, never()).logout(any(), any());
        }
    }

    @Nested
    @DisplayName("POST /auth/refresh-token")
    class RefreshToken {

        @Test
        @DisplayName("refreshToken 透传")
        void success() throws Exception {
            when(authService.refreshToken("rt")).thenReturn(loginResp());

            mockMvc.perform(post("/auth/refresh-token").param("refreshToken", "rt"))
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.data.accessToken").value("at"));

            verify(authService).refreshToken("rt");
        }

        @Test
        @DisplayName("缺少 refreshToken → 400 请求参数缺失")
        void missing() throws Exception {
            mockMvc.perform(post("/auth/refresh-token"))
                    .andExpect(jsonPath("$.code").value(400))
                    .andExpect(jsonPath("$.msg", containsString("请求参数缺失")));
        }
    }

    @Nested
    @DisplayName("GET /auth/get-permission-info")
    class PermissionInfo {

        @Test
        @DisplayName("返回用户、角色与权限")
        void success() throws Exception {
            AuthPermissionInfoRespVO resp = AuthPermissionInfoRespVO.builder()
                    .user(new AuthPermissionInfoRespVO.UserVO(1L, "管理员", "a.png", 10L))
                    .roles(Set.of("admin"))
                    .permissions(Set.of("system:user:query"))
                    .build();
            when(authService.getPermissionInfo()).thenReturn(resp);

            mockMvc.perform(get("/auth/get-permission-info"))
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.data.user.id").value(1))
                    .andExpect(jsonPath("$.data.user.nickname").value("管理员"))
                    .andExpect(jsonPath("$.data.roles[0]").value("admin"))
                    .andExpect(jsonPath("$.data.permissions[0]").value("system:user:query"));
        }
    }

    @Nested
    @DisplayName("POST /auth/register")
    class Register {

        @Test
        @DisplayName("合法请求 → 返回令牌")
        void success() throws Exception {
            when(authService.register(any())).thenReturn(loginResp());
            AuthRegisterReqVO req = new AuthRegisterReqVO();
            req.setUsername("newuser");
            req.setNickname("新用户");
            req.setPassword("123456");

            mockMvc.perform(post("/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json(req)))
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.data.userId").value(1));

            verify(authService).register(any());
        }

        @Test
        @DisplayName("昵称为空 → 400")
        void blankNickname() throws Exception {
            mockMvc.perform(post("/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"username\":\"newuser\",\"password\":\"123456\"}"))
                    .andExpect(jsonPath("$.code").value(400))
                    .andExpect(jsonPath("$.msg", containsString("用户昵称不能为空")));
        }
    }

    @Nested
    @DisplayName("短信相关")
    class Sms {

        @Test
        @DisplayName("短信登录 → 令牌")
        void smsLogin() throws Exception {
            when(authService.smsLogin(any())).thenReturn(loginResp());
            AuthSmsLoginReqVO req = AuthSmsLoginReqVO.builder().mobile("13800000000").code("1234").build();

            mockMvc.perform(post("/auth/sms-login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json(req)))
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.data.accessToken").value("at"));
        }

        @Test
        @DisplayName("发送验证码 → 透传 mobile 与 scene")
        void sendSmsCode() throws Exception {
            // scene 21 = ADMIN_MEMBER_LOGIN
            AuthSmsSendReqVO req = AuthSmsSendReqVO.builder()
                    .mobile("13800000000").scene(21).build();

            mockMvc.perform(post("/auth/send-sms-code")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json(req)))
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.data").value(true));

            verify(authService).sendSmsCode(any());
        }

        @Test
        @DisplayName("手机号格式错误 → 400")
        void invalidMobile() throws Exception {
            mockMvc.perform(post("/auth/send-sms-code")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"mobile\":\"123\",\"scene\":21}"))
                    .andExpect(jsonPath("$.code").value(400));

            verify(authService, never()).sendSmsCode(any());
        }

        @Test
        @DisplayName("重置密码 → 成功")
        void resetPassword() throws Exception {
            AuthResetPasswordReqVO req = AuthResetPasswordReqVO.builder()
                    .mobile("13800000000").code("1234").password("newpass1").build();

            mockMvc.perform(post("/auth/reset-password")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json(req)))
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.data").value(true));

            verify(authService).resetPassword(any());
        }
    }

    @Nested
    @DisplayName("社交相关")
    class Social {

        @Test
        @DisplayName("授权跳转 → 拼出 URL")
        void redirect() throws Exception {
            when(socialClientService.getAuthorizeUrl(eq(SocialTypeEnum.GITEE.getType()),
                    eq(UserTypeEnum.ADMIN.getCode()), eq("http://x"))).thenReturn("https://auth");

            mockMvc.perform(get("/auth/social-auth-redirect")
                            .param("type", String.valueOf(SocialTypeEnum.GITEE.getType()))
                            .param("redirectUri", "http://x"))
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.data").value("https://auth"));
        }

        @Test
        @DisplayName("社交快捷登录 → 令牌")
        void socialLogin() throws Exception {
            when(authService.socialLogin(any())).thenReturn(loginResp());
            AuthSocialLoginReqVO req = AuthSocialLoginReqVO.builder()
                    .type(SocialTypeEnum.GITEE.getType()).code("c").state("s").build();

            mockMvc.perform(post("/auth/social-login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json(req)))
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.data.accessToken").value("at"));
        }
    }
}
