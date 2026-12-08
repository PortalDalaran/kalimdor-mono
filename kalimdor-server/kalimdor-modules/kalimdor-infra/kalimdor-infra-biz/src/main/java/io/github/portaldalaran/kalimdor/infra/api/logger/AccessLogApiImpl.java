package io.github.portaldalaran.kalimdor.infra.api.logger;

import io.github.portaldalaran.kalimdor.framework.core.api.logger.AccessLogCommonApi;
import io.github.portaldalaran.kalimdor.framework.core.api.logger.dto.AccessLogCreateReqDTO;
import io.github.portaldalaran.kalimdor.infra.service.logger.AccessLogService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/**
 * API 访问日志的 API 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
public class AccessLogApiImpl implements AccessLogCommonApi {

    @Resource
    private AccessLogService accessLogService;

    @Override
    public void createAccessLog(AccessLogCreateReqDTO createDTO) {
        accessLogService.createAccessLog(createDTO);
    }

}
