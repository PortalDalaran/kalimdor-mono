package io.github.portaldalaran.kalimdor.framework.core.api.logger;

import io.github.portaldalaran.kalimdor.framework.core.api.logger.dto.AccessLogCreateReqDTO;
import jakarta.validation.Valid;
import org.springframework.scheduling.annotation.Async;

/**
 * API 访问日志的 API 接口
 *
 * @author 芋道源码
 */
public interface AccessLogCommonApi {

    /**
     * 创建 API 访问日志
     *
     * @param createDTO 创建信息
     */
    void createAccessLog(@Valid AccessLogCreateReqDTO createDTO);

    /**
     * 【异步】创建 API 访问日志
     *
     * @param createDTO 访问日志 DTO
     */
    @Async
    default void createAccessLogAsync(AccessLogCreateReqDTO createDTO) {
        createAccessLog(createDTO);
    }

}
