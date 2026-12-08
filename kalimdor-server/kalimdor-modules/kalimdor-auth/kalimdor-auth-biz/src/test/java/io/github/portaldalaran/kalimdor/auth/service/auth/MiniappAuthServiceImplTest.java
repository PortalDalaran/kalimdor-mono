package io.github.portaldalaran.kalimdor.auth.service.auth;

import cn.binarywang.wx.miniapp.bean.WxMaPhoneNumberInfo;
import io.github.portaldalaran.kalimdor.auth.api.logger.dto.LoginLogCreateReqDTO;
import io.github.portaldalaran.kalimdor.auth.controller.miniapp.auth.vo.MiniappAuthBindPhoneReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.miniapp.auth.vo.MiniappAuthLoginRespVO;
import io.github.portaldalaran.kalimdor.auth.controller.miniapp.auth.vo.MiniappAuthResetPasswordReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.miniapp.auth.vo.MiniappAuthSmsCodeReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.miniapp.auth.vo.MiniappAuthSmsSendReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.miniapp.auth.vo.MiniappAuthWechatLoginReqVO;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.oauth2.OAuth2AccessTokenDO;
import io.github.portaldalaran.kalimdor.auth.enums.social.SocialTypeEnum;
import io.github.portaldalaran.kalimdor.auth.service.logger.LoginLogService;
import io.github.portaldalaran.kalimdor.auth.service.oauth2.OAuth2TokenService;
import io.github.portaldalaran.kalimdor.auth.service.social.SocialClientService;
import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.enums.UserTypeEnum;
import io.github.portaldalaran.kalimdor.framework.core.exception.ServiceException;
import io.github.portaldalaran.kalimdor.infra.api.sms.SmsCodeApi;
import io.github.portaldalaran.kalimdor.infra.api.sms.dto.code.SmsCodeSendReqDTO;
import io.github.portaldalaran.kalimdor.infra.api.sms.dto.code.SmsCodeUseReqDTO;
import io.github.portaldalaran.kalimdor.infra.enums.sms.SmsSceneEnum;
import io.github.portaldalaran.kalimdor.sample.api.member.MemberAuthApi;
import io.github.portaldalaran.kalimdor.sample.api.member.dto.MemberRespDTO;
import me.zhyd.oauth.model.AuthToken;
import me.zhyd.oauth.model.AuthUser;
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

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link MiniappAuthServiceImpl} 窄测——覆盖发码、注册/短信/微信登录、绑手机、改密、登出/刷新。
 */
@ExtendWith(MockitoExtension.class)
class MiniappAuthServiceImplTest {

    @InjectMocks
    private MiniappAuthServiceImpl service;

    @Mock
    private MemberAuthApi memberAuthApi;
    @Mock
    private SmsCodeApi smsCodeApi;
    @Mock
    private OAuth2TokenService oauth2TokenService;
    @Mock
    private LoginLogService loginLogService;
    @Mock
    private SocialClientService socialClientService;

    @BeforeEach
    void setUp() {
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(new MockHttpServletRequest()));
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    private MemberRespDTO member(Long id, Integer status, String phone) {
        MemberRespDTO member = new MemberRespDTO();
        member.setId(id);
        member.setStatus(status);
        member.setPhone(phone);
        return member;
    }

    private OAuth2AccessTokenDO token(Long userId) {
        OAuth2AccessTokenDO token = new OAuth2AccessTokenDO();
        token.setUserId(userId);
        token.setAccessToken("access");
        token.setRefreshToken("refresh");
        token.setExpiresTime(LocalDateTime.now().plusHours(1));
        return token;
    }

    private MiniappAuthSmsCodeReqVO smsCodeReq(String mobile, String code) {
        MiniappAuthSmsCodeReqVO req = new MiniappAuthSmsCodeReqVO();
        req.setMobile(mobile);
        req.setCode(code);
        return req;
    }

    private LoginLogCreateReqDTO captureLoginLog() {
        ArgumentCaptor<LoginLogCreateReqDTO> captor = ArgumentCaptor.forClass(LoginLogCreateReqDTO.class);
        verify(loginLogService).createLoginLog(captor.capture());
        return captor.getValue();
    }

    // ========== 发送验证码 ==========

    @Nested
    @DisplayName("sendSmsCode")
    class SendSmsCode {

        @Test
        @DisplayName("非小程序场景 → AUTH_SMS_SCENE_INVALID")
        void sceneInvalid() {
            MiniappAuthSmsSendReqVO req = new MiniappAuthSmsSendReqVO();
            req.setMobile("13800000000");
            req.setScene(SmsSceneEnum.ADMIN_MEMBER_LOGIN.getCode());

            assertThatThrownBy(() -> service.sendSmsCode(req))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getCode())
                    .isEqualTo(1_001_100_011);
            verify(smsCodeApi, never()).sendSmsCode(any());
        }

        @Test
        @DisplayName("找回密码且手机号未注册 → AUTH_MOBILE_NOT_EXISTS")
        void resetPasswordMobileMissing() {
            when(memberAuthApi.getByMobile("13800000000")).thenReturn(null);
            MiniappAuthSmsSendReqVO req = new MiniappAuthSmsSendReqVO();
            req.setMobile("13800000000");
            req.setScene(SmsSceneEnum.MINIAPP_RESET_PASSWORD.getCode());

            assertThatThrownBy(() -> service.sendSmsCode(req))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getCode())
                    .isEqualTo(1_001_100_007);
        }

        @Test
        @DisplayName("登录场景 → 直接发码，透传手机号与场景")
        void loginScene() {
            MiniappAuthSmsSendReqVO req = new MiniappAuthSmsSendReqVO();
            req.setMobile("13800000000");
            req.setScene(SmsSceneEnum.MINIAPP_LOGIN.getCode());

            service.sendSmsCode(req);

            ArgumentCaptor<SmsCodeSendReqDTO> captor = ArgumentCaptor.forClass(SmsCodeSendReqDTO.class);
            verify(smsCodeApi).sendSmsCode(captor.capture());
            assertThat(captor.getValue().getMobile()).isEqualTo("13800000000");
            assertThat(captor.getValue().getScene()).isEqualTo(SmsSceneEnum.MINIAPP_LOGIN.getCode());
            verify(memberAuthApi, never()).getByMobile(any());
        }
    }

    // ========== 注册 / 短信登录 ==========

    @Nested
    @DisplayName("register / smsLogin")
    class RegisterAndSmsLogin {

        @Test
        @DisplayName("注册：会员不存在 → MEMBER_NOT_EXISTS")
        void registerMemberMissing() {
            when(memberAuthApi.createOrGetByMobile("13800000000", null)).thenReturn(9L);
            when(memberAuthApi.getMember(9L)).thenReturn(null);

            assertThatThrownBy(() -> service.register(smsCodeReq("13800000000", "1234")))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getCode())
                    .isEqualTo(1_001_002_001);
            verify(oauth2TokenService, never()).createAccessToken(anyLong(), any(), any(), any());
        }

        @Test
        @DisplayName("注册：会员被禁用 → MEMBER_DISABLED")
        void registerMemberDisabled() {
            when(memberAuthApi.createOrGetByMobile("13800000000", null)).thenReturn(9L);
            when(memberAuthApi.getMember(9L))
                    .thenReturn(member(9L, CommonStatusEnum.DISABLE.getCode(), "13800000000"));

            assertThatThrownBy(() -> service.register(smsCodeReq("13800000000", "1234")))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getCode())
                    .isEqualTo(1_001_002_003);
        }

        @Test
        @DisplayName("注册成功 → 消费注册验证码并签发令牌")
        void registerSuccess() {
            when(memberAuthApi.createOrGetByMobile("13800000000", null)).thenReturn(9L);
            when(memberAuthApi.getMember(9L))
                    .thenReturn(member(9L, CommonStatusEnum.ENABLE.getCode(), "13800000000"));
            when(oauth2TokenService.createAccessToken(9L, UserTypeEnum.MINI_APP.getCode(), "default", null))
                    .thenReturn(token(9L));

            MiniappAuthLoginRespVO resp = service.register(smsCodeReq("13800000000", "1234"));

            assertThat(resp.getUserId()).isEqualTo(9L);
            assertThat(resp.getAccessToken()).isEqualTo("access");
            assertThat(resp.getNeedBindPhone()).isFalse();
            ArgumentCaptor<SmsCodeUseReqDTO> captor = ArgumentCaptor.forClass(SmsCodeUseReqDTO.class);
            verify(smsCodeApi).useSmsCode(captor.capture());
            assertThat(captor.getValue().getScene()).isEqualTo(SmsSceneEnum.MINIAPP_REGISTER.getCode());
            verify(memberAuthApi).updateLogin(eq(9L), any());
            assertThat(captureLoginLog().getUsername()).isEqualTo("13800000000");
        }

        @Test
        @DisplayName("短信登录成功 → 消费登录验证码并签发令牌")
        void smsLoginSuccess() {
            when(memberAuthApi.createOrGetByMobile("13800000000", null)).thenReturn(9L);
            when(memberAuthApi.getMember(9L))
                    .thenReturn(member(9L, CommonStatusEnum.ENABLE.getCode(), "13800000000"));
            when(oauth2TokenService.createAccessToken(9L, UserTypeEnum.MINI_APP.getCode(), "default", null))
                    .thenReturn(token(9L));

            service.smsLogin(smsCodeReq("13800000000", "1234"));

            ArgumentCaptor<SmsCodeUseReqDTO> captor = ArgumentCaptor.forClass(SmsCodeUseReqDTO.class);
            verify(smsCodeApi).useSmsCode(captor.capture());
            assertThat(captor.getValue().getScene()).isEqualTo(SmsSceneEnum.MINIAPP_LOGIN.getCode());
        }
    }

    // ========== 微信登录 ==========

    @Nested
    @DisplayName("wechatLogin")
    class WechatLogin {

        private AuthUser authUser() {
            return AuthUser.builder()
                    .uuid("openid-1")
                    .nickname("微信用户")
                    .avatar("avatar")
                    .token(AuthToken.builder().unionId("union-1").build())
                    .build();
        }

        private MiniappAuthWechatLoginReqVO req() {
            MiniappAuthWechatLoginReqVO req = new MiniappAuthWechatLoginReqVO();
            req.setCode("wx-code");
            return req;
        }

        private void mockAuthUser() {
            when(socialClientService.getAuthUser(SocialTypeEnum.WECHAT_MINI_APP.getType(),
                    UserTypeEnum.MINI_APP.getCode(), "wx-code", "")).thenReturn(authUser());
        }

        @Test
        @DisplayName("未提交手机号 → 按 openid 建号并绑定微信，提示需绑手机")
        void withoutMobile_bindWx() {
            mockAuthUser();
            when(memberAuthApi.createOrGetByWx("openid-1", "union-1", "微信用户", "avatar")).thenReturn(9L);
            when(memberAuthApi.getMember(9L)).thenReturn(member(9L, CommonStatusEnum.ENABLE.getCode(), null));
            when(oauth2TokenService.createAccessToken(9L, UserTypeEnum.MINI_APP.getCode(), "default", null))
                    .thenReturn(token(9L));

            MiniappAuthLoginRespVO resp = service.wechatLogin(req());

            assertThat(resp.getNeedBindPhone()).isTrue();
            verify(memberAuthApi).bindWx(9L, "openid-1", "union-1");
            assertThat(captureLoginLog().getUsername()).isEqualTo("openid-1");
        }

        @Test
        @DisplayName("提交 phoneCode → 以手机号建号，昵称登录名用手机号")
        void withPhoneCode() {
            mockAuthUser();
            WxMaPhoneNumberInfo phoneInfo = new WxMaPhoneNumberInfo();
            phoneInfo.setPurePhoneNumber("13800000000");
            when(socialClientService.getWxMaPhoneNumberInfo(UserTypeEnum.MINI_APP.getCode(), "phone-code"))
                    .thenReturn(phoneInfo);
            when(memberAuthApi.createOrUpdateByMobile("13800000000", "openid-1", "union-1", "微信用户", "avatar"))
                    .thenReturn(9L);
            when(memberAuthApi.getMember(9L))
                    .thenReturn(member(9L, CommonStatusEnum.ENABLE.getCode(), "13800000000"));
            when(oauth2TokenService.createAccessToken(9L, UserTypeEnum.MINI_APP.getCode(), "default", null))
                    .thenReturn(token(9L));
            MiniappAuthWechatLoginReqVO req = req();
            req.setPhoneCode("phone-code");

            MiniappAuthLoginRespVO resp = service.wechatLogin(req);

            assertThat(resp.getNeedBindPhone()).isFalse();
            verify(memberAuthApi, never()).createOrGetByWx(any(), any(), any(), any());
            assertThat(captureLoginLog().getUsername()).isEqualTo("13800000000");
        }

        @Test
        @DisplayName("提交 mobile + smsCode → 先消费绑定场景验证码")
        void withMobileAndSmsCode() {
            mockAuthUser();
            when(memberAuthApi.createOrUpdateByMobile("13800000000", "openid-1", "union-1", "微信用户", "avatar"))
                    .thenReturn(9L);
            when(memberAuthApi.getMember(9L))
                    .thenReturn(member(9L, CommonStatusEnum.ENABLE.getCode(), "13800000000"));
            when(oauth2TokenService.createAccessToken(9L, UserTypeEnum.MINI_APP.getCode(), "default", null))
                    .thenReturn(token(9L));
            MiniappAuthWechatLoginReqVO req = req();
            req.setMobile("13800000000");
            req.setSmsCode("1234");

            service.wechatLogin(req);

            ArgumentCaptor<SmsCodeUseReqDTO> captor = ArgumentCaptor.forClass(SmsCodeUseReqDTO.class);
            verify(smsCodeApi).useSmsCode(captor.capture());
            assertThat(captor.getValue().getScene()).isEqualTo(SmsSceneEnum.MINIAPP_BIND.getCode());
        }

        @Test
        @DisplayName("会员不存在 → MEMBER_NOT_EXISTS")
        void memberMissing() {
            mockAuthUser();
            when(memberAuthApi.createOrGetByWx("openid-1", "union-1", "微信用户", "avatar")).thenReturn(9L);
            when(memberAuthApi.getMember(9L)).thenReturn(null);

            assertThatThrownBy(() -> service.wechatLogin(req()))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getCode())
                    .isEqualTo(1_001_002_001);
        }
    }

    // ========== 绑定手机号 ==========

    @Nested
    @DisplayName("bindPhone")
    class BindPhone {

        @Test
        @DisplayName("未提供任何凭证 → AUTH_MINIAPP_NEED_BIND_PHONE")
        void noCredential() {
            assertThatThrownBy(() -> service.bindPhone(9L, new MiniappAuthBindPhoneReqVO()))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getCode())
                    .isEqualTo(1_001_100_010);
        }

        @Test
        @DisplayName("绑定到自身 → 沿用当前会话，只返回 userId")
        void bindSameAccount() {
            WxMaPhoneNumberInfo phoneInfo = new WxMaPhoneNumberInfo();
            phoneInfo.setPurePhoneNumber("13800000000");
            when(socialClientService.getWxMaPhoneNumberInfo(UserTypeEnum.MINI_APP.getCode(), "phone-code"))
                    .thenReturn(phoneInfo);
            when(memberAuthApi.bindMobile(9L, "13800000000")).thenReturn(9L);
            when(memberAuthApi.getMember(9L))
                    .thenReturn(member(9L, CommonStatusEnum.ENABLE.getCode(), "13800000000"));
            MiniappAuthBindPhoneReqVO req = new MiniappAuthBindPhoneReqVO();
            req.setPhoneCode("phone-code");

            MiniappAuthLoginRespVO resp = service.bindPhone(9L, req);

            assertThat(resp.getUserId()).isEqualTo(9L);
            assertThat(resp.getNeedBindPhone()).isFalse();
            assertThat(resp.getAccessToken()).isNull();
            verify(oauth2TokenService, never()).createAccessToken(anyLong(), any(), any(), any());
        }

        @Test
        @DisplayName("归并到已有手机号账号 → 签发新令牌")
        void mergeToExistingAccount() {
            when(memberAuthApi.bindMobile(9L, "13800000000")).thenReturn(10L);
            when(memberAuthApi.getMember(10L))
                    .thenReturn(member(10L, CommonStatusEnum.ENABLE.getCode(), "13800000000"));
            when(oauth2TokenService.createAccessToken(10L, UserTypeEnum.MINI_APP.getCode(), "default", null))
                    .thenReturn(token(10L));
            MiniappAuthBindPhoneReqVO req = new MiniappAuthBindPhoneReqVO();
            req.setMobile("13800000000");
            req.setCode("1234");

            MiniappAuthLoginRespVO resp = service.bindPhone(9L, req);

            assertThat(resp.getUserId()).isEqualTo(10L);
            assertThat(resp.getAccessToken()).isEqualTo("access");
            ArgumentCaptor<SmsCodeUseReqDTO> captor = ArgumentCaptor.forClass(SmsCodeUseReqDTO.class);
            verify(smsCodeApi).useSmsCode(captor.capture());
            assertThat(captor.getValue().getScene()).isEqualTo(SmsSceneEnum.MINIAPP_BIND.getCode());
        }
    }

    // ========== 改密 / 登出 / 刷新 ==========

    @Nested
    @DisplayName("resetPassword / logout / refreshToken")
    class Others {

        @Test
        @DisplayName("改密：手机号未注册 → AUTH_MOBILE_NOT_EXISTS")
        void resetPasswordMobileMissing() {
            when(memberAuthApi.getByMobile("13800000000")).thenReturn(null);
            MiniappAuthResetPasswordReqVO req = new MiniappAuthResetPasswordReqVO();
            req.setMobile("13800000000");
            req.setCode("1234");
            req.setPassword("newpass");

            assertThatThrownBy(() -> service.resetPassword(req))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getCode())
                    .isEqualTo(1_001_100_007);
        }

        @Test
        @DisplayName("改密成功 → 消费找回密码验证码并更新密码")
        void resetPasswordSuccess() {
            when(memberAuthApi.getByMobile("13800000000"))
                    .thenReturn(member(9L, CommonStatusEnum.ENABLE.getCode(), "13800000000"));
            MiniappAuthResetPasswordReqVO req = new MiniappAuthResetPasswordReqVO();
            req.setMobile("13800000000");
            req.setCode("1234");
            req.setPassword("newpass");

            service.resetPassword(req);

            ArgumentCaptor<SmsCodeUseReqDTO> captor = ArgumentCaptor.forClass(SmsCodeUseReqDTO.class);
            verify(smsCodeApi).useSmsCode(captor.capture());
            assertThat(captor.getValue().getScene()).isEqualTo(SmsSceneEnum.MINIAPP_RESET_PASSWORD.getCode());
            verify(memberAuthApi).updatePassword(9L, "newpass");
        }

        @Test
        @DisplayName("登出：令牌不存在 → 不记日志")
        void logoutMissing() {
            when(oauth2TokenService.removeAccessToken("access")).thenReturn(null);

            service.logout("access");

            verify(loginLogService, never()).createLoginLog(any());
        }

        @Test
        @DisplayName("登出：令牌存在 → 记录登出日志")
        void logoutSuccess() {
            OAuth2AccessTokenDO token = token(9L);
            token.setUserType(UserTypeEnum.MINI_APP.getCode());
            when(oauth2TokenService.removeAccessToken("access")).thenReturn(token);

            service.logout("access");

            assertThat(captureLoginLog().getUserId()).isEqualTo(9L);
        }

        @Test
        @DisplayName("刷新令牌 → 透传 token service")
        void refresh() {
            when(oauth2TokenService.refreshAccessToken("refresh", "default")).thenReturn(token(9L));

            MiniappAuthLoginRespVO resp = service.refreshToken("refresh");

            assertThat(resp.getUserId()).isEqualTo(9L);
            assertThat(resp.getAccessToken()).isEqualTo("access");
            assertThat(resp.getNeedBindPhone()).isNull();
        }
    }
}
