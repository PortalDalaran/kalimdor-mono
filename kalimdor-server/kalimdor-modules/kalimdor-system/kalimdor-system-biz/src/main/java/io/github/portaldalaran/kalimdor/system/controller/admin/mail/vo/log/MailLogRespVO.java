package io.github.portaldalaran.kalimdor.system.controller.admin.mail.vo.log;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 管理后台-邮件日志ResponseVO
 *
 * @author aohee@163.com
 */
@Data
public class MailLogRespVO {

    /**
     * 编号
     *
     * @apiNote 必填
     */
    private Long id;

    /**
     * 用户编号
     */
    private Long userId;

    /**
     * 用户类型
     *
     * @apiNote 参见UserTypeEnum枚举
     */
    private Byte userType;

    /**
     * 接收邮箱
     */
    private List<String> toMails;

    /**
     * 抄送邮箱
     */
    private List<String> ccMails;

    /**
     * 密送邮箱
     */
    private List<String> bccMails;

    /**
     * 邮箱账号编号
     *
     * @apiNote 必填
     */
    private Long accountId;

    /**
     * 发送邮箱地址
     *
     * @apiNote 必填
     */
    private String fromMail;

    /**
     * 模板编号
     *
     * @apiNote 必填
     */
    private Long templateId;

    /**
     * 模板编码
     *
     * @apiNote 必填
     */
    private String templateCode;

    /**
     * 模版发送人名称
     */
    private String templateNickname;

    /**
     * 邮件标题
     *
     * @apiNote 必填
     */
    private String templateTitle;

    /**
     * 邮件内容
     *
     * @apiNote 必填
     */
    private String templateContent;

    /**
     * 邮件参数
     *
     * @apiNote 必填
     */
    private Map<String, Object> templateParams;

    /**
     * 发送状态
     *
     * @apiNote 必填, 参见MailSendStatusEnum枚举
     */
    private Byte sendStatus;

    /**
     * 发送时间
     */
    private LocalDateTime sendTime;

    /**
     * 发送返回的消息ID
     */
    private String sendMessageId;

    /**
     * 发送异常
     */
    private String sendException;

    /**
     * 创建时间
     *
     * @apiNote 必填
     */
    private LocalDateTime createTime;
}
