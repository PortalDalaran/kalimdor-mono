package io.github.portaldalaran.kalimdor.auth.service.auth;

import com.anji.captcha.model.common.ResponseModel;
import com.anji.captcha.model.vo.CaptchaVO;
import com.anji.captcha.service.CaptchaService;
import io.github.portaldalaran.kalimdor.auth.api.logger.dto.LoginLogCreateReqDTO;
import io.github.portaldalaran.kalimdor.auth.api.social.dto.SocialUserBindReqDTO;
import io.github.portaldalaran.kalimdor.auth.api.social.dto.SocialUserRespDTO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.auth.vo.AuthLoginReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.auth.vo.AuthLoginRespVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.auth.vo.AuthPermissionInfoRespVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.auth.vo.AuthRegisterReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.auth.vo.AuthResetPasswordReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.auth.vo.AuthSmsLoginReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.auth.vo.AuthSmsSendReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.auth.vo.AuthSocialLoginReqVO;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.oauth2.OAuth2AccessTokenDO;
import io.github.portaldalaran.kalimdor.auth.enums.logger.LoginLogTypeEnum;
import io.github.portaldalaran.kalimdor.auth.enums.logger.LoginResultEnum;
import io.github.portaldalaran.kalimdor.auth.service.logger.LoginLogService;
import io.github.portaldalaran.kalimdor.auth.service.oauth2.OAuth2TokenService;
import io.github.portaldalaran.kalimdor.auth.service.social.SocialUserService;
import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.exception.ServiceException;
import io.github.portaldalaran.kalimdor.framework.core.helper.AuthenticationHolder;
import io.github.portaldalaran.kalimdor.infra.api.sms.SmsCodeApi;
import io.github.portaldalaran.kalimdor.infra.api.sms.dto.code.SmsCodeSendReqDTO;
import io.github.portaldalaran.kalimdor.infra.api.sms.dto.code.SmsCodeUseReqDTO;
import io.github.portaldalaran.kalimdor.infra.enums.sms.SmsSceneEnum;
import io.github.portaldalaran.kalimdor.system.api.permission.MenuApi;
import io.github.portaldalaran.kalimdor.system.api.permission.PermissionApi;
import io.github.portaldalaran.kalimdor.system.api.permission.RoleApi;
import io.github.portaldalaran.kalimdor.system.api.permission.dto.RoleRespDTO;
import io.github.portaldalaran.kalimdor.system.api.user.AdminUserApi;
import io.github.portaldalaran.kalimdor.system.api.user.dto.AdminUserDTO;
import io.github.portaldalaran.kalimdor.system.api.user.dto.AdminUserRespDTO;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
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
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link AdminAuthServiceImpl} 窄测——Mockito 隔离所有外部 API，无 Spring 上下文。
 */
@ExtendWith(MockitoExtension.class)
class AdminAuthServiceImplTest {

    @InjectMocks
    private AdminAuthServiceImpl service;

    @Mock
    private AdminUserApi adminUserApi;
    @Mock
    private PermissionApi permissionApi;
    @Mock
    private RoleApi roleApi;
    @Mock
    private MenuApi menuApi;
    @Mock
    private LoginLogService loginLogService;
    @Mock
    private OAuth2TokenService oauth2TokenService;
    @Mock
    private SocialUserService socialUserService;
    @Mock
    private CaptchaService captchaService;
    @Mock
    private SmsCodeApi smsCodeApi;

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    private MockHttpServletRequest request;

    @BeforeEach
    void setUp() {
        request = new MockHttpServletRequest();
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        ReflectionTestUtils.setField(service, "validator", validator);
        // 默认关闭验证码，需要验证码的用例单独打开
        ReflectionTestUtils.setField(service, "captchaEnable", false);
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    private AdminUserDTO user(Long id, String username, Integer status) {
        AdminUserDTO user = new AdminUserDTO();
        user.setId(id);
        user.setUsername(username);
        user.setPassword("encoded");
        user.setStatus(status);
        return user;
    }

    private AuthLoginReqVO loginReq() {
        AuthLoginReqVO req = new AuthLoginReqVO();
        req.setUsername("admin");
        req.setPassword("123456");
        req.setCaptchaVerification("captcha-ok");
        return req;
    }

    private void mockLoginUser(AdminUserDTO user) {
        when(adminUserApi.getUserByUsername(user.getUsername())).thenReturn(user);
        when(adminUserApi.isPasswordMatch("123456", user.getPassword())).thenReturn(true);
    }

    private OAuth2AccessTokenDO token(Long userId) {
        OAuth2AccessTokenDO accessToken = new OAuth2AccessTokenDO();
        accessToken.setUserId(userId);
        accessToken.setAccessToken("access");
        accessToken.setRefreshToken("refresh");
        accessToken.setExpiresTime(LocalDateTime.now().plusHours(1));
        return accessToken;
    }

    private LoginLogCreateReqDTO captureLoginLog() {
        ArgumentCaptor<LoginLogCreateReqDTO> captor = ArgumentCaptor.forClass(LoginLogCreateReqDTO.class);
        verify(loginLogService).createLoginLog(captor.capture());
        return captor.getValue();
    }

    // ========== authenticate ==========

    @Nested
    @DisplayName("authenticate")
    class Authenticate {

        @Test
        @DisplayName("账号不存在 → BAD_CREDENTIALS，并记录失败日志")
        void userNotFound() {
            when(adminUserApi.getUserByUsername("admin")).thenReturn(null);

            assertThatThrownBy(() -> service.authenticate("admin", "123456"))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getCode())
                    .isEqualTo(1_001_100_000);

            LoginLogCreateReqDTO log = captureLoginLog();
            assertThat(log.getUsername()).isEqualTo("admin");
            assertThat(log.getResult()).isEqualTo(LoginResultEnum.BAD_CREDENTIALS.getCode());
            assertThat(log.getUserId()).isNull();
        }

        @Test
        @DisplayName("密码不匹配 → BAD_CREDENTIALS，日志带 userId")
        void passwordMismatch() {
            AdminUserDTO user = user(1L, "admin", CommonStatusEnum.ENABLE.getCode());
            when(adminUserApi.getUserByUsername("admin")).thenReturn(user);
            when(adminUserApi.isPasswordMatch("123456", "encoded")).thenReturn(false);

            assertThatThrownBy(() -> service.authenticate("admin", "123456"))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getCode())
                    .isEqualTo(1_001_100_000);

            assertThat(captureLoginLog().getUserId()).isEqualTo(1L);
        }

        @Test
        @DisplayName("账号被禁用 → USER_DISABLED")
        void disabled() {
            AdminUserDTO user = user(1L, "admin", CommonStatusEnum.DISABLE.getCode());
            mockLoginUser(user);

            assertThatThrownBy(() -> service.authenticate("admin", "123456"))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getCode())
                    .isEqualTo(1_001_100_001);

            assertThat(captureLoginLog().getResult()).isEqualTo(LoginResultEnum.USER_DISABLED.getCode());
        }

        @Test
        @DisplayName("账号密码正确 → 返回用户")
        void success() {
            AdminUserDTO user = user(1L, "admin", CommonStatusEnum.ENABLE.getCode());
            mockLoginUser(user);

            assertThat(service.authenticate("admin", "123456")).isSameAs(user);
        }
    }

    // ========== login ==========

    @Nested
    @DisplayName("login")
    class Login {

        @Test
        @DisplayName("验证码关闭 → 直接校验账号密码并签发令牌")
        void captchaDisabled_success() {
            AdminUserDTO user = user(1L, "admin", CommonStatusEnum.ENABLE.getCode());
            mockLoginUser(user);
            when(oauth2TokenService.createAccessToken(1L, 2, "default", null)).thenReturn(token(1L));

            AuthLoginRespVO resp = service.login(loginReq());

            assertThat(resp.getUserId()).isEqualTo(1L);
            assertThat(resp.getAccessToken()).isEqualTo("access");
            verify(adminUserApi).updateUserLogin(eq(1L), any());
            assertThat(captureLoginLog().getResult()).isEqualTo(LoginResultEnum.SUCCESS.getCode());
            verify(captchaService, never()).verification(any());
        }

        @Test
        @DisplayName("验证码校验失败 → AUTH_LOGIN_CAPTCHA_CODE_ERROR，并记录验证码错误日志")
        void captchaFail() {
            ReflectionTestUtils.setField(service, "captchaEnable", true);
            when(captchaService.verification(any(CaptchaVO.class))).thenReturn(ResponseModel.errorMsg("bad"));

            assertThatThrownBy(() -> service.login(loginReq()))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getCode())
                    .isEqualTo(1_001_100_004);

            assertThat(captureLoginLog().getResult()).isEqualTo(LoginResultEnum.CAPTCHA_CODE_ERROR.getCode());
            verify(oauth2TokenService, never()).createAccessToken(anyLong(), any(), any(), any());
        }

        @Test
        @DisplayName("验证码开启但为空 → 参数校验异常，不调用验证码服务")
        void captchaBlank_validationFails() {
            ReflectionTestUtils.setField(service, "captchaEnable", true);
            AuthLoginReqVO req = loginReq();
            req.setCaptchaVerification(null);

            assertThatThrownBy(() -> service.login(req)).isInstanceOf(ConstraintViolationException.class);
            verify(captchaService, never()).verification(any());
        }

        @Test
        @DisplayName("socialType 非空 → 登录后绑定社交用户")
        void withSocialType_binds() {
            AdminUserDTO user = user(1L, "admin", CommonStatusEnum.ENABLE.getCode());
            mockLoginUser(user);
            when(oauth2TokenService.createAccessToken(1L, 2, "default", null)).thenReturn(token(1L));
            AuthLoginReqVO req = loginReq();
            req.setSocialType(34);
            req.setSocialCode("code");
            req.setSocialState("state");

            service.login(req);

            ArgumentCaptor<SocialUserBindReqDTO> captor = ArgumentCaptor.forClass(SocialUserBindReqDTO.class);
            verify(socialUserService).bindSocialUser(captor.capture());
            assertThat(captor.getValue().getUserId()).isEqualTo(1L);
            assertThat(captor.getValue().getSocialType()).isEqualTo(34);
        }
    }

    // ========== 短信 ==========

    @Nested
    @DisplayName("sendSmsCode / smsLogin")
    class Sms {

        @Test
        @DisplayName("重置密码场景验证码失败 → AUTH_REGISTER_CAPTCHA_CODE_ERROR")
        void resetPasswordCaptchaFail() {
            ReflectionTestUtils.setField(service, "captchaEnable", true);
            when(captchaService.verification(any(CaptchaVO.class))).thenReturn(ResponseModel.errorMsg("bad"));
            AuthSmsSendReqVO req = AuthSmsSendReqVO.builder()
                    .mobile("13800000000").scene(SmsSceneEnum.ADMIN_MEMBER_RESET_PASSWORD.getCode())
                    .build();
            req.setCaptchaVerification("captcha-ok");

            assertThatThrownBy(() -> service.sendSmsCode(req))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getCode())
                    .isEqualTo(1_001_100_008);
            verify(smsCodeApi, never()).sendSmsCode(any());
        }

        @Test
        @DisplayName("手机号未注册 → AUTH_MOBILE_NOT_EXISTS")
        void mobileNotExists() {
            when(adminUserApi.getUserByMobile("13800000000")).thenReturn(null);
            AuthSmsSendReqVO req = AuthSmsSendReqVO.builder()
                    .mobile("13800000000").scene(SmsSceneEnum.ADMIN_MEMBER_LOGIN.getCode())
                    .build();

            assertThatThrownBy(() -> service.sendSmsCode(req))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getCode())
                    .isEqualTo(1_001_100_007);
        }

        @Test
        @DisplayName("手机号存在 → 发送验证码，场景与 IP 透传")
        void sendSuccess() {
            when(adminUserApi.getUserByMobile("13800000000"))
                    .thenReturn(user(1L, "admin", CommonStatusEnum.ENABLE.getCode()));
            AuthSmsSendReqVO req = AuthSmsSendReqVO.builder()
                    .mobile("13800000000").scene(SmsSceneEnum.ADMIN_MEMBER_LOGIN.getCode())
                    .build();

            service.sendSmsCode(req);

            ArgumentCaptor<SmsCodeSendReqDTO> captor = ArgumentCaptor.forClass(SmsCodeSendReqDTO.class);
            verify(smsCodeApi).sendSmsCode(captor.capture());
            assertThat(captor.getValue().getMobile()).isEqualTo("13800000000");
            assertThat(captor.getValue().getScene()).isEqualTo(SmsSceneEnum.ADMIN_MEMBER_LOGIN.getCode());
        }

        @Test
        @DisplayName("短信登录：手机号未注册 → USER_NOT_EXISTS")
        void smsLoginUserNotFound() {
            when(adminUserApi.getUserByMobile("13800000000")).thenReturn(null);
            AuthSmsLoginReqVO req = AuthSmsLoginReqVO.builder().mobile("13800000000").code("1234").build();

            assertThatThrownBy(() -> service.smsLogin(req))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getCode())
                    .isEqualTo(1_002_003_003);
        }

        @Test
        @DisplayName("短信登录成功 → 消费验证码并签发令牌")
        void smsLoginSuccess() {
            when(adminUserApi.getUserByMobile("13800000000"))
                    .thenReturn(user(1L, "admin", CommonStatusEnum.ENABLE.getCode()));
            when(oauth2TokenService.createAccessToken(1L, 2, "default", null)).thenReturn(token(1L));
            AuthSmsLoginReqVO req = AuthSmsLoginReqVO.builder().mobile("13800000000").code("1234").build();

            AuthLoginRespVO resp = service.smsLogin(req);

            assertThat(resp.getUserId()).isEqualTo(1L);
            ArgumentCaptor<SmsCodeUseReqDTO> captor = ArgumentCaptor.forClass(SmsCodeUseReqDTO.class);
            verify(smsCodeApi).useSmsCode(captor.capture());
            assertThat(captor.getValue().getScene()).isEqualTo(SmsSceneEnum.ADMIN_MEMBER_LOGIN.getCode());
            verify(adminUserApi).updateUserLogin(eq(1L), any());
        }
    }

    // ========== 社交登录 / 登出 / 刷新 ==========

    @Nested
    @DisplayName("socialLogin / logout / refreshToken")
    class SocialAndLogout {

        @Test
        @DisplayName("社交用户未绑定 → AUTH_THIRD_LOGIN_NOT_BIND")
        void socialNotBound() {
            when(socialUserService.getSocialUserByCode(2, 34, "code", "state")).thenReturn(null);
            AuthSocialLoginReqVO req = AuthSocialLoginReqVO.builder()
                    .type(34).code("code").state("state").build();

            assertThatThrownBy(() -> service.socialLogin(req))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getCode())
                    .isEqualTo(1_001_100_005);
        }

        @Test
        @DisplayName("绑定的用户不存在 → USER_NOT_EXISTS")
        void socialUserMissing() {
            SocialUserRespDTO socialUser = new SocialUserRespDTO();
            socialUser.setUserId(9L);
            when(socialUserService.getSocialUserByCode(2, 34, "code", "state")).thenReturn(socialUser);
            when(adminUserApi.getUser(9L)).thenReturn(null);
            AuthSocialLoginReqVO req = AuthSocialLoginReqVO.builder()
                    .type(34).code("code").state("state").build();

            assertThatThrownBy(() -> service.socialLogin(req))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getCode())
                    .isEqualTo(1_002_003_003);
        }

        @Test
        @DisplayName("社交登录成功")
        void socialSuccess() {
            SocialUserRespDTO socialUser = new SocialUserRespDTO();
            socialUser.setUserId(9L);
            AdminUserRespDTO user = new AdminUserRespDTO();
            user.setId(9L);
            user.setUsername("social");
            when(socialUserService.getSocialUserByCode(2, 34, "code", "state")).thenReturn(socialUser);
            when(adminUserApi.getUser(9L)).thenReturn(user);
            when(oauth2TokenService.createAccessToken(9L, 2, "default", null)).thenReturn(token(9L));
            AuthSocialLoginReqVO req = AuthSocialLoginReqVO.builder()
                    .type(34).code("code").state("state").build();

            assertThat(service.socialLogin(req).getUserId()).isEqualTo(9L);
            assertThat(captureLoginLog().getLogType()).isEqualTo(LoginLogTypeEnum.LOGIN_SOCIAL.getType());
        }

        @Test
        @DisplayName("登出：令牌不存在 → 不记日志")
        void logoutTokenMissing() {
            when(oauth2TokenService.removeAccessToken("token")).thenReturn(null);

            service.logout("token", LoginLogTypeEnum.LOGOUT_SELF.getType());

            verify(loginLogService, never()).createLoginLog(any());
        }

        @Test
        @DisplayName("登出：令牌存在 → 记录登出日志并带用户名")
        void logoutSuccess() {
            OAuth2AccessTokenDO token = token(1L);
            token.setUserType(2);
            when(oauth2TokenService.removeAccessToken("access")).thenReturn(token);
            AdminUserRespDTO user = new AdminUserRespDTO();
            user.setId(1L);
            user.setUsername("admin");
            when(adminUserApi.getUser(1L)).thenReturn(user);

            service.logout("access", LoginLogTypeEnum.LOGOUT_SELF.getType());

            LoginLogCreateReqDTO log = captureLoginLog();
            assertThat(log.getUsername()).isEqualTo("admin");
            assertThat(log.getLogType()).isEqualTo(LoginLogTypeEnum.LOGOUT_SELF.getType());
        }

        @Test
        @DisplayName("刷新令牌 → 透传 token service")
        void refresh() {
            when(oauth2TokenService.refreshAccessToken("refresh", "default")).thenReturn(token(1L));

            assertThat(service.refreshToken("refresh").getAccessToken()).isEqualTo("access");
        }
    }

    // ========== 注册 / 重置密码 ==========

    @Nested
    @DisplayName("register / resetPassword")
    class RegisterAndReset {

        @Test
        @DisplayName("注册成功 → 注册用户并签发令牌")
        void registerSuccess() {
            when(adminUserApi.registerUser(any())).thenReturn(5L);
            when(oauth2TokenService.createAccessToken(5L, 2, "default", null)).thenReturn(token(5L));
            AuthRegisterReqVO req = new AuthRegisterReqVO();
            req.setUsername("newuser");
            req.setNickname("新用户");
            req.setPassword("123456");
            req.setCaptchaVerification("captcha-ok");

            assertThat(service.register(req).getUserId()).isEqualTo(5L);
            verify(adminUserApi).registerUser(any());
        }

        @Test
        @DisplayName("重置密码：手机号未注册 → USER_MOBILE_NOT_EXISTS")
        void resetPasswordMobileMissing() {
            when(adminUserApi.getUserByMobile("13800000000")).thenReturn(null);
            AuthResetPasswordReqVO req = AuthResetPasswordReqVO.builder()
                    .mobile("13800000000").code("1234").password("newpass").build();

            assertThatThrownBy(() -> service.resetPassword(req))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getCode())
                    .isEqualTo(1_002_003_010);
        }

        @Test
        @DisplayName("重置密码成功 → 消费验证码并改密")
        void resetPasswordSuccess() {
            when(adminUserApi.getUserByMobile("13800000000"))
                    .thenReturn(user(1L, "admin", CommonStatusEnum.ENABLE.getCode()));
            AuthResetPasswordReqVO req = AuthResetPasswordReqVO.builder()
                    .mobile("13800000000").code("1234").password("newpass").build();

            service.resetPassword(req);

            verify(smsCodeApi).useSmsCode(any(SmsCodeUseReqDTO.class));
            verify(adminUserApi).updateUserPassword(1L, "newpass");
        }
    }

    // ========== 权限信息 ==========

    @Nested
    @DisplayName("getPermissionInfo")
    class PermissionInfo {

        @Test
        @DisplayName("用户不存在 → 返回 null")
        void userMissing() {
            AuthenticationHolder.setLoginUserId(request, 1L);
            when(adminUserApi.getUser(1L)).thenReturn(null);

            assertThat(service.getPermissionInfo()).isNull();
        }

        @Test
        @DisplayName("无角色 → roles / permissions / menus 为空")
        void noRoles() {
            AuthenticationHolder.setLoginUserId(request, 1L);
            AdminUserRespDTO user = new AdminUserRespDTO();
            user.setId(1L);
            user.setNickname("管理员");
            when(adminUserApi.getUser(1L)).thenReturn(user);
            when(permissionApi.getUserRoleIdListByUserId(1L)).thenReturn(Collections.emptySet());

            AuthPermissionInfoRespVO resp = service.getPermissionInfo();

            assertThat(resp.getRoles()).isEmpty();
            assertThat(resp.getPermissions()).isEmpty();
            assertThat(resp.getMenus()).isEmpty();
            verify(roleApi, never()).getRoleList(any());
        }

        @Test
        @DisplayName("禁用角色被过滤，启用角色进入结果")
        void disabledRoleFiltered() {
            AuthenticationHolder.setLoginUserId(request, 1L);
            AdminUserRespDTO user = new AdminUserRespDTO();
            user.setId(1L);
            when(adminUserApi.getUser(1L)).thenReturn(user);
            when(permissionApi.getUserRoleIdListByUserId(1L)).thenReturn(Set.of(1L, 2L));

            RoleRespDTO enabled = new RoleRespDTO();
            enabled.setId(1L);
            enabled.setCode("admin");
            enabled.setStatus(CommonStatusEnum.ENABLE.getCode());
            RoleRespDTO disabled = new RoleRespDTO();
            disabled.setId(2L);
            disabled.setCode("guest");
            disabled.setStatus(CommonStatusEnum.DISABLE.getCode());
            when(roleApi.getRoleList(Set.of(1L, 2L))).thenReturn(new ArrayList<>(List.of(enabled, disabled)));
            when(permissionApi.getRoleMenuListByRoleId(Set.of(1L))).thenReturn(Collections.emptySet());
            when(menuApi.getMenuListWithOutDisableMenus(Collections.emptySet())).thenReturn(Collections.emptyList());

            AuthPermissionInfoRespVO resp = service.getPermissionInfo();

            assertThat(resp.getRoles()).containsExactly("admin");
            assertThat(resp.getMenus()).isEmpty();
        }
    }
}
