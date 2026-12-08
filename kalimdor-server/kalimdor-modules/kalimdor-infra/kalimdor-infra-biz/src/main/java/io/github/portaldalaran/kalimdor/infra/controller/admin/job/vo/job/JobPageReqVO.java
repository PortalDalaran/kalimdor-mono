package io.github.portaldalaran.kalimdor.infra.controller.admin.job.vo.job;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.infra.enums.job.JobStatusEnum;
import lombok.Data;


/**
 * 管理后台 - 定时任务分页 Request VO
 */
@Data
public class JobPageReqVO extends PageParam {

    /**
     * 任务名称，模糊匹配
     */
    private String name;

    /**
     * 任务状态参见 {@link JobStatusEnum} 枚举
     */
    private Integer status;

    /**
     * 处理器的名字，模糊匹配
     */
    private String handlerName;

}
