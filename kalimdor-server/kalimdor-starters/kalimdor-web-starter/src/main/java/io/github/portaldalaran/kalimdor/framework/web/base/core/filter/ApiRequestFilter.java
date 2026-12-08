package io.github.portaldalaran.kalimdor.framework.web.base.core.filter;

import io.github.portaldalaran.kalimdor.framework.core.config.WebProperties;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.Strings;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 过滤 /admin-api、/miniapp-api、/mcp-api 等 API 请求的过滤器
 *
 * @author aohee@163.com
 */
@RequiredArgsConstructor
public abstract class ApiRequestFilter extends OncePerRequestFilter {

    protected final WebProperties webProperties;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // 只过滤 API 请求的地址
        return !Strings.CI.startsWithAny(request.getRequestURI(),
                webProperties.getAdminApi().getPrefix(),
                webProperties.getMcpApi().getPrefix(),
                webProperties.getMiniAppApi().getPrefix());
    }

}
