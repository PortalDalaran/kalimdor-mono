package io.github.portaldalaran.kalimdor.system.controller.admin.mail.vo.template;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static io.github.portaldalaran.kalimdor.framework.commons.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 管理后台-邮件模版分页RequestVO
 *
 * @author aohee@163.com
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class MailTemplatePageReqVO extends PageParam {

    /**
     * 状态
     *
     * @apiNote 参见CommonStatusEnum枚举
     */
    private Integer status;

    /**
     * 标识
     *
     * @apiNote 模糊匹配
     */
    private String code;

    /**
     * 名称
     *
     * @apiNote 模糊匹配
     */
    private String name;

    /**
     * 账号编号
     */
    private Long accountId;

    /**
     * 创建时间
     */
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;
}
