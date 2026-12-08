package io.github.portaldalaran.kalimdor.system.controller.admin.mail.vo.account;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 管理后台-邮箱账号分页RequestVO
 *
 * @author aohee@163.com
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class MailAccountPageReqVO extends PageParam {

    /**
     * 邮箱
     *
     * @apiNote 必填
     */
    private String mail;

    /**
     * 用户名
     *
     * @apiNote 必填
     */
    private String username;
}
