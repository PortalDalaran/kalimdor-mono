package io.github.portaldalaran.kalimdor.infra.controller.admin.sms.vo.log;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static io.github.portaldalaran.kalimdor.framework.commons.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 管理后台-短信日志分页RequestVO
 *
 * @author aohee@163.com
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class SmsLogPageReqVO extends PageParam {

    /**
     * 短信渠道编号
     */
    private Long channelId;

    /**
     * 模板编号
     */
    private Long templateId;

    /**
     * 手机号
     */
    private String mobile;

    /**
     * 发送状态
     *
     * @apiNote 参见SmsSendStatusEnum枚举类
     */
    private Integer sendStatus;

    /**
     * 发送时间
     */
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] sendTime;

    /**
     * 接收状态
     *
     * @apiNote 参见SmsReceiveStatusEnum枚举类
     */
    private Integer receiveStatus;

    /**
     * 接收时间
     */
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] receiveTime;
}
