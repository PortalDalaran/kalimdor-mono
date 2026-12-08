package io.github.portaldalaran.kalimdor.system.controller.admin.mail.vo.log;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static io.github.portaldalaran.kalimdor.framework.commons.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;


/**
 * 管理后台-邮箱日志分页RequestVO
 *
 * @author aohee@163.com
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class MailLogPageReqVO extends PageParam {

    /**
     * 用户编号
     */
    private Long userId;

    /**
     * 用户类型
     *
     * @apiNote 参见UserTypeEnum枚举
     */
    private Integer userType;

    /**
     * 接收邮箱地址
     *
     * @apiNote 模糊匹配
     */
    private String toMail;

    /**
     * 邮箱账号编号
     */
    private Long accountId;

    /**
     * 模板编号
     */
    private Long templateId;

    /**
     * 发送状态
     *
     * @apiNote 参见MailSendStatusEnum枚举
     */
    private Integer sendStatus;

    /**
     * 发送时间
     */
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] sendTime;
}
