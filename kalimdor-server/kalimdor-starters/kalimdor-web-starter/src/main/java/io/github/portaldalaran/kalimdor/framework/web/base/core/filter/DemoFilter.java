package io.github.portaldalaran.kalimdor.framework.web.base.core.filter;

import io.github.portaldalaran.kalimdor.framework.commons.http.ServletUtils;
import io.github.portaldalaran.kalimdor.framework.core.helper.AuthenticationHolder;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import static io.github.portaldalaran.kalimdor.framework.core.constant.ErrorCodeGlobalConstants.DEMO_DENY;


/**
 * 演示 Filter，禁止用户发起写操作，避免影响测试数据
 *
 * @author aohee@163.com
 */
public class DemoFilter extends OncePerRequestFilter {

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String method = request.getMethod();
        // 写操作时，不进行过滤率
        // 非登录用户时，不进行过滤
        return !StringUtils.equalsAnyIgnoreCase(method, "POST", "PUT", "DELETE")
                || AuthenticationHolder.getLoginUserId(request) == null;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) {
        // 直接返回 DEMO_DENY 的结果。即，请求不继续
        ServletUtils.writeJSON(response, CommonResult.error(DEMO_DENY));
    }

}
