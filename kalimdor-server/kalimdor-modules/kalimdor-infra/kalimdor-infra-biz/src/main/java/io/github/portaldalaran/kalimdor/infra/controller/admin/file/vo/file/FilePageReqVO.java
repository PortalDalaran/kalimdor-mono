package io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static io.github.portaldalaran.kalimdor.framework.commons.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 管理后台 - 文件分页 Request VO
 */
@Data
public class FilePageReqVO extends PageParam {

    /**
     * 文件路径，模糊匹配
     */
    private String path;

    /**
     * 文件类型，模糊匹配
     */
    private String type;

    /**
     * 创建时间
     */
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
