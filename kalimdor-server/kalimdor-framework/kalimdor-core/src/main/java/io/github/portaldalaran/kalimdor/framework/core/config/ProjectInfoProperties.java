package io.github.portaldalaran.kalimdor.framework.core.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 项目信息
 *
 * @author aohee@163.com
 */
@ConfigurationProperties(prefix = "kalimdor.info")
@Data
public class ProjectInfoProperties {


    private String version;

    private String basePackage;
}
