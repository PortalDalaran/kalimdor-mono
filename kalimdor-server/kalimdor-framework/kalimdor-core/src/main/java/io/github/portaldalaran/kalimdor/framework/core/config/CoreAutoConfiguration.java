package io.github.portaldalaran.kalimdor.framework.core.config;

import io.github.portaldalaran.kalimdor.framework.core.helper.SpringBeanHelper;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Import;

/**
 * kalimdor-core 自动配置类
 *
 * @author aohee@163.com
 */
@AutoConfiguration
@EnableConfigurationProperties(ProjectInfoProperties.class)
@Import({SpringBeanHelper.class})
public class CoreAutoConfiguration {
}
