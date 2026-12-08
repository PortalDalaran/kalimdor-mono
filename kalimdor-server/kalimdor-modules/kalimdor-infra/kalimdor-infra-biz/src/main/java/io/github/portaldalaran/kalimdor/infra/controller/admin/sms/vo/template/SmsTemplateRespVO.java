package io.github.portaldalaran.kalimdor.infra.controller.admin.sms.vo.template;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.github.portaldalaran.kalimdor.framework.fio.excel.annotation.DictFormat;
import io.github.portaldalaran.kalimdor.framework.fio.excel.convert.DictConvert;
import io.github.portaldalaran.kalimdor.infra.constants.DictTypeConstants;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理后台-短信模板ResponseVO
 *
 * @author aohee@163.com
 */
@Data
@ExcelIgnoreUnannotated
public class SmsTemplateRespVO {

    /**
     * 编号
     *
     * @apiNote 必填
     */
    @ExcelProperty("编号")
    private Long id;

    /**
     * 短信类型
     *
     * @apiNote 必填, 参见SmsTemplateTypeEnum枚举类
     */
    @ExcelProperty(value = "短信签名", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.SMS_TEMPLATE_TYPE)
    private Integer type;

    /**
     * 开启状态
     *
     * @apiNote 必填, 参见CommonStatusEnum枚举类
     */
    @ExcelProperty(value = "开启状态", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.COMMON_STATUS)
    private Integer status;

    /**
     * 模板编码
     *
     * @apiNote 必填
     */
    @ExcelProperty("模板编码")
    private String code;

    /**
     * 模板名称
     *
     * @apiNote 必填
     */
    @ExcelProperty("模板名称")
    private String name;

    /**
     * 模板内容
     *
     * @apiNote 必填
     */
    @ExcelProperty("模板内容")
    private String content;

    /**
     * 参数数组
     */
    private List<String> params;

    /**
     * 备注
     */
    @ExcelProperty("备注")
    private String remark;

    /**
     * 短信API的模板编号
     *
     * @apiNote 必填
     */
    @ExcelProperty("短信 API 的模板编号")
    private String apiTemplateId;

    /**
     * 短信渠道编号
     *
     * @apiNote 必填
     */
    @ExcelProperty("短信渠道编号")
    private Long channelId;

    /**
     * 短信渠道编码
     *
     * @apiNote 必填
     */
    @ExcelProperty(value = "短信渠道编码", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.SMS_CHANNEL_CODE)
    private String channelCode;

    /**
     * 创建时间
     *
     * @apiNote 必填
     */
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;
}
