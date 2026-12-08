package io.github.portaldalaran.kalimdor.infra.api.logger;

import io.github.portaldalaran.kalimdor.framework.core.api.logger.ErrorLogCommonApi;
import io.github.portaldalaran.kalimdor.framework.core.api.logger.dto.ErrorLogCreateReqDTO;
import io.github.portaldalaran.kalimdor.infra.service.logger.ErrorLogService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/**
 * 访问日志API接口
 *
 * @author 芋道源码
 */
@Service
@Validated
public class ErrorLogApiImpl implements ErrorLogCommonApi {

    @Resource
    private ErrorLogService errorLogService;

    @Override
    public void createErrorLog(ErrorLogCreateReqDTO createDTO) {
        errorLogService.createErrorLog(createDTO);
    }

}
