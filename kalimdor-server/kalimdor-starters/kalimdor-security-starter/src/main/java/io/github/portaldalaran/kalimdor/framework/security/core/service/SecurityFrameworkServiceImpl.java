package io.github.portaldalaran.kalimdor.framework.security.core.service;


import io.github.portaldalaran.kalimdor.framework.commons.collection.CollectionUtils;
import io.github.portaldalaran.kalimdor.framework.core.api.permission.PermissionCommonApi;
import io.github.portaldalaran.kalimdor.framework.core.helper.AuthenticationHolder;
import io.github.portaldalaran.kalimdor.framework.core.pojo.LoginUser;
import lombok.AllArgsConstructor;

import java.util.Arrays;


/**
 * 默认的 {@link SecurityFrameworkService} 实现类
 *
 * @author aohee@163.com
 */
@AllArgsConstructor
public class SecurityFrameworkServiceImpl implements SecurityFrameworkService {

    private final PermissionCommonApi permissionApi;

    @Override
    public boolean hasPermission(String permission) {
        return hasAnyPermissions(permission);
    }

    @Override
    public boolean hasAnyPermissions(String... permissions) {
        // 特殊：跨租户访问
        if (AuthenticationHolder.skipPermissionCheck()) {
            return true;
        }

        Long userId = AuthenticationHolder.getLoginUserId();
        if (userId == null) {
            return false;
        }
        return permissionApi.hasAnyPermissions(userId, permissions);
    }

    @Override
    public boolean hasRole(String role) {
        return hasAnyRoles(role);
    }

    @Override
    public boolean hasAnyRoles(String... roles) {
        // 特殊：跨租户访问
        if (AuthenticationHolder.skipPermissionCheck()) {
            return true;
        }

        Long userId = AuthenticationHolder.getLoginUserId();
        if (userId == null) {
            return false;
        }
        return permissionApi.hasAnyRoles(userId, roles);
    }

    @Override
    public boolean hasScope(String scope) {
        return hasAnyScopes(scope);
    }

    @Override
    public boolean hasAnyScopes(String... scope) {
        // 特殊：跨租户访问
        if (AuthenticationHolder.skipPermissionCheck()) {
            return true;
        }

        LoginUser user = AuthenticationHolder.getLoginUser();
        if (user == null) {
            return false;
        }
        return CollectionUtils.containsAny(user.getScopes(), Arrays.asList(scope));
    }

}
