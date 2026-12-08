package io.github.portaldalaran.kalimdor.infra.controller.admin.logger.vo.errorlog;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static io.github.portaldalaran.kalimdor.framework.commons.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 管理后台 - API 错误日志分页 Request VO
 */
@Data
public class ErrorLogPageReqVO extends PageParam {

    /**
     * 用户编号
     */
    private Long userId;

    /**
     * 用户类型
     */
    private Integer userType;

    /**
     * 应用名
     */
    private String applicationName;

    /**
     * 请求地址
     */
    private String requestUrl;

    /**
     * 异常发生时间
     */
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] exceptionTime;

    /**
     * 处理状态
     */
    private Integer processStatus;

}
