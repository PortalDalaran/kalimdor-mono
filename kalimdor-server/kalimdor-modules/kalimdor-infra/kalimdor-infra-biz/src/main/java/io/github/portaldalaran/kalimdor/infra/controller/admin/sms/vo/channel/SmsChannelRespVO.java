package io.github.portaldalaran.kalimdor.infra.controller.admin.sms.vo.channel;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

import java.time.LocalDateTime;

/**
 * 管理后台-短信渠道ResponseVO
 *
 * @author aohee@163.com
 */
@Data
public class SmsChannelRespVO {

    /**
     * 编号
     *
     * @apiNote 必填
     */
    private Long id;

    /**
     * 短信签名
     *
     * @apiNote 必填
     */
    @NotNull(message = "短信签名不能为空")
    private String signature;

    /**
     * 渠道编码
     *
     * @apiNote 必填, 参见SmsChannelEnum枚举类
     */
    private String code;

    /**
     * 启用状态
     *
     * @apiNote 必填
     */
    @NotNull(message = "启用状态不能为空")
    private Integer status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 短信API的账号
     *
     * @apiNote 必填
     */
    @NotNull(message = "短信 API 的账号不能为空")
    private String apiKey;

    /**
     * 短信API的密钥
     */
    private String apiSecret;

    /**
     * 短信发送回调URL
     */
    @URL(message = "回调 URL 格式不正确")
    private String callbackUrl;

    /**
     * 创建时间
     *
     * @apiNote 必填
     */
    private LocalDateTime createTime;
}
