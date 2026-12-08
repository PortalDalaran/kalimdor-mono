package io.github.portaldalaran.kalimdor.codegen.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 代码生成配置。
 *
 * @author aohee@163.com
 */
@Component
@ConfigurationProperties(prefix = "kalimdor.codegen")
@Data
public class CodegenProperties {

    /**
     * 仓库根目录；留空则从进程工作目录逐级向上探测。
     * <p>
     * 金样例源码就是模板，所以生成时必须能读到仓库源码。
     */
    private String repoRoot;
}
