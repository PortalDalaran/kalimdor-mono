package io.github.portaldalaran.kalimdor.framework.tenant.core.web;

import io.github.portaldalaran.kalimdor.framework.core.config.WebProperties;
import io.github.portaldalaran.kalimdor.framework.core.helper.AuthenticationHolder;
import io.github.portaldalaran.kalimdor.framework.tenant.config.TenantProperties;
import io.github.portaldalaran.kalimdor.framework.tenant.core.context.TenantContextHolder;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.Strings;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 多租户 Context Web 过滤器
 * 将请求 Header 中的 tenant-id 解析出来，添加到 {@link TenantContextHolder} 中，这样后续的 DB 等操作，可以获得到租户编号。
 * 小程序、基地端等单租户入口在未传 tenant-id 时使用 {@link TenantProperties#getDefaultTenantId()}。
 *
 * @author 芋道源码
 */
@RequiredArgsConstructor
public class TenantContextWebFilter extends OncePerRequestFilter {

    private final TenantProperties tenantProperties;
    private final WebProperties webProperties;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Long tenantId = AuthenticationHolder.getTenantId(request);
        if (tenantId == null) {
            tenantId = resolveDefaultTenantId(request);
        }
        if (tenantId != null) {
            TenantContextHolder.setTenantId(tenantId);
        }
        try {
            chain.doFilter(request, response);
        } finally {
            TenantContextHolder.clear();
        }
    }

    /**
     * 小程序端固定单租户，未传 Header 时使用默认租户编号
     */
    private Long resolveDefaultTenantId(HttpServletRequest request) {
        Long defaultTenantId = tenantProperties.getDefaultTenantId();
        if (defaultTenantId == null) {
            return null;
        }
        String uri = request.getRequestURI();
        if (Strings.CI.startsWith(uri, webProperties.getMiniAppApi().getPrefix())) {
            return defaultTenantId;
        }
        return null;
    }

}
