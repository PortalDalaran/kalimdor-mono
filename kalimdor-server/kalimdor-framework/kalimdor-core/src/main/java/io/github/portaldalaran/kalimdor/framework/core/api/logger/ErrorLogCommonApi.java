package io.github.portaldalaran.kalimdor.framework.core.api.logger;

import io.github.portaldalaran.kalimdor.framework.core.api.logger.dto.ErrorLogCreateReqDTO;
import jakarta.validation.Valid;
import org.springframework.scheduling.annotation.Async;

/**
 * 错误日志的API接口
 *
 * @author 芋道源码
 */
public interface ErrorLogCommonApi {

    /**
     * 创建 API 错误日志
     *
     * @param createDTO 创建信息
     */
    void createErrorLog(@Valid ErrorLogCreateReqDTO createDTO);

    /**
     * 【异步】创建 API 异常日志
     *
     * @param createDTO 异常日志 DTO
     */
    @Async
    default void createErrorLogAsync(ErrorLogCreateReqDTO createDTO) {
        createErrorLog(createDTO);
    }

}
