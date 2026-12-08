package io.github.portaldalaran.kalimdor.system.controller.admin.mail.vo.template;

import lombok.Data;

/**
 * 管理后台-邮件模版精简ResponseVO
 *
 * @author aohee@163.com
 */
@Data
public class MailTemplateSimpleRespVO {

    /**
     * 模版编号
     *
     * @apiNote 必填
     */
    private Long id;

    /**
     * 模版名字
     *
     * @apiNote 必填
     */
    private String name;
}
