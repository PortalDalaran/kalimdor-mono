package io.github.portaldalaran.kalimdor.auth.service.auth;

import io.github.portaldalaran.kalimdor.auth.controller.miniapp.auth.vo.*;

/**
 * 小程序会员认证 Service
 * <p>
 * 负责短信/微信登录、注册、绑手机、找回密码及 OAuth2 令牌签发，会员数据通过 {@link io.github.portaldalaran.kalimdor.sample.api.member.MemberAuthApi} 读写。
 *
 * @author aohee@163.com
 */
public interface MiniappAuthService {

    /**
     * 按场景发送短信验证码
     */
    void sendSmsCode(MiniappAuthSmsSendReqVO reqVO);

    /**
     * 注册：手机号已存在则登录已有账号（与短信登录同一套以手机号为准）
     */
    MiniappAuthLoginRespVO register(MiniappAuthSmsCodeReqVO reqVO);

    /**
     * 短信登录，不存在则自动注册
     */
    MiniappAuthLoginRespVO smsLogin(MiniappAuthSmsCodeReqVO reqVO);

    /**
     * 微信 code 登录。可同时传 phoneCode 或 手机号+短信，以手机号为账号主键创建或更新
     */
    MiniappAuthLoginRespVO wechatLogin(MiniappAuthWechatLoginReqVO reqVO);

    /**
     * 已登录用户绑定手机号。若归并到已有手机号账号，返回新令牌
     *
     * @param memberId 当前会员 ID
     * @return 登录令牌；未发生账号归并时 accessToken 为空，前端沿用当前令牌
     */
    MiniappAuthLoginRespVO bindPhone(Long memberId, MiniappAuthBindPhoneReqVO reqVO);

    /**
     * 短信验证通过后重置会员登录密码
     */
    void resetPassword(MiniappAuthResetPasswordReqVO reqVO);

    /**
     * 刷新访问令牌
     */
    MiniappAuthLoginRespVO refreshToken(String refreshToken);

    /**
     * 登出并删除令牌
     */
    void logout(String accessToken);
}
