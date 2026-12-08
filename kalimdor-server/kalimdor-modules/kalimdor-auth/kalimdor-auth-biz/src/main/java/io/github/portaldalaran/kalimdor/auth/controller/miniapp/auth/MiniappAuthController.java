package io.github.portaldalaran.kalimdor.auth.controller.miniapp.auth;

import io.github.portaldalaran.kalimdor.auth.controller.miniapp.auth.vo.*;
import io.github.portaldalaran.kalimdor.auth.service.auth.MiniappAuthService;
import io.github.portaldalaran.kalimdor.framework.core.helper.AuthenticationHolder;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.security.config.SecurityProperties;
import io.github.portaldalaran.kalimdor.framework.security.core.util.SecurityFrameworkUtils;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;

/**
 * 小程序 - 会员注册登录认证
 * <p>
 * 路由前缀由框架映射为 {@code /miniapp-api/member/auth/**}，对应实体 member_info。
 * 令牌用户类型为 {@link io.github.portaldalaran.kalimdor.framework.core.enums.UserTypeEnum#MINI_APP}。
 *
 * @author aohee@163.com
 */
@RestController
@RequestMapping("/member/auth")
@Validated
public class MiniappAuthController {

    @Resource
    private MiniappAuthService miniappAuthService;
    @Resource
    private SecurityProperties securityProperties;

    /**
     * 发送短信验证码
     *
     * @param reqVO 手机号与场景（11 登录 / 12 注册 / 13 绑手机 / 14 找回密码）
     * @return 是否发送成功
     */
    @PostMapping("/send-sms-code")
    @PermitAll
    public CommonResult<Boolean> sendSmsCode(@RequestBody @Valid MiniappAuthSmsSendReqVO reqVO) {
        miniappAuthService.sendSmsCode(reqVO);
        return success(true);
    }

    /**
     * 手机号注册（验证码校验通过后按手机号创建或更新会员并签发令牌）
     *
     * @param reqVO 手机号、短信验证码
     * @return 登录令牌
     */
    @PostMapping("/register")
    @PermitAll
    public CommonResult<MiniappAuthLoginRespVO> register(@RequestBody @Valid MiniappAuthSmsCodeReqVO reqVO) {
        return success(miniappAuthService.register(reqVO));
    }

    /**
     * 手机号 + 验证码登录（未注册则自动注册）
     *
     * @param reqVO 手机号、短信验证码
     * @return 登录令牌
     */
    @PostMapping("/login-sms")
    @PermitAll
    public CommonResult<MiniappAuthLoginRespVO> loginSms(@RequestBody @Valid MiniappAuthSmsCodeReqVO reqVO) {
        return success(miniappAuthService.smsLogin(reqVO));
    }

    /**
     * 微信小程序登录；可同时传 phoneCode 或 手机号+验证码，以手机号为账号主键创建或更新
     *
     * @param reqVO 微信 {@code wx.login} code，可选 phoneCode / mobile + smsCode
     * @return 登录令牌；若未绑定手机 {@code needBindPhone=true}
     */
    @PostMapping("/login-wechat")
    @PermitAll
    public CommonResult<MiniappAuthLoginRespVO> loginWechat(@RequestBody @Valid MiniappAuthWechatLoginReqVO reqVO) {
        return success(miniappAuthService.wechatLogin(reqVO));
    }

    /**
     * 为当前登录会员绑定手机号（需 Bearer 令牌）。
     * 若该手机号已有账号，则归并到该账号并返回新令牌。
     *
     * @param reqVO 微信 phoneCode 或 手机号 + 短信验证码
     * @return 登录令牌；未发生账号归并时无 accessToken
     */
    @PostMapping("/bind-phone")
    public CommonResult<MiniappAuthLoginRespVO> bindPhone(@RequestBody @Valid MiniappAuthBindPhoneReqVO reqVO) {
        return success(miniappAuthService.bindPhone(AuthenticationHolder.getLoginUserId(), reqVO));
    }

    /**
     * 忘记密码 / 重置登录密码（手机号 + 验证码）
     *
     * @param reqVO 手机号、验证码、新密码
     * @return 是否重置成功
     */
    @PostMapping("/reset-password")
    @PermitAll
    public CommonResult<Boolean> resetPassword(@RequestBody @Valid MiniappAuthResetPasswordReqVO reqVO) {
        miniappAuthService.resetPassword(reqVO);
        return success(true);
    }

    /**
     * 使用刷新令牌换取新的访问令牌
     *
     * @param reqVO refreshToken
     * @return 新的登录令牌
     */
    @PostMapping("/refresh-token")
    @PermitAll
    public CommonResult<MiniappAuthLoginRespVO> refreshToken(@RequestBody @Valid MiniappAuthRefreshTokenReqVO reqVO) {
        return success(miniappAuthService.refreshToken(reqVO.getRefreshToken()));
    }

    /**
     * 退出登录，作废当前访问令牌
     *
     * @param request 从 Header 读取 Bearer Token
     * @return 是否成功
     */
    @PostMapping("/logout")
    @PermitAll
    public CommonResult<Boolean> logout(HttpServletRequest request) {
        String token = SecurityFrameworkUtils.obtainAuthorization(request,
                securityProperties.getTokenHeader(), securityProperties.getTokenParameter());
        if (StringUtils.isNotBlank(token)) {
            miniappAuthService.logout(token);
        }
        return success(true);
    }
}
