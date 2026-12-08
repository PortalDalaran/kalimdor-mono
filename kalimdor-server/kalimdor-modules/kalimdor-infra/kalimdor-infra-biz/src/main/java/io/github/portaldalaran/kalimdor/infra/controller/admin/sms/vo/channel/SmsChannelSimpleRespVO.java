package io.github.portaldalaran.kalimdor.infra.controller.admin.sms.vo.channel;

import lombok.Data;

/**
 * 管理后台-短信渠道精简ResponseVO
 *
 * @author aohee@163.com
 */
@Data
public class SmsChannelSimpleRespVO {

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
    private String signature;

    /**
     * 渠道编码
     *
     * @apiNote 必填, 参见SmsChannelEnum枚举类
     */
    private String code;
}
