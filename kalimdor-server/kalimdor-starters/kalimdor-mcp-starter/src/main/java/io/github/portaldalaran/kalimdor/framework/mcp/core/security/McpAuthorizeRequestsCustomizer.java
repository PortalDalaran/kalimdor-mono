package io.github.portaldalaran.kalimdor.framework.mcp.core.security;

import io.github.portaldalaran.kalimdor.framework.core.config.WebProperties;
import io.github.portaldalaran.kalimdor.framework.security.config.AuthorizeRequestsCustomizer;
import jakarta.annotation.Resource;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;

/**
 * 把 {@code /mcp-api/**} 注册到 Spring Security 的 authenticated 规则。
 * <p>
 * 由 {@link io.github.portaldalaran.kalimdor.framework.security.config.KalimdorWebSecurityConfigurerAdapter}
 * 通过 {@code authorizeRequestsCustomizers} 列表自动接管。
 *
 * @author kalimdor
 */
public class McpAuthorizeRequestsCustomizer extends AuthorizeRequestsCustomizer {

    @Resource
    private WebProperties webProperties;

    @Override
    public void customize(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry registry) {
        String prefix = webProperties.getMcpApi().getPrefix();
        registry.requestMatchers(prefix + "/**").authenticated();
    }
}
