package io.github.portaldalaran.kalimdor.auth.controller.admin.auth;

import io.github.portaldalaran.kalimdor.auth.controller.admin.auth.vo.*;
import io.github.portaldalaran.kalimdor.auth.enums.logger.LoginLogTypeEnum;
import io.github.portaldalaran.kalimdor.auth.service.auth.AdminAuthService;
import io.github.portaldalaran.kalimdor.auth.service.social.SocialClientService;
import io.github.portaldalaran.kalimdor.framework.core.enums.UserTypeEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.security.config.SecurityProperties;
import io.github.portaldalaran.kalimdor.framework.security.core.util.SecurityFrameworkUtils;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;

/**
 * 管理后台 - 认证控制器
 *
 * @author aohee@163.com
 */
@RestController
@RequestMapping("/auth")
@Validated
@Slf4j
public class AuthController {

    @Resource
    private AdminAuthService authService;
    @Resource
    private SocialClientService socialClientService;

    @Resource
    private SecurityProperties securityProperties;

    /**
     * 使用账号密码登录
     *
     * @param reqVO 登录请求
     * @return 登录结果
     */
    @PostMapping("/login")
    @PermitAll
    public CommonResult<AuthLoginRespVO> login(@RequestBody @Valid AuthLoginReqVO reqVO) {
        return success(authService.login(reqVO));
    }

    /**
     * 登出系统
     *
     * @param request HTTP请求
     * @return 登出结果
     */
    @PostMapping("/logout")
    @PermitAll
    public CommonResult<Boolean> logout(HttpServletRequest request) {
        String token = SecurityFrameworkUtils.obtainAuthorization(request,
                securityProperties.getTokenHeader(), securityProperties.getTokenParameter());
        if (StringUtils.isNotBlank(token)) {
            authService.logout(token, LoginLogTypeEnum.LOGOUT_SELF.getType());
        }
        return success(true);
    }

    /**
     * 刷新令牌
     *
     * @param refreshToken 刷新令牌
     * @return 新的访问令牌
     */
    @PostMapping("/refresh-token")
    @PermitAll
    public CommonResult<AuthLoginRespVO> refreshToken(@RequestParam("refreshToken") String refreshToken) {
        return success(authService.refreshToken(refreshToken));
    }

    /**
     * 获取登录用户的权限信息
     *
     * @return 登录用户的权限信息
     */
    @GetMapping("/get-permission-info")
    public CommonResult<AuthPermissionInfoRespVO> getPermissionInfo() {
        return success(authService.getPermissionInfo());
    }

    /**
     * 注册用户
     *
     * @param registerReqVO 注册请求
     * @return 注册结果
     */
    @PostMapping("/register")
    @PermitAll
    public CommonResult<AuthLoginRespVO> register(@RequestBody @Valid AuthRegisterReqVO registerReqVO) {
        return success(authService.register(registerReqVO));
    }

    // ========== 短信登录相关 ==========

    /**
     * 使用短信验证码登录
     *
     * @param reqVO 登录请求
     * @return 登录结果
     */
    @PostMapping("/sms-login")
    @PermitAll
    public CommonResult<AuthLoginRespVO> smsLogin(@RequestBody @Valid AuthSmsLoginReqVO reqVO) {
        return success(authService.smsLogin(reqVO));
    }

    /**
     * 发送手机验证码
     *
     * @param reqVO 发送验证码请求
     * @return 发送结果
     */
    @PostMapping("/send-sms-code")
    @PermitAll
    public CommonResult<Boolean> sendLoginSmsCode(@RequestBody @Valid AuthSmsSendReqVO reqVO) {
        authService.sendSmsCode(reqVO);
        return success(true);
    }

    /**
     * 重置密码
     *
     * @param reqVO 重置密码请求
     * @return 重置结果
     */
    @PostMapping("/reset-password")
    @PermitAll
    public CommonResult<Boolean> resetPassword(@RequestBody @Valid AuthResetPasswordReqVO reqVO) {
        authService.resetPassword(reqVO);
        return success(true);
    }
    // ========== 社交登录相关 ==========

    /**
     * 社交授权的跳转
     *
     * @param type        社交类型
     * @param redirectUri 回调路径
     * @return
     */
    @GetMapping("/social-auth-redirect")
    @PermitAll
    public CommonResult<String> socialLogin(@RequestParam("type") Integer type,
                                            @RequestParam("redirectUri") String redirectUri) {
        return success(socialClientService.getAuthorizeUrl(
                type, UserTypeEnum.ADMIN.getCode(), redirectUri));
    }

    /**
     * 社交快捷登录，使用 code 授权码
     *
     * @param reqVO 社交快捷登录请求
     * @return 登录结果
     * @apiNote 适合未登录的用户，但是社交账号已绑定用户
     */
    @PostMapping("/social-login")
    @PermitAll
    public CommonResult<AuthLoginRespVO> socialQuickLogin(@RequestBody @Valid AuthSocialLoginReqVO reqVO) {
        return success(authService.socialLogin(reqVO));
    }
}
