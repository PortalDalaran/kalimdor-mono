package io.github.portaldalaran.kalimdor.system.controller.admin.logger.vo;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static io.github.portaldalaran.kalimdor.framework.commons.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;


/**
 * 管理后台-操作日志分页列表RequestVO
 *
 * @author aohee@163.com
 */
@Data
public class OperateLogPageReqVO extends PageParam {

    /**
     * 用户编号
     */
    private Long userId;

    /**
     * 操作模块业务编号
     */
    private Long bizId;

    /**
     * 操作模块
     *
     * @apiNote 模拟匹配
     */
    private String type;

    /**
     * 操作名
     *
     * @apiNote 模拟匹配
     */
    private String subType;

    /**
     * 操作明细
     *
     * @apiNote 模拟匹配
     */
    private String action;

    /**
     * 开始时间
     */
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;
}
