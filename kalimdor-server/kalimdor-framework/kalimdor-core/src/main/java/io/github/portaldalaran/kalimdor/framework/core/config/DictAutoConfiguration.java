package io.github.portaldalaran.kalimdor.framework.core.config;

import io.github.portaldalaran.kalimdor.framework.core.api.dict.DictDataCommonApi;
import io.github.portaldalaran.kalimdor.framework.core.helper.DictHelper;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * @author aohee@163.com
 */
@AutoConfiguration
public class DictAutoConfiguration {

    @Bean
    @SuppressWarnings("InstantiationOfUtilityClass")
    public DictHelper dictUtils(DictDataCommonApi dictDataCommonApi) {
        DictHelper.init(dictDataCommonApi);
        return new DictHelper();
    }

}
