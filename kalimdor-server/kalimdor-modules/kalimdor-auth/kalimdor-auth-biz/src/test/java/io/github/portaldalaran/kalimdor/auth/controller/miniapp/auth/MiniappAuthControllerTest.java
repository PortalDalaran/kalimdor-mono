package io.github.portaldalaran.kalimdor.auth.controller.miniapp.auth;

import io.github.portaldalaran.kalimdor.auth.controller.miniapp.auth.vo.MiniappAuthLoginRespVO;
import io.github.portaldalaran.kalimdor.auth.controller.miniapp.auth.vo.MiniappAuthRefreshTokenReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.miniapp.auth.vo.MiniappAuthResetPasswordReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.miniapp.auth.vo.MiniappAuthSmsCodeReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.miniapp.auth.vo.MiniappAuthSmsSendReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.miniapp.auth.vo.MiniappAuthWechatLoginReqVO;
import io.github.portaldalaran.kalimdor.auth.service.auth.MiniappAuthService;
import io.github.portaldalaran.kalimdor.auth.support.MockMvcTestSupport;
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

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link MiniappAuthController} 切片测试——请求校验、参数绑定、登出令牌解析。
 */
@ExtendWith(MockitoExtension.class)
class MiniappAuthControllerTest extends MockMvcTestSupport {

    @Mock
    private MiniappAuthService miniappAuthService;

    @InjectMocks
    private MiniappAuthController controller;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(controller, "securityProperties", new SecurityProperties());
        initMockMvc(controller);
    }

    private static MiniappAuthLoginRespVO loginResp() {
        return MiniappAuthLoginRespVO.builder()
                .userId(5L).accessToken("at").refreshToken("rt").needBindPhone(false).build();
    }

    @Nested
    @DisplayName("POST /member/auth/send-sms-code")
    class SendSmsCode {

        @Test
        @DisplayName("合法场景 → 成功")
        void success() throws Exception {
            // scene 11 = MINIAPP_LOGIN
            MiniappAuthSmsSendReqVO req = new MiniappAuthSmsSendReqVO();
            req.setMobile("13800000000");
            req.setScene(11);

            mockMvc.perform(post("/member/auth/send-sms-code")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json(req)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.data").value(true));

            verify(miniappAuthService).sendSmsCode(any());
        }

        @Test
        @DisplayName("非法场景编号 → 400")
        void invalidScene() throws Exception {
            mockMvc.perform(post("/member/auth/send-sms-code")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"mobile\":\"13800000000\",\"scene\":999}"))
                    .andExpect(jsonPath("$.code").value(400));

            verify(miniappAuthService, never()).sendSmsCode(any());
        }
    }

    @Nested
    @DisplayName("注册 / 短信登录")
    class SmsAuth {

        @Test
        @DisplayName("注册 → 返回令牌")
        void register() throws Exception {
            when(miniappAuthService.register(any())).thenReturn(loginResp());
            MiniappAuthSmsCodeReqVO req = new MiniappAuthSmsCodeReqVO();
            req.setMobile("13800000000");
            req.setCode("1234");

            mockMvc.perform(post("/member/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json(req)))
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.data.userId").value(5))
                    .andExpect(jsonPath("$.data.accessToken").value("at"));
        }

        @Test
        @DisplayName("短信登录 → 返回令牌")
        void loginSms() throws Exception {
            when(miniappAuthService.smsLogin(any())).thenReturn(loginResp());
            MiniappAuthSmsCodeReqVO req = new MiniappAuthSmsCodeReqVO();
            req.setMobile("13800000000");
            req.setCode("1234");

            mockMvc.perform(post("/member/auth/login-sms")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json(req)))
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.data.accessToken").value("at"));
        }

        @Test
        @DisplayName("手机号格式错误 → 400")
        void invalidMobile() throws Exception {
            mockMvc.perform(post("/member/auth/login-sms")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"mobile\":\"123\",\"code\":\"1234\"}"))
                    .andExpect(jsonPath("$.code").value(400));

            verify(miniappAuthService, never()).smsLogin(any());
        }
    }

    @Nested
    @DisplayName("微信登录 / 绑手机")
    class Wechat {

        @Test
        @DisplayName("微信登录 → 返回 needBindPhone")
        void loginWechat() throws Exception {
            when(miniappAuthService.wechatLogin(any())).thenReturn(MiniappAuthLoginRespVO.builder()
                    .userId(6L).accessToken("at").needBindPhone(true).build());
            MiniappAuthWechatLoginReqVO req = new MiniappAuthWechatLoginReqVO();
            req.setCode("wx-code");

            mockMvc.perform(post("/member/auth/login-wechat")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json(req)))
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.data.needBindPhone").value(true));
        }

        @Test
        @DisplayName("微信 code 为空 → 400")
        void blankCode() throws Exception {
            mockMvc.perform(post("/member/auth/login-wechat")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(jsonPath("$.code").value(400))
                    .andExpect(jsonPath("$.msg", containsString("微信 code 不能为空")));
        }

        @Test
        @DisplayName("绑手机手机号格式错误 → 400，且不进入业务")
        void bindPhoneInvalidMobile() throws Exception {
            mockMvc.perform(post("/member/auth/bind-phone")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"mobile\":\"123\"}"))
                    .andExpect(jsonPath("$.code").value(400));

            verify(miniappAuthService, never()).bindPhone(any(), any());
        }
    }

    @Nested
    @DisplayName("找回密码 / 刷新 / 登出")
    class Others {

        @Test
        @DisplayName("重置密码 → 成功")
        void resetPassword() throws Exception {
            MiniappAuthResetPasswordReqVO req = new MiniappAuthResetPasswordReqVO();
            req.setMobile("13800000000");
            req.setCode("1234");
            req.setPassword("newpass1");

            mockMvc.perform(post("/member/auth/reset-password")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json(req)))
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.data").value(true));

            verify(miniappAuthService).resetPassword(any());
        }

        @Test
        @DisplayName("刷新令牌 → refreshToken 透传")
        void refresh() throws Exception {
            when(miniappAuthService.refreshToken("rt")).thenReturn(loginResp());
            MiniappAuthRefreshTokenReqVO req = new MiniappAuthRefreshTokenReqVO();
            req.setRefreshToken("rt");

            mockMvc.perform(post("/member/auth/refresh-token")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json(req)))
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.data.accessToken").value("at"));

            verify(miniappAuthService).refreshToken("rt");
        }

        @Test
        @DisplayName("刷新令牌为空 → 400")
        void blankRefresh() throws Exception {
            mockMvc.perform(post("/member/auth/refresh-token")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"refreshToken\":\"\"}"))
                    .andExpect(jsonPath("$.code").value(400))
                    .andExpect(jsonPath("$.msg", containsString("刷新令牌不能为空")));
        }

        @Test
        @DisplayName("带 Bearer 登出 → 去掉前缀后调 Service")
        void logoutWithToken() throws Exception {
            mockMvc.perform(post("/member/auth/logout").header("Authorization", "Bearer t1"))
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.data").value(true));

            verify(miniappAuthService).logout("t1");
        }

        @Test
        @DisplayName("没有令牌 → 不调 Service，仍返回成功")
        void logoutWithoutToken() throws Exception {
            mockMvc.perform(post("/member/auth/logout"))
                    .andExpect(jsonPath("$.code").value(0));

            verify(miniappAuthService, never()).logout(any());
        }
    }
}
