package io.github.portaldalaran.kalimdor.framework.crypt.config;

import io.github.portaldalaran.kalimdor.framework.crypt.CryptHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 加密包配置类
 *
 * @author aohee@163.com
 */
@Configuration
@Slf4j
@EnableConfigurationProperties(CryptProperties.class)
public class CryptConfiguration {

    @Bean
    public CryptHelper cryptHelper(CryptProperties cryptProperties) {
        return new CryptHelper(cryptProperties);
    }

}
