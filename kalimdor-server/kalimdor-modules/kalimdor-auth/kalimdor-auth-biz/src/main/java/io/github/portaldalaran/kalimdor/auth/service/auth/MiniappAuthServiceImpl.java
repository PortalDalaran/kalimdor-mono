package io.github.portaldalaran.kalimdor.auth.service.auth;

import cn.binarywang.wx.miniapp.bean.WxMaPhoneNumberInfo;
import io.github.portaldalaran.kalimdor.auth.api.logger.dto.LoginLogCreateReqDTO;
import io.github.portaldalaran.kalimdor.auth.controller.miniapp.auth.vo.*;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.oauth2.OAuth2AccessTokenDO;
import io.github.portaldalaran.kalimdor.auth.enums.logger.LoginLogTypeEnum;
import io.github.portaldalaran.kalimdor.auth.enums.logger.LoginResultEnum;
import io.github.portaldalaran.kalimdor.auth.enums.oauth2.OAuth2ClientConstants;
import io.github.portaldalaran.kalimdor.auth.enums.social.SocialTypeEnum;
import io.github.portaldalaran.kalimdor.auth.service.logger.LoginLogService;
import io.github.portaldalaran.kalimdor.auth.service.oauth2.OAuth2TokenService;
import io.github.portaldalaran.kalimdor.auth.service.social.SocialClientService;
import io.github.portaldalaran.kalimdor.framework.commons.http.RequestUtils;
import io.github.portaldalaran.kalimdor.framework.commons.http.ServletUtils;
import io.github.portaldalaran.kalimdor.framework.commons.monitor.TracerUtils;
import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.enums.UserTypeEnum;
import io.github.portaldalaran.kalimdor.sample.api.member.MemberAuthApi;
import io.github.portaldalaran.kalimdor.sample.api.member.dto.MemberRespDTO;
import io.github.portaldalaran.kalimdor.infra.api.sms.SmsCodeApi;
import io.github.portaldalaran.kalimdor.infra.api.sms.dto.code.SmsCodeSendReqDTO;
import io.github.portaldalaran.kalimdor.infra.api.sms.dto.code.SmsCodeUseReqDTO;
import io.github.portaldalaran.kalimdor.infra.enums.sms.SmsSceneEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import me.zhyd.oauth.model.AuthUser;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

import static io.github.portaldalaran.kalimdor.auth.constants.ErrorCodeConstants.*;
import static io.github.portaldalaran.kalimdor.framework.core.utils.ServiceExceptionUtils.exception;
import static io.github.portaldalaran.kalimdor.sample.constants.ErrorCodeConstants.MEMBER_DISABLED;
import static io.github.portaldalaran.kalimdor.sample.constants.ErrorCodeConstants.MEMBER_NOT_EXISTS;

/**
 * 小程序会员认证 Service 实现
 *
 * @author aohee@163.com
 */
@Service
@Slf4j
public class MiniappAuthServiceImpl implements MiniappAuthService {

    @Resource
    private MemberAuthApi memberAuthApi;
    @Resource
    private SmsCodeApi smsCodeApi;
    @Resource
    private OAuth2TokenService oauth2TokenService;
    @Resource
    private LoginLogService loginLogService;
    @Resource
    private SocialClientService socialClientService;

    @Override
    public void sendSmsCode(MiniappAuthSmsSendReqVO reqVO) {
        Integer scene = reqVO.getScene();
        if (!SmsSceneEnum.isMiniappScene(scene)) {
            throw exception(AUTH_SMS_SCENE_INVALID);
        }
        // 找回密码：仅已注册手机号可收码
        if (Objects.equals(SmsSceneEnum.MINIAPP_RESET_PASSWORD.getCode(), scene)) {
            if (memberAuthApi.getByMobile(reqVO.getMobile()) == null) {
                throw exception(AUTH_MOBILE_NOT_EXISTS);
            }
        }
        SmsCodeSendReqDTO dto = new SmsCodeSendReqDTO()
                .setMobile(reqVO.getMobile())
                .setScene(scene)
                .setCreateIp(RequestUtils.getIp());
        smsCodeApi.sendSmsCode(dto);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MiniappAuthLoginRespVO register(MiniappAuthSmsCodeReqVO reqVO) {
        useSmsCode(reqVO.getMobile(), reqVO.getCode(), SmsSceneEnum.MINIAPP_REGISTER.getCode());
        Long memberId = memberAuthApi.createOrGetByMobile(reqVO.getMobile(), null);
        validateMemberEnabled(memberId);
        return createTokenAfterLoginSuccess(memberId, reqVO.getMobile(), LoginLogTypeEnum.LOGIN_MOBILE, false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MiniappAuthLoginRespVO smsLogin(MiniappAuthSmsCodeReqVO reqVO) {
        useSmsCode(reqVO.getMobile(), reqVO.getCode(), SmsSceneEnum.MINIAPP_LOGIN.getCode());
        // 以手机号为准：已有账号则登录并更新最近登录，无则建档
        Long memberId = memberAuthApi.createOrGetByMobile(reqVO.getMobile(), null);
        validateMemberEnabled(memberId);
        return createTokenAfterLoginSuccess(memberId, reqVO.getMobile(), LoginLogTypeEnum.LOGIN_MOBILE, false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MiniappAuthLoginRespVO wechatLogin(MiniappAuthWechatLoginReqVO reqVO) {
        AuthUser authUser = socialClientService.getAuthUser(
                SocialTypeEnum.WECHAT_MINI_APP.getType(),
                UserTypeEnum.MINI_APP.getCode(),
                reqVO.getCode(),
                "");
        String openid = authUser.getUuid();
        String unionId = authUser.getToken() != null ? authUser.getToken().getUnionId() : null;
        String nickname = authUser.getNickname();
        String avatar = authUser.getAvatar();

        String mobile = resolveWechatLoginMobile(reqVO);
        Long memberId;
        if (StringUtils.isNotBlank(mobile)) {
            // 微信手机号 / 短信一并提交：以手机号为账号主键，挂上 openid
            memberId = memberAuthApi.createOrUpdateByMobile(mobile, openid, unionId, nickname, avatar);
        } else {
            memberId = memberAuthApi.createOrGetByWx(openid, unionId, nickname, avatar);
            memberAuthApi.bindWx(memberId, openid, unionId);
        }

        MemberRespDTO member = memberAuthApi.getMember(memberId);
        validateMemberEnabled(memberId);
        boolean needBindPhone = member == null || StringUtils.isBlank(member.getPhone());
        String username = member != null && StringUtils.isNotBlank(member.getPhone())
                ? member.getPhone() : openid;
        return createTokenAfterLoginSuccess(memberId, username, LoginLogTypeEnum.LOGIN_SOCIAL, needBindPhone);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MiniappAuthLoginRespVO bindPhone(Long memberId, MiniappAuthBindPhoneReqVO reqVO) {
        String mobile;
        if (StringUtils.isNotBlank(reqVO.getPhoneCode())) {
            // 微信 getPhoneNumber 组件授权
            WxMaPhoneNumberInfo phoneInfo = socialClientService.getWxMaPhoneNumberInfo(
                    UserTypeEnum.MINI_APP.getCode(), reqVO.getPhoneCode());
            mobile = phoneInfo.getPurePhoneNumber();
        } else if (StringUtils.isNotBlank(reqVO.getMobile()) && StringUtils.isNotBlank(reqVO.getCode())) {
            mobile = reqVO.getMobile();
            useSmsCode(mobile, reqVO.getCode(), SmsSceneEnum.MINIAPP_BIND.getCode());
        } else {
            throw exception(AUTH_MINIAPP_NEED_BIND_PHONE);
        }
        Long canonicalId = memberAuthApi.bindMobile(memberId, mobile);
        validateMemberEnabled(canonicalId);
        // 归并到已有手机号账号时签发新令牌，否则沿用当前会话
        if (!Objects.equals(canonicalId, memberId)) {
            return createTokenAfterLoginSuccess(canonicalId, mobile, LoginLogTypeEnum.LOGIN_SOCIAL, false);
        }
        return MiniappAuthLoginRespVO.builder()
                .userId(canonicalId)
                .needBindPhone(false)
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(MiniappAuthResetPasswordReqVO reqVO) {
        MemberRespDTO member = memberAuthApi.getByMobile(reqVO.getMobile());
        if (member == null) {
            throw exception(AUTH_MOBILE_NOT_EXISTS);
        }
        useSmsCode(reqVO.getMobile(), reqVO.getCode(), SmsSceneEnum.MINIAPP_RESET_PASSWORD.getCode());
        memberAuthApi.updatePassword(member.getId(), reqVO.getPassword());
    }

    @Override
    public MiniappAuthLoginRespVO refreshToken(String refreshToken) {
        OAuth2AccessTokenDO accessTokenDO = oauth2TokenService.refreshAccessToken(
                refreshToken, OAuth2ClientConstants.CLIENT_ID_DEFAULT);
        return toLoginResp(accessTokenDO, null);
    }

    @Override
    public void logout(String accessToken) {
        OAuth2AccessTokenDO token = oauth2TokenService.removeAccessToken(accessToken);
        if (token == null) {
            return;
        }
        LoginLogCreateReqDTO reqDTO = new LoginLogCreateReqDTO();
        reqDTO.setLogType(LoginLogTypeEnum.LOGOUT_SELF.getType());
        reqDTO.setTraceId(TracerUtils.getTraceId());
        reqDTO.setUserId(token.getUserId());
        reqDTO.setUserType(token.getUserType());
        reqDTO.setUserAgent(ServletUtils.getUserAgent());
        reqDTO.setUserIp(RequestUtils.getIp());
        reqDTO.setResult(LoginResultEnum.SUCCESS.getCode());
        loginLogService.createLoginLog(reqDTO);
    }

    /**
     * 解析微信登录同时提交的手机号：优先 phoneCode，其次 mobile+smsCode。
     *
     * @param reqVO 微信登录入参
     * @return 明文手机号，未提交则 null
     */
    private String resolveWechatLoginMobile(MiniappAuthWechatLoginReqVO reqVO) {
        if (StringUtils.isNotBlank(reqVO.getPhoneCode())) {
            WxMaPhoneNumberInfo phoneInfo = socialClientService.getWxMaPhoneNumberInfo(
                    UserTypeEnum.MINI_APP.getCode(), reqVO.getPhoneCode());
            return phoneInfo.getPurePhoneNumber();
        }
        if (StringUtils.isNotBlank(reqVO.getMobile()) && StringUtils.isNotBlank(reqVO.getSmsCode())) {
            useSmsCode(reqVO.getMobile(), reqVO.getSmsCode(), SmsSceneEnum.MINIAPP_BIND.getCode());
            return reqVO.getMobile();
        }
        return null;
    }

    /** 校验并消费短信验证码 */
    private void useSmsCode(String mobile, String code, Integer scene) {
        smsCodeApi.useSmsCode(new SmsCodeUseReqDTO()
                .setMobile(mobile)
                .setCode(code)
                .setScene(scene)
                .setUsedIp(RequestUtils.getIp()));
    }

    /** 校验会员存在且未禁用 */
    private void validateMemberEnabled(Long memberId) {
        MemberRespDTO member = memberAuthApi.getMember(memberId);
        if (member == null) {
            throw exception(MEMBER_NOT_EXISTS);
        }
        if (CommonStatusEnum.DISABLE.getCode().equals(member.getStatus())) {
            throw exception(MEMBER_DISABLED);
        }
    }

    /** 写登录日志、更新最近登录、签发 OAuth2 令牌 */
    private MiniappAuthLoginRespVO createTokenAfterLoginSuccess(Long userId, String username,
                                                                  LoginLogTypeEnum logType, boolean needBindPhone) {
        createLoginLog(userId, username, logType, LoginResultEnum.SUCCESS);
        memberAuthApi.updateLogin(userId, RequestUtils.getIp());
        OAuth2AccessTokenDO accessTokenDO = oauth2TokenService.createAccessToken(
                userId, UserTypeEnum.MINI_APP.getCode(), OAuth2ClientConstants.CLIENT_ID_DEFAULT, null);
        return toLoginResp(accessTokenDO, needBindPhone);
    }

    private MiniappAuthLoginRespVO toLoginResp(OAuth2AccessTokenDO accessTokenDO, Boolean needBindPhone) {
        return MiniappAuthLoginRespVO.builder()
                .userId(accessTokenDO.getUserId())
                .accessToken(accessTokenDO.getAccessToken())
                .refreshToken(accessTokenDO.getRefreshToken())
                .expiresTime(accessTokenDO.getExpiresTime())
                .needBindPhone(needBindPhone)
                .build();
    }

    private void createLoginLog(Long userId, String username, LoginLogTypeEnum logType, LoginResultEnum result) {
        LoginLogCreateReqDTO reqDTO = new LoginLogCreateReqDTO();
        reqDTO.setLogType(logType.getType());
        reqDTO.setTraceId(TracerUtils.getTraceId());
        reqDTO.setUserId(userId);
        reqDTO.setUserType(UserTypeEnum.MINI_APP.getCode());
        reqDTO.setUsername(username);
        reqDTO.setUserAgent(ServletUtils.getUserAgent());
        reqDTO.setUserIp(RequestUtils.getIp());
        reqDTO.setResult(result.getCode());
        loginLogService.createLoginLog(reqDTO);
    }
}
