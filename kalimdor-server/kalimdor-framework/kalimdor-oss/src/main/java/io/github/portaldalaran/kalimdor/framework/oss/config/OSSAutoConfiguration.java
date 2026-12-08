package io.github.portaldalaran.kalimdor.framework.oss.config;


import io.github.portaldalaran.kalimdor.framework.oss.core.client.OSSClientFactory;
import io.github.portaldalaran.kalimdor.framework.oss.core.client.OSSClientFactoryImpl;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * 对象存储配置类
 *
 * @author aohee@163.com
 */
@AutoConfiguration
public class OSSAutoConfiguration {

    @Bean
    public OSSClientFactory fileClientFactory() {
        return new OSSClientFactoryImpl();
    }

}
