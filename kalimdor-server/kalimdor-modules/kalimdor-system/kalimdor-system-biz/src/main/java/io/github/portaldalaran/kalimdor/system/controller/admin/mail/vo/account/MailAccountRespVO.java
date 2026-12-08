package io.github.portaldalaran.kalimdor.system.controller.admin.mail.vo.account;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理后台-邮箱账号ResponseVO
 *
 * @author aohee@163.com
 */
@Data
public class MailAccountRespVO {

    /**
     * 编号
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

    /**
     * 用户名
     *
     * @apiNote 必填
     */
    private String username;

    /**
     * 密码
     *
     * @apiNote 必填
     */
    private String password;

    /**
     * SMTP服务器域名
     *
     * @apiNote 必填
     */
    private String host;

    /**
     * SMTP服务器端口
     *
     * @apiNote 必填
     */
    private Integer port;

    /**
     * 是否开启ssl
     *
     * @apiNote 必填
     */
    private Boolean sslEnable;

    /**
     * 是否开启starttls
     *
     * @apiNote 必填
     */
    private Boolean starttlsEnable;

    /**
     * 创建时间
     *
     * @apiNote 必填
     */
    private LocalDateTime createTime;
}
