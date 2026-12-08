package io.github.portaldalaran.kalimdor.infra.controller.admin.sms.vo.template;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static io.github.portaldalaran.kalimdor.framework.commons.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 管理后台-短信模板分页RequestVO
 *
 * @author aohee@163.com
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class SmsTemplatePageReqVO extends PageParam {

    /**
     * 短信签名
     */
    private Integer type;

    /**
     * 开启状态
     */
    private Integer status;

    /**
     * 模板编码
     *
     * @apiNote 模糊匹配
     */
    private String code;

    /**
     * 模板内容
     *
     * @apiNote 模糊匹配
     */
    private String content;

    /**
     * 短信API的模板编号
     *
     * @apiNote 模糊匹配
     */
    private String apiTemplateId;

    /**
     * 短信渠道编号
     */
    private Long channelId;

    /**
     * 创建时间
     */
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;
}
