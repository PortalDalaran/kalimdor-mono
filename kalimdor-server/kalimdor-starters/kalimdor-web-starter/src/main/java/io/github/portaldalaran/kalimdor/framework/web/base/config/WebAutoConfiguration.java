package io.github.portaldalaran.kalimdor.framework.web.base.config;


import io.github.portaldalaran.kalimdor.framework.core.api.logger.ErrorLogCommonApi;
import io.github.portaldalaran.kalimdor.framework.core.config.WebProperties;
import io.github.portaldalaran.kalimdor.framework.core.enums.WebFilterOrderEnum;
import io.github.portaldalaran.kalimdor.framework.core.helper.AuthenticationHolder;
import io.github.portaldalaran.kalimdor.framework.web.base.core.filter.CacheRequestBodyFilter;
import io.github.portaldalaran.kalimdor.framework.web.base.core.filter.DemoFilter;
import io.github.portaldalaran.kalimdor.framework.web.base.core.handler.GlobalExceptionHandler;
import io.github.portaldalaran.kalimdor.framework.web.base.core.handler.GlobalResponseBodyHandler;
import io.github.portaldalaran.taming.core.QueryCriteriaMethodArgumentResolver;
import jakarta.annotation.Resource;
import jakarta.servlet.Filter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.web.client.RestTemplateAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.OrderComparator;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * @author aohee
 */
@AutoConfiguration
@EnableConfigurationProperties({WebProperties.class})
public class WebAutoConfiguration implements WebMvcConfigurer {

    @Resource
    private WebProperties webProperties;

    /**
     * 应用名
     */
    @Value("${spring.application.name}")
    private String applicationName;

    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        configurePathMatch(configurer, webProperties.getAdminApi());
        configurePathMatch(configurer, webProperties.getMcpApi());
        configurePathMatch(configurer, webProperties.getMiniAppApi());
    }

    /**
     * 添加自定义解析器
     *
     * @param resolvers
     */
    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(new QueryCriteriaMethodArgumentResolver());
        OrderComparator.sort(resolvers);
        WebMvcConfigurer.super.addArgumentResolvers(resolvers);
    }
    /**
     * 设置 API 前缀，仅仅匹配 controller 包下的
     *
     * @param configurer 配置
     * @param api        API 配置
     */
    private void configurePathMatch(PathMatchConfigurer configurer, WebProperties.Api api) {
        AntPathMatcher antPathMatcher = new AntPathMatcher(".");
        configurer.addPathPrefix(api.getPrefix(), clazz -> clazz.isAnnotationPresent(RestController.class)
                && matchesControllerPackage(antPathMatcher, api.getController(), clazz.getPackage().getName()));
    }

    /**
     * 判断 Controller 是否属于该端。
     * <p>
     * {@code **.controller.mcp.**} 能匹配 {@code ...controller.mcp.admin}，
     * 但不能匹配直接落在 {@code ...controller.mcp} 的类。
     * 后者若不补前缀，管理端入口会落在 {@code /endpoint} 而不是 {@code /mcp-api}。
     *
     * @param matcher     以 {@code .} 为分隔符的 Ant 匹配器
     * @param pattern     端包规则，如 {@code **.controller.mcp.**}
     * @param packageName Controller 所在包
     * @return 是否挂该端前缀
     */
    private static boolean matchesControllerPackage(AntPathMatcher matcher, String pattern, String packageName) {
        if (matcher.match(pattern, packageName)) {
            return true;
        }
        if (pattern.endsWith(".**")) {
            return matcher.match(pattern.substring(0, pattern.length() - 3), packageName);
        }
        return false;
    }

    @Bean
    public GlobalExceptionHandler globalExceptionHandler(ErrorLogCommonApi errorLogApi) {
        return new GlobalExceptionHandler(applicationName, errorLogApi);
    }

    @Bean
    public GlobalResponseBodyHandler globalResponseBodyHandler() {
        return new GlobalResponseBodyHandler();
    }

    @Bean
    @SuppressWarnings("InstantiationOfUtilityClass")
    public AuthenticationHolder authenticationHolder(WebProperties webProperties) {
        // 由于 AuthenticationHolder 需要使用到 webProperties 属性，所以注册为一个 Bean
        return new AuthenticationHolder(webProperties);
    }

    // ========== Filter 相关 ==========

    /**
     * 创建 CorsFilter Bean，解决跨域问题
     */
    @Bean
    public FilterRegistrationBean<CorsFilter> corsFilterBean() {
        // 创建 CorsConfiguration 对象
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(true);
        // 设置访问源地址
        config.addAllowedOriginPattern("*");
        // 设置访问源请求头
        config.addAllowedHeader("*");
        // 设置访问源请求方法
        config.addAllowedMethod("*");
        // 创建 UrlBasedCorsConfigurationSource 对象
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // 对接口配置跨域设置
        source.registerCorsConfiguration("/**", config);
        return createFilterBean(new CorsFilter(source), WebFilterOrderEnum.CORS_FILTER);
    }

    /**
     * 创建 RequestBodyCacheFilter Bean，可重复读取请求内容
     */
    @Bean
    public FilterRegistrationBean<CacheRequestBodyFilter> requestBodyCacheFilter() {
        return createFilterBean(new CacheRequestBodyFilter(), WebFilterOrderEnum.REQUEST_BODY_CACHE_FILTER);
    }

    /**
     * 创建 DemoFilter Bean，演示模式
     */
    @Bean
    @ConditionalOnProperty(value = "kalimdor.demo", havingValue = "true")
    public FilterRegistrationBean<DemoFilter> demoFilter() {
        return createFilterBean(new DemoFilter(), WebFilterOrderEnum.DEMO_FILTER);
    }

    public static <T extends Filter> FilterRegistrationBean<T> createFilterBean(T filter, Integer order) {
        FilterRegistrationBean<T> bean = new FilterRegistrationBean<>(filter);
        bean.setOrder(order);
        return bean;
    }

    /**
     * 创建 RestTemplate 实例
     *
     * @param restTemplateBuilder {@link RestTemplateAutoConfiguration#restTemplateBuilder}
     */
    @Bean
    @ConditionalOnMissingBean
    public RestTemplate restTemplate(RestTemplateBuilder restTemplateBuilder) {
        return restTemplateBuilder.build();
    }

}
