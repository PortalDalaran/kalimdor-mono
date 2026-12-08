package io.github.portaldalaran.kalimdor.framework.web.base.config;

import io.github.portaldalaran.kalimdor.framework.core.api.logger.AccessLogCommonApi;
import io.github.portaldalaran.kalimdor.framework.core.config.WebProperties;
import io.github.portaldalaran.kalimdor.framework.core.enums.WebFilterOrderEnum;
import io.github.portaldalaran.kalimdor.framework.web.base.core.filter.ApiAccessLogFilter;
import io.github.portaldalaran.kalimdor.framework.web.base.interceptor.ApiAccessLogInterceptor;
import jakarta.servlet.Filter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@AutoConfiguration(after = WebAutoConfiguration.class)
public class ApiLogAutoConfiguration implements WebMvcConfigurer {

    /**
     * 创建 ApiAccessLogFilter Bean，记录 API 请求日志
     */
    @Bean
    @ConditionalOnProperty(prefix = "kalimdor.access-log", value = "enable", matchIfMissing = true)
    // 允许使用 kalimdor.access-log.enable=false 禁用访问日志
    public FilterRegistrationBean<ApiAccessLogFilter> apiAccessLogFilter(WebProperties webProperties,
                                                                         @Value("${spring.application.name}") String applicationName,
                                                                         AccessLogCommonApi accessLogApi) {
        ApiAccessLogFilter filter = new ApiAccessLogFilter(webProperties, applicationName, accessLogApi);
        return createFilterBean(filter, WebFilterOrderEnum.API_ACCESS_LOG_FILTER);
    }

    private static <T extends Filter> FilterRegistrationBean<T> createFilterBean(T filter, Integer order) {
        FilterRegistrationBean<T> bean = new FilterRegistrationBean<>(filter);
        bean.setOrder(order);
        return bean;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new ApiAccessLogInterceptor());
    }

}
