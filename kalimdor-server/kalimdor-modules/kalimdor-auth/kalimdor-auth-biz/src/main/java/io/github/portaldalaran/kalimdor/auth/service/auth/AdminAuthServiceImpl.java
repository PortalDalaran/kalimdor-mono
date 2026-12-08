package io.github.portaldalaran.kalimdor.auth.service.auth;

import cn.hutool.core.collection.CollUtil;
import com.anji.captcha.model.common.ResponseModel;
import com.anji.captcha.model.vo.CaptchaVO;
import com.anji.captcha.service.CaptchaService;
import com.google.common.annotations.VisibleForTesting;
import io.github.portaldalaran.kalimdor.auth.api.logger.dto.LoginLogCreateReqDTO;
import io.github.portaldalaran.kalimdor.auth.api.social.dto.SocialUserBindReqDTO;
import io.github.portaldalaran.kalimdor.auth.api.social.dto.SocialUserRespDTO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.auth.vo.*;
import io.github.portaldalaran.kalimdor.auth.convert.auth.AuthConvert;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.oauth2.OAuth2AccessTokenDO;
import io.github.portaldalaran.kalimdor.auth.enums.logger.LoginLogTypeEnum;
import io.github.portaldalaran.kalimdor.auth.enums.logger.LoginResultEnum;
import io.github.portaldalaran.kalimdor.auth.enums.oauth2.OAuth2ClientConstants;
import io.github.portaldalaran.kalimdor.auth.service.logger.LoginLogService;
import io.github.portaldalaran.kalimdor.auth.service.oauth2.OAuth2TokenService;
import io.github.portaldalaran.kalimdor.auth.service.social.SocialUserService;
import io.github.portaldalaran.kalimdor.framework.commons.http.RequestUtils;
import io.github.portaldalaran.kalimdor.framework.commons.http.ServletUtils;
import io.github.portaldalaran.kalimdor.framework.commons.monitor.TracerUtils;
import io.github.portaldalaran.kalimdor.framework.commons.utils.ValidationUtils;
import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.enums.UserTypeEnum;
import io.github.portaldalaran.kalimdor.framework.core.helper.AuthenticationHolder;
import io.github.portaldalaran.kalimdor.system.api.permission.MenuApi;
import io.github.portaldalaran.kalimdor.system.api.permission.PermissionApi;
import io.github.portaldalaran.kalimdor.system.api.permission.RoleApi;
import io.github.portaldalaran.kalimdor.system.api.permission.dto.MenuRespDTO;
import io.github.portaldalaran.kalimdor.system.api.permission.dto.RoleRespDTO;
import io.github.portaldalaran.kalimdor.infra.api.sms.SmsCodeApi;
import io.github.portaldalaran.kalimdor.infra.api.sms.dto.code.SmsCodeUseReqDTO;
import io.github.portaldalaran.kalimdor.system.api.user.AdminUserApi;
import io.github.portaldalaran.kalimdor.system.api.user.dto.AdminUserDTO;
import io.github.portaldalaran.kalimdor.system.api.user.dto.AdminUserRespDTO;
import io.github.portaldalaran.kalimdor.system.api.user.dto.AuthRegisterReqDTO;
import io.github.portaldalaran.kalimdor.infra.enums.sms.SmsSceneEnum;
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import static io.github.portaldalaran.kalimdor.auth.constants.ErrorCodeConstants.*;
import static io.github.portaldalaran.kalimdor.framework.commons.collection.CollectionUtils.convertSet;
import static io.github.portaldalaran.kalimdor.framework.core.utils.ServiceExceptionUtils.exception;
import static io.github.portaldalaran.kalimdor.system.enums.ErrorCodeConstants.USER_MOBILE_NOT_EXISTS;
import static io.github.portaldalaran.kalimdor.system.enums.ErrorCodeConstants.USER_NOT_EXISTS;


/**
 * Auth Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Slf4j
public class AdminAuthServiceImpl implements AdminAuthService {

    @Resource
    private AdminUserApi adminUserApi;
    @Resource
    private PermissionApi permissionApi;
    @Resource
    private RoleApi roleApi;
    @Resource
    private MenuApi menuApi;
    @Resource
    private LoginLogService loginLogService;
    @Resource
    private OAuth2TokenService oauth2TokenService;
    @Resource
    private SocialUserService socialUserService;
    @Resource
    private Validator validator;
    @Resource
    private CaptchaService captchaService;
    @Resource
    private SmsCodeApi smsCodeApi;

    /**
     * 验证码的开关，默认为 true
     */
    @Value("${kalimdor.captcha.enable:true}")
    private Boolean captchaEnable;

    @Override
    public AdminUserDTO authenticate(String username, String password) {
        final LoginLogTypeEnum logTypeEnum = LoginLogTypeEnum.LOGIN_USERNAME;
        // 校验账号是否存在
        AdminUserDTO user = adminUserApi.getUserByUsername(username);
        if (user == null) {
            createLoginLog(null, username, logTypeEnum, LoginResultEnum.BAD_CREDENTIALS);
            throw exception(AUTH_LOGIN_BAD_CREDENTIALS);
        }
        if (!adminUserApi.isPasswordMatch(password, user.getPassword())) {
            createLoginLog(user.getId(), username, logTypeEnum, LoginResultEnum.BAD_CREDENTIALS);
            throw exception(AUTH_LOGIN_BAD_CREDENTIALS);
        }
        // 校验是否禁用
        if (CommonStatusEnum.DISABLE.getCode().equals(user.getStatus())) {
            createLoginLog(user.getId(), username, logTypeEnum, LoginResultEnum.USER_DISABLED);
            throw exception(AUTH_LOGIN_USER_DISABLED);
        }
        return user;
    }

    @Override
    public AuthLoginRespVO login(AuthLoginReqVO reqVO) {
        // 校验验证码
        validateCaptcha(reqVO);

        // 使用账号密码，进行登录
        AdminUserDTO user = authenticate(reqVO.getUsername(), reqVO.getPassword());

        // 如果 socialType 非空，说明需要绑定社交用户
        if (reqVO.getSocialType() != null) {
            socialUserService.bindSocialUser(new SocialUserBindReqDTO(user.getId(), getUserType().getCode(),
                    reqVO.getSocialType(), reqVO.getSocialCode(), reqVO.getSocialState()));
        }
        // 创建 Token 令牌，记录登录日志
        return createTokenAfterLoginSuccess(user.getId(), reqVO.getUsername(), LoginLogTypeEnum.LOGIN_USERNAME);
    }

    @Override
    public void sendSmsCode(AuthSmsSendReqVO reqVO) {
        // 如果是重置密码场景，需要校验图形验证码是否正确
        if (Objects.equals(SmsSceneEnum.ADMIN_MEMBER_RESET_PASSWORD.getCode(), reqVO.getScene())) {
            ResponseModel response = doValidateCaptcha(reqVO);
            if (!response.isSuccess()) {
                throw exception(AUTH_REGISTER_CAPTCHA_CODE_ERROR, response.getRepMsg());
            }
        }

        // 登录场景，验证是否存在
        if (adminUserApi.getUserByMobile(reqVO.getMobile()) == null) {
            throw exception(AUTH_MOBILE_NOT_EXISTS);
        }
        // 发送验证码
        smsCodeApi.sendSmsCode(AuthConvert.INSTANCE.convert(reqVO).setCreateIp(RequestUtils.getIp()));
    }

    @Override
    public AuthLoginRespVO smsLogin(AuthSmsLoginReqVO reqVO) {
        // 校验验证码
        smsCodeApi.useSmsCode(AuthConvert.INSTANCE.convert(reqVO, SmsSceneEnum.ADMIN_MEMBER_LOGIN.getCode(), RequestUtils.getIp()));

        // 获得用户信息
        AdminUserDTO user = adminUserApi.getUserByMobile(reqVO.getMobile());
        if (user == null) {
            throw exception(USER_NOT_EXISTS);
        }

        // 创建 Token 令牌，记录登录日志
        return createTokenAfterLoginSuccess(user.getId(), reqVO.getMobile(), LoginLogTypeEnum.LOGIN_MOBILE);
    }

    private void createLoginLog(Long userId, String username,
                                LoginLogTypeEnum logTypeEnum, LoginResultEnum loginResult) {
        // 插入登录日志
        LoginLogCreateReqDTO reqDTO = new LoginLogCreateReqDTO();
        reqDTO.setLogType(logTypeEnum.getType());
        reqDTO.setTraceId(TracerUtils.getTraceId());
        reqDTO.setUserId(userId);
        reqDTO.setUserType(getUserType().getCode());
        reqDTO.setUsername(username);
        reqDTO.setUserAgent(ServletUtils.getUserAgent());
        reqDTO.setUserIp(RequestUtils.getIp());
        reqDTO.setResult(loginResult.getCode());
        loginLogService.createLoginLog(reqDTO);
        // 更新最后登录时间
        if (userId != null && Objects.equals(LoginResultEnum.SUCCESS.getCode(), loginResult.getCode())) {
            adminUserApi.updateUserLogin(userId, RequestUtils.getIp());
        }
    }

    @Override
    public AuthLoginRespVO socialLogin(AuthSocialLoginReqVO reqVO) {
        // 使用 code 授权码，进行登录。然后，获得到绑定的用户编号
        SocialUserRespDTO socialUser = socialUserService.getSocialUserByCode(UserTypeEnum.ADMIN.getCode(), reqVO.getType(),
                reqVO.getCode(), reqVO.getState());
        if (socialUser == null || socialUser.getUserId() == null) {
            throw exception(AUTH_THIRD_LOGIN_NOT_BIND);
        }

        // 获得用户
        AdminUserRespDTO user = adminUserApi.getUser(socialUser.getUserId());
        if (user == null) {
            throw exception(USER_NOT_EXISTS);
        }

        // 创建 Token 令牌，记录登录日志
        return createTokenAfterLoginSuccess(user.getId(), user.getUsername(), LoginLogTypeEnum.LOGIN_SOCIAL);
    }

    @VisibleForTesting
    void validateCaptcha(AuthLoginReqVO reqVO) {
        ResponseModel response = doValidateCaptcha(reqVO);
        // 校验验证码
        if (!response.isSuccess()) {
            // 创建登录失败日志（验证码不正确)
            createLoginLog(null, reqVO.getUsername(), LoginLogTypeEnum.LOGIN_USERNAME, LoginResultEnum.CAPTCHA_CODE_ERROR);
            throw exception(AUTH_LOGIN_CAPTCHA_CODE_ERROR, response.getRepMsg());
        }
    }

    private ResponseModel doValidateCaptcha(CaptchaVerificationReqVO reqVO) {
        // 如果验证码关闭，则不进行校验
        if (!captchaEnable) {
            return ResponseModel.success();
        }
        ValidationUtils.validate(validator, reqVO, CaptchaVerificationReqVO.CodeEnableGroup.class);
        CaptchaVO captchaVO = new CaptchaVO();
        captchaVO.setCaptchaVerification(reqVO.getCaptchaVerification());
        return captchaService.verification(captchaVO);
    }

    private AuthLoginRespVO createTokenAfterLoginSuccess(Long userId, String username, LoginLogTypeEnum logType) {
        // 插入登陆日志
        createLoginLog(userId, username, logType, LoginResultEnum.SUCCESS);
        // 创建访问令牌
        OAuth2AccessTokenDO accessTokenDO = oauth2TokenService.createAccessToken(userId, getUserType().getCode(),
                OAuth2ClientConstants.CLIENT_ID_DEFAULT, null);
        // 构建返回结果
        return AuthConvert.INSTANCE.convert(accessTokenDO);
    }

    @Override
    public AuthLoginRespVO refreshToken(String refreshToken) {
        OAuth2AccessTokenDO accessTokenDO = oauth2TokenService.refreshAccessToken(refreshToken, OAuth2ClientConstants.CLIENT_ID_DEFAULT);
        return AuthConvert.INSTANCE.convert(accessTokenDO);
    }

    @Override
    public void logout(String token, Integer logType) {
        // 删除访问令牌
        OAuth2AccessTokenDO accessTokenDO = oauth2TokenService.removeAccessToken(token);
        if (accessTokenDO == null) {
            return;
        }
        // 删除成功，则记录登出日志
        createLogoutLog(accessTokenDO.getUserId(), accessTokenDO.getUserType(), logType);
    }

    private void createLogoutLog(Long userId, Integer userType, Integer logType) {
        LoginLogCreateReqDTO reqDTO = new LoginLogCreateReqDTO();
        reqDTO.setLogType(logType);
        reqDTO.setTraceId(TracerUtils.getTraceId());
        reqDTO.setUserId(userId);
        reqDTO.setUserType(userType);
        if (Objects.equals(getUserType().getCode(), userType)) {
            reqDTO.setUsername(getUsername(userId));
        }
        reqDTO.setUserAgent(ServletUtils.getUserAgent());
        reqDTO.setUserIp(RequestUtils.getIp());
        reqDTO.setResult(LoginResultEnum.SUCCESS.getCode());
        loginLogService.createLoginLog(reqDTO);
    }

    private String getUsername(Long userId) {
        if (userId == null) {
            return null;
        }
        AdminUserRespDTO user = adminUserApi.getUser(userId);
        return user != null ? user.getUsername() : null;
    }

    private UserTypeEnum getUserType() {
        return UserTypeEnum.ADMIN;
    }

    @Override
    public AuthLoginRespVO register(AuthRegisterReqVO registerReqVO) {
        // 1. 校验验证码
        validateCaptcha(registerReqVO);

        // 2. 校验用户名是否已存在
        AuthRegisterReqDTO reqDTO = AuthConvert.INSTANCE.convertRegisterReq(registerReqVO);
        Long userId = adminUserApi.registerUser(reqDTO);

        // 3. 创建 Token 令牌，记录登录日志
        return createTokenAfterLoginSuccess(userId, registerReqVO.getUsername(), LoginLogTypeEnum.LOGIN_USERNAME);
    }

    @VisibleForTesting
    void validateCaptcha(AuthRegisterReqVO reqVO) {
        ResponseModel response = doValidateCaptcha(reqVO);
        // 验证不通过
        if (!response.isSuccess()) {
            throw exception(AUTH_REGISTER_CAPTCHA_CODE_ERROR, response.getRepMsg());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(AuthResetPasswordReqVO reqVO) {
        AdminUserDTO userByMobile = adminUserApi.getUserByMobile(reqVO.getMobile());
        if (userByMobile == null) {
            throw exception(USER_MOBILE_NOT_EXISTS);
        }

        smsCodeApi.useSmsCode(new SmsCodeUseReqDTO()
                .setCode(reqVO.getCode())
                .setMobile(reqVO.getMobile())
                .setScene(SmsSceneEnum.ADMIN_MEMBER_RESET_PASSWORD.getCode())
                .setUsedIp(RequestUtils.getIp())
        );

        adminUserApi.updateUserPassword(userByMobile.getId(), reqVO.getPassword());
    }

    @Override
    public AuthPermissionInfoRespVO getPermissionInfo() {
        // 1.1 获得用户信息
        Long userId = AuthenticationHolder.getLoginUserId();
        AdminUserRespDTO user = adminUserApi.getUser(userId);
        if (user == null) {
            return null;
        }
        // 1.2 获得角色列表
        Set<Long> roleIds = permissionApi.getUserRoleIdListByUserId(userId);
        if (CollUtil.isEmpty(roleIds)) {
            return AuthConvert.INSTANCE.convert(user, Collections.emptyList(), Collections.emptyList());
        }
        List<RoleRespDTO> roles = roleApi.getRoleList(roleIds);
        // 移除禁用的角色
        roles.removeIf(role -> !CommonStatusEnum.ENABLE.getCode().equals(role.getStatus()));

        // 1.3 获得菜单列表
        Set<Long> menuIds = permissionApi.getRoleMenuListByRoleId(convertSet(roles, RoleRespDTO::getId));
        List<MenuRespDTO> menuList = menuApi.getMenuListWithOutDisableMenus(menuIds);

        return AuthConvert.INSTANCE.convert(user, roles, menuList);
    }
}
