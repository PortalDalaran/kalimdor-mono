package io.github.portaldalaran.kalimdor.infra.controller.admin.sms.vo.log;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.github.portaldalaran.kalimdor.framework.fio.excel.annotation.DictFormat;
import io.github.portaldalaran.kalimdor.framework.fio.excel.convert.DictConvert;
import io.github.portaldalaran.kalimdor.framework.fio.excel.convert.JsonConvert;
import io.github.portaldalaran.kalimdor.infra.constants.DictTypeConstants;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 管理后台-短信日志ResponseVO
 *
 * @author aohee@163.com
 */
@Data
@ExcelIgnoreUnannotated
public class SmsLogRespVO {

    /**
     * 编号
     *
     * @apiNote 必填
     */
    @ExcelProperty("编号")
    private Long id;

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
    @ExcelProperty("短信渠道编码")
    private String channelCode;

    /**
     * 模板编号
     *
     * @apiNote 必填
     */
    @ExcelProperty("模板编号")
    private Long templateId;

    /**
     * 模板编码
     *
     * @apiNote 必填
     */
    @ExcelProperty("模板编码")
    private String templateCode;

    /**
     * 短信类型
     *
     * @apiNote 必填
     */
    @ExcelProperty(value = "短信类型", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.SMS_TEMPLATE_TYPE)
    private Integer templateType;

    /**
     * 短信内容
     *
     * @apiNote 必填
     */
    @ExcelProperty("短信内容")
    private String templateContent;

    /**
     * 短信参数
     *
     * @apiNote 必填
     */
    @ExcelProperty(value = "短信参数", converter = JsonConvert.class)
    private Map<String, Object> templateParams;

    /**
     * 短信API的模板编号
     *
     * @apiNote 必填
     */
    @ExcelProperty("短信 API 的模板编号")
    private String apiTemplateId;

    /**
     * 手机号
     *
     * @apiNote 必填
     */
    @ExcelProperty("手机号")
    private String mobile;

    /**
     * 用户编号
     */
    @ExcelProperty("用户编号")
    private Long userId;

    /**
     * 用户类型
     */
    @ExcelProperty(value = "用户类型", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.USER_TYPE)
    private Integer userType;

    /**
     * 发送状态
     *
     * @apiNote 必填, 参见SmsSendStatusEnum枚举类
     */
    @ExcelProperty(value = "发送状态", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.SMS_SEND_STATUS)
    private Integer sendStatus;

    /**
     * 发送时间
     */
    @ExcelProperty("发送时间")
    private LocalDateTime sendTime;

    /**
     * 短信API发送结果的编码
     */
    @ExcelProperty("短信 API 发送结果的编码")
    private String apiSendCode;

    /**
     * 短信API发送失败的提示
     */
    @ExcelProperty("短信 API 发送失败的提示")
    private String apiSendMsg;

    /**
     * 短信API发送返回的唯一请求ID
     */
    @ExcelProperty("短信 API 发送返回的唯一请求 ID")
    private String apiRequestId;

    /**
     * 短信API发送返回的序号
     */
    @ExcelProperty("短信 API 发送返回的序号")
    private String apiSerialNo;

    /**
     * 接收状态
     *
     * @apiNote 必填, 参见SmsReceiveStatusEnum枚举类
     */
    @ExcelProperty(value = "接收状态", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.SMS_RECEIVE_STATUS)
    private Integer receiveStatus;

    /**
     * 接收时间
     */
    @ExcelProperty("接收时间")
    private LocalDateTime receiveTime;

    /**
     * API接收结果的编码
     */
    @ExcelProperty("API 接收结果的编码")
    private String apiReceiveCode;

    /**
     * API接收结果的说明
     */
    @ExcelProperty("API 接收结果的说明")
    private String apiReceiveMsg;

    /**
     * 创建时间
     *
     * @apiNote 必填
     */
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;
}
