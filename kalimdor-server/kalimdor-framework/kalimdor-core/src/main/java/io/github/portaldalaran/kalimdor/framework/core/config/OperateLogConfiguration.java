package io.github.portaldalaran.kalimdor.framework.core.config;

import com.mzt.logapi.service.ILogRecordService;
import com.mzt.logapi.starter.annotation.EnableLogRecord;
import io.github.portaldalaran.kalimdor.framework.core.operatelog.LogRecordServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.core.Ordered;
import org.springframework.core.PriorityOrdered;

/**
 * 操作日志配置类
 *
 * @author HUIHUI
 */
@EnableLogRecord(tenant = "") // 貌似用不上 tenant 这玩意给个空好啦
@AutoConfiguration
@Slf4j
public class OperateLogConfiguration {

    /**
     * 去掉启动时警告
     *
     * @EnableLogRecord 引入的 mzt-logapi 在初始化期间，有一批配置类/属性/监控 Bean
     * 在 threadPoolTaskExecutorBeanPostProcessor 创建阶段被提前创建，
     * 于是 BeanPostProcessorChecker 提示“没机会被所有 BPP 处理”。
     * <p>
     * 由于这些 Bean 来自三方依赖，最稳妥的处理方式是：
     * 把它们的 BeanDefinition.role 标记为 ROLE_INFRASTRUCTURE （Spring 自己也建议这么做），
     * 这样即使早创建也不会再打印该 WARN。
     */
    @Bean
    public static BeanDefinitionRegistryPostProcessor logRecordInfrastructureRolePostProcessor() {
        return new LogRecordInfrastructureRolePostProcessor();
    }

    private static class LogRecordInfrastructureRolePostProcessor implements BeanDefinitionRegistryPostProcessor, PriorityOrdered {

        @Override
        public void postProcessBeanDefinitionRegistry(BeanDefinitionRegistry registry) throws BeansException {
            for (String beanName : registry.getBeanDefinitionNames()) {
                if (!beanName.startsWith("com.mzt.logapi.")
                        && !beanName.startsWith("mzt.log.record-")
                        && !"logRecordPerformanceMonitor".equals(beanName)) {
                    continue;
                }
                registry.getBeanDefinition(beanName).setRole(BeanDefinition.ROLE_INFRASTRUCTURE);
            }
        }

        @Override
        public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        }

        @Override
        public int getOrder() {
            return Ordered.HIGHEST_PRECEDENCE;
        }

    }

    @Bean
    @Primary
    public ILogRecordService iLogRecordServiceImpl() {
        return new LogRecordServiceImpl();
    }

}
