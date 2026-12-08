package io.github.portaldalaran.kalimdor.infra.api.config;

import io.github.portaldalaran.kalimdor.infra.dal.dataobject.config.ConfigParameterDO;
import io.github.portaldalaran.kalimdor.infra.service.config.ConfigParameterService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/**
 * 参数配置 API 实现类
 *
 * @author aohee@163.com
 */
@Service
@Validated
public class ConfigApiImpl implements ConfigApi {

    @Resource
    private ConfigParameterService<ConfigParameterDO> configParameterService;

    @Override
    public String getConfigValueByKey(String key) {
        ConfigParameterDO config = configParameterService.getConfigByKey(key);
        return config != null ? config.getValue() : null;
    }

}
