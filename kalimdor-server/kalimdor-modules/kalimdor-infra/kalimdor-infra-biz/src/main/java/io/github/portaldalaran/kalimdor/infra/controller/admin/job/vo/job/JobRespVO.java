package io.github.portaldalaran.kalimdor.infra.controller.admin.job.vo.job;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.github.portaldalaran.kalimdor.framework.fio.excel.annotation.DictFormat;
import io.github.portaldalaran.kalimdor.framework.fio.excel.convert.DictConvert;
import io.github.portaldalaran.kalimdor.infra.constants.DictTypeConstants;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理后台 - 定时任务创建/修改 Request VO
 */
@Data
@ExcelIgnoreUnannotated
public class JobRespVO {

    /**
     * 任务编号
     */
    @ExcelProperty("任务编号")
    private Long id;
    /**
     * 任务名称
     */
    @ExcelProperty("任务名称")
    private String name;

    /**
     * 任务状态
     */
    @ExcelProperty(value = "任务状态", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.JOB_STATUS)
    private Integer status;
    /**
     * 处理器的名字
     */
    @ExcelProperty("处理器的名字")
    private String handlerName;
    /**
     * 处理器的参数
     */
    @ExcelProperty("处理器的参数")
    private String handlerParam;
    /**
     * CRON 表达式
     */
    @ExcelProperty("CRON 表达式")
    private String cronExpression;
    /**
     * 重试次数
     */
    @ExcelProperty("重试次数")
    @NotNull(message = "重试次数不能为空")
    private Integer retryCount;
    /**
     * 重试间隔
     */
    @ExcelProperty("重试间隔")
    @NotNull(message = "重试间隔不能为空")
    private Integer retryInterval;
    /**
     * 监控超时时间
     */
    @ExcelProperty("监控超时时间")
    private Integer monitorTimeout;
    /**
     * 创建时间
     */
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}
