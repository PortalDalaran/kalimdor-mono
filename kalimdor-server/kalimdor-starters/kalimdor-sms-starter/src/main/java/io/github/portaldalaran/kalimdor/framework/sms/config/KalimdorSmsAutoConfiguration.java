package io.github.portaldalaran.kalimdor.framework.sms.config;

import io.github.portaldalaran.kalimdor.framework.sms.core.client.SmsClientFactory;
import io.github.portaldalaran.kalimdor.framework.sms.core.client.impl.SmsClientFactoryImpl;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * 短信自动配置类，包括短信客户端、短信验证码两部分
 *
 * @author 芋道源码
 */
@AutoConfiguration
@EnableConfigurationProperties(SmsCodeProperties.class)
public class KalimdorSmsAutoConfiguration {

    @Bean
    public SmsClientFactory smsClientFactory() {
        return new SmsClientFactoryImpl();
    }

}
