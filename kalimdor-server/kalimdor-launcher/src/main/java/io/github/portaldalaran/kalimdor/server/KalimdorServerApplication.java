package io.github.portaldalaran.kalimdor.server;

import io.github.portaldalaran.kalimdor.framework.commons.spring.SpringBeanUtils;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

/**
 * Kalimdor 启动类
 *
 * @author aohee@163.com
 */
@SuppressWarnings("SpringComponentScan")
@SpringBootApplication(scanBasePackages = {
        "${kalimdor.info.base-package}.server",
        "${kalimdor.info.base-package}.sample",
        "${kalimdor.info.base-package}.codegen",
        "${kalimdor.info.base-package}.system",
        "${kalimdor.info.base-package}.auth",
        "${kalimdor.info.base-package}.infra"
})
public class KalimdorServerApplication {

    public static void main(String[] args) {
        ApplicationContext context = SpringApplication.run(KalimdorServerApplication.class, args);
        SpringBeanUtils.setContext(context);
    }
}
