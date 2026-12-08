package io.github.portaldalaran.kalimdor.framework.core.helper;

import io.github.portaldalaran.kalimdor.framework.commons.number.NumberUtils;
import io.github.portaldalaran.kalimdor.framework.core.config.WebProperties;
import io.github.portaldalaran.kalimdor.framework.core.enums.UserTypeEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.LoginUser;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Map;
import java.util.Objects;

/**
 * 用request中取 token，通过token获得当前登录用户
 *
 * @author aohee@163.com
 */
@Slf4j
public class AuthenticationHolder {

    public static final String HEADER_TENANT_ID = "tenant-id";
    private static final String REQUEST_ATTRIBUTE_LOGIN_USER_ID = "login_user_id";
    private static final String REQUEST_ATTRIBUTE_LOGIN_USER_TYPE = "login_user_type";
    private static final String REQUEST_ATTRIBUTE_COMMON_RESULT = "common_result";

    /**
     * HEADER 认证头 value 的前缀
     */
    public static final String AUTHORIZATION_BEARER = "Bearer";

    public static final String HEADER_VISIT_TENANT_ID = "visit-tenant-id";
    private static WebProperties properties;

    public AuthenticationHolder(WebProperties webProperties) {
        AuthenticationHolder.properties = webProperties;
    }

    /**
     * 返回认证对象
     *
     * @return
     */
    public static Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    /**
     * 获得访问的租户编号，从 header 中
     * 考虑到其它 framework 组件也会使用到租户编号，所以不得不放在 WebFrameworkUtils 统一提供
     *
     * @param request 请求
     * @return 租户编号
     */
    public static Long getVisitTenantId(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        String tenantId = request.getHeader(HEADER_VISIT_TENANT_ID);
        return NumberUtils.isLong(tenantId) ? Long.valueOf(tenantId) : null;
    }

    /**
     * 获得租户编号，从 header 中
     * 考虑到其它 framework 组件也会使用到租户编号，所以不得不放在 WebFrameworkUtils 统一提供
     *
     * @param request 请求
     * @return 租户编号
     */
    public static Long getTenantId(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        String tenantId = request.getHeader(HEADER_TENANT_ID);
        return NumberUtils.isLong(tenantId) ? Long.valueOf(tenantId) : null;
    }

    /**
     * 获取当前用户
     *
     * @return 当前用户
     */
    @Nullable
    public static LoginUser getLoginUser() {
        Authentication authentication = getAuthentication();
        if (authentication == null) {
            return null;
        }
        return authentication.getPrincipal() instanceof LoginUser ? (LoginUser) authentication.getPrincipal() : null;
    }

    /**
     * 获得当前用户的昵称，从上下文中
     *
     * @return 昵称
     */
    @Nullable
    public static String getLoginUserNickname() {
        LoginUser loginUser = getLoginUser();
        if (loginUser == null) {
            return null;
        }
        Map<String, String> info = loginUser.getInfo();
        if (info == null) {
            return "";
        }
        String nickname = info.get(LoginUser.INFO_KEY_NICKNAME);
        return nickname != null ? nickname : "";
    }

    /**
     * 获得当前基地端用户所属基地 ID，从 LoginUser.info 中读取。
     *
     * @return 基地 ID；非基地端或未写入时返回 null
     */
    @Nullable
    public static Long getLoginHotelId() {
        LoginUser loginUser = getLoginUser();
        if (loginUser == null) {
            return null;
        }
        Map<String, String> info = loginUser.getInfo();
        if (info == null) {
            return null;
        }
        String hotelId = info.get(LoginUser.INFO_KEY_HOTEL_ID);
        return NumberUtils.isLong(hotelId) ? Long.valueOf(hotelId) : null;
    }

    /**
     * 设置用户类型
     *
     * @param request  请求
     * @param userType 用户类型
     */
    public static void setLoginUserType(ServletRequest request, Integer userType) {
        request.setAttribute(REQUEST_ATTRIBUTE_LOGIN_USER_TYPE, userType);
    }


    public static void setLoginUserId(ServletRequest request, Long userId) {
        request.setAttribute(REQUEST_ATTRIBUTE_LOGIN_USER_ID, userId);
    }

    /**
     * 获得当前用户的编号，从请求中
     * 注意：该方法仅限于 framework 框架使用！！！
     *
     * @param request 请求
     * @return 用户编号
     */
    public static Long getLoginUserId(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        return (Long) request.getAttribute(REQUEST_ATTRIBUTE_LOGIN_USER_ID);
    }

    public static Long getLoginUserId() {
        HttpServletRequest request = getRequest();
        return getLoginUserId(request);
    }

    /**
     * 返回用户语言
     *
     * @return
     */
    public static String userLanguage() {
        if (Objects.isNull(getAuthentication())) {
            return "";
        }
//        SysUserVO userVO = getSysUserVO();
//        return Objects.isNull(userVO) ? "" : userVO.getLanguage();
        return "";
    }

    public static Integer getLoginUserType() {
        HttpServletRequest request = getRequest();
        return getLoginUserType(request);
    }

    public static HttpServletRequest getRequest() {
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        if (!(requestAttributes instanceof ServletRequestAttributes servletRequestAttributes)) {
            return null;
        }
        return servletRequestAttributes.getRequest();
    }


    /**
     * 获得当前用户的类型
     * 注意：该方法仅限于 web 相关的 framework 组件使用！！！
     *
     * @param request 请求
     * @return 用户编号
     */
    public static Integer getLoginUserType(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        // 1. 优先，从 Attribute 中获取
        Integer userType = (Integer) request.getAttribute(REQUEST_ATTRIBUTE_LOGIN_USER_TYPE);
        if (userType != null) {
            return userType;
        }
        // 2. 其次，基于 URL 前缀的约定
        if (request.getServletPath().startsWith(properties.getAdminApi().getPrefix())) {
            return UserTypeEnum.ADMIN.getCode();
        } else if (request.getServletPath().startsWith(properties.getMcpApi().getPrefix())) {
            return UserTypeEnum.MCP.getCode();
        } else if (request.getServletPath().startsWith(properties.getMiniAppApi().getPrefix())) {
            return UserTypeEnum.MINI_APP.getCode();
        }
        return null;
    }

    public static void setCommonResult(ServletRequest request, CommonResult<?> result) {
        request.setAttribute(REQUEST_ATTRIBUTE_COMMON_RESULT, result);
    }

    public static CommonResult<?> getCommonResult(ServletRequest request) {
        return (CommonResult<?>) request.getAttribute(REQUEST_ATTRIBUTE_COMMON_RESULT);
    }

    /**
     * 是否条件跳过权限校验，包括数据权限、功能权限
     *
     * @return 是否跳过
     */
    public static boolean skipPermissionCheck() {
        LoginUser loginUser = getLoginUser();
        if (loginUser == null) {
            return false;
        }
        if (loginUser.getVisitTenantId() == null) {
            return false;
        }
        // 重点：跨租户访问时，无法进行权限校验
        return !Objects.equals(loginUser.getVisitTenantId(), loginUser.getTenantId());
    }
}
