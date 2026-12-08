package io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.config;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static io.github.portaldalaran.kalimdor.framework.commons.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;


/**
 * 管理后台 - 文件配置分页 Request VO
 */
@Data
public class FileConfigPageReqVO extends PageParam {

    /**
     * 配置名
     */
    private String name;
    /**
     * 存储器
     */
    private Integer storage;

    /**
     * 创建时间
     */
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}