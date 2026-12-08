package io.github.portaldalaran.kalimdor.framework.mcp.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.portaldalaran.kalimdor.framework.core.api.logger.OperateLogCommonApi;
import io.github.portaldalaran.kalimdor.framework.core.enums.UserTypeEnum;
import io.github.portaldalaran.kalimdor.framework.mcp.controller.mcp.McpEndpointController;
import io.github.portaldalaran.kalimdor.framework.mcp.core.audit.McpAuditService;
import io.github.portaldalaran.kalimdor.framework.mcp.core.audit.McpSensitiveDataMasker;
import io.github.portaldalaran.kalimdor.framework.mcp.core.executor.McpExecutors;
import io.github.portaldalaran.kalimdor.framework.mcp.core.executor.McpMappingExecutor;
import io.github.portaldalaran.kalimdor.framework.mcp.core.registry.McpMappingRegistry;
import io.github.portaldalaran.kalimdor.framework.mcp.core.registry.McpModuleBeanDefinitionRegistrar;
import io.github.portaldalaran.kalimdor.framework.mcp.core.registry.McpModuleRegistrar;
import io.github.portaldalaran.kalimdor.framework.mcp.core.security.McpRateLimiter;
import io.github.portaldalaran.kalimdor.framework.mcp.core.security.McpScopeChecker;
import io.github.portaldalaran.kalimdor.framework.security.core.service.SecurityFrameworkService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * MCP starter 自动装配。
 * <p>
 * 通过 {@code kalimdor.mcp.enabled=false} 可一键关停所有 MCP 能力（端点不注册、Bean 不创建）。
 *
 * @author kalimdor
 */
@AutoConfiguration
@EnableConfigurationProperties(McpProperties.class)
@ConditionalOnProperty(prefix = "kalimdor.mcp", name = "enabled", havingValue = "true", matchIfMissing = true)
public class KalimdorMcpAutoConfiguration {

    @Resource
    private McpProperties mcpProperties;

    /**
     * 启动期扫描 {@code @McpModule} 类并以 camelCase 类简名注册为 Spring Bean，
     * 替代之前由 {@code @Component} 元注解触发的 stereotype 注册路径，避免同 module
     * 多 Action 类因 {@code @McpModule.value()} 被当作 bean name 而冲突。
     * <p>
     * {@code static} 是 Spring 对 {@link BeanDefinitionRegistryPostProcessor} 类型 Bean
     * 的标准要求：post processor 须在容器很早期实例化，{@code static} 工厂方法可以避免
     * 被外部 {@code @Configuration} 的初始化顺序拖累。
     */
    @Bean
    @ConditionalOnMissingBean
    public static McpModuleBeanDefinitionRegistrar mcpModuleBeanDefinitionRegistrar() {
        return new McpModuleBeanDefinitionRegistrar();
    }

    @Bean
    @Primary
    @ConditionalOnMissingBean
    public McpMappingRegistry mcpMappingRegistry() {
        return new McpMappingRegistry();
    }

    @Bean
    @ConditionalOnMissingBean
    public McpModuleRegistrar mcpModuleRegistrar(ApplicationContext applicationContext,
                                                 McpMappingRegistry registry,
                                                 ObjectMapper objectMapper) {
        return new McpModuleRegistrar(applicationContext, registry, mcpProperties, objectMapper);
    }

    @Bean(destroyMethod = "close")
    @Primary
    @ConditionalOnMissingBean
    public McpExecutors mcpExecutors() {
        return new McpExecutors(mcpProperties);
    }

    @Bean
    @ConditionalOnMissingBean
    public McpScopeChecker mcpScopeChecker() {
        return new McpScopeChecker();
    }

    @Bean
    @Primary
    @ConditionalOnMissingBean
    public McpRateLimiter mcpRateLimiter(ObjectProvider<StringRedisTemplate> redisTemplate) {
        return new McpRateLimiter(mcpProperties.getRateLimit(), "mcp",
                redisTemplate.getIfAvailable());
    }

    @Bean
    @ConditionalOnMissingBean
    public McpSensitiveDataMasker mcpSensitiveDataMasker(ObjectMapper objectMapper) {
        return new McpSensitiveDataMasker(objectMapper, mcpProperties.getAudit().getMaskFields());
    }

    @Bean
    @Primary
    @ConditionalOnMissingBean
    public McpAuditService mcpAuditService(OperateLogCommonApi operateLogApi,
                                           McpSensitiveDataMasker masker,
                                           ObjectMapper objectMapper) {
        return new McpAuditService(operateLogApi, masker, objectMapper, mcpProperties,
                UserTypeEnum.MCP.getCode());
    }

    @Bean
    @Primary
    @ConditionalOnMissingBean
    public McpMappingExecutor mcpMappingExecutor(McpMappingRegistry registry,
                                                 McpExecutors executors,
                                                 McpScopeChecker scopeChecker,
                                                 McpRateLimiter rateLimiter,
                                                 McpAuditService auditService,
                                                 ObjectMapper objectMapper,
                                                 SecurityFrameworkService securityFrameworkService,
                                                 jakarta.validation.Validator validator) {
        return new McpMappingExecutor(registry, executors, scopeChecker, rateLimiter, auditService,
                mcpProperties, objectMapper, securityFrameworkService, validator, null);
    }

//    @Bean
//    @ConditionalOnMissingBean
//    public McpAuthorizeRequestsCustomizer mcpAuthorizeRequestsCustomizer() {
//        return new McpAuthorizeRequestsCustomizer();
//    }

    @Bean
    @ConditionalOnMissingBean
    public McpEndpointController mcpEndpointController(McpMappingExecutor executor,
                                                       McpMappingRegistry registry) {
        return new McpEndpointController(executor, registry, mcpProperties);
    }
}
