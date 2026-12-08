package io.github.portaldalaran.kalimdor.system.framework.dict.config;

import io.github.portaldalaran.kalimdor.framework.core.helper.DictHelper;
import io.github.portaldalaran.kalimdor.system.api.dict.DictDataApi;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * 字典自动配置类
 *
 * @author aohee@163.com
 */
@AutoConfiguration
public class DictAutoConfiguration {

    @Bean
    @SuppressWarnings("InstantiationOfUtilityClass")
    public DictHelper dictUtils(DictDataApi dictDataApi) {
        DictHelper.init(dictDataApi);
        return new DictHelper();
    }

}
