package io.github.portaldalaran.kalimdor.system.controller.admin.mail.vo.account;

import lombok.Data;

/**
 * 管理后台-邮箱账号精简ResponseVO
 *
 * @author aohee@163.com
 */
@Data
public class MailAccountSimpleRespVO {

    /**
     * 邮箱编号
     *
     * @apiNote 必填
     */
    private Long id;

    /**
     * 邮箱
     *
     * @apiNote 必填
     */
    private String mail;
}
