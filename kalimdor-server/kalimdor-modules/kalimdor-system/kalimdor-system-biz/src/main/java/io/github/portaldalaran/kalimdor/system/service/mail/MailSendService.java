package io.github.portaldalaran.kalimdor.system.service.mail;

import io.github.portaldalaran.kalimdor.framework.core.enums.UserTypeEnum;
import io.github.portaldalaran.kalimdor.system.mq.message.mail.MailSendMessage;

import java.util.List;
import java.util.Map;

/**
 * 邮件发送 Service 接口
 *
 * @author wangjingyi
 * @since 2022-03-21
 */
public interface MailSendService {

    /**
     * 发送单条邮件给管理后台的用户
     *
     * @param userId         用户编码
     * @param toMails        收件邮箱
     * @param ccMails        抄送邮箱
     * @param bccMails       密送邮箱
     * @param templateCode   邮件模版编码
     * @param templateParams 邮件模版参数
     * @return 发送日志编号
     */
    default Long sendSingleMailToAdmin(Long userId,
                                       List<String> toMails, List<String> ccMails, List<String> bccMails,
                                       String templateCode, Map<String, Object> templateParams) {
        return sendSingleMail(toMails, ccMails, bccMails, userId, UserTypeEnum.ADMIN.getCode(),
                templateCode, templateParams);
    }

    /**
     * 发送单条邮件给用户 APP 的用户
     *
     * @param userId         用户编码
     * @param toMails        收件邮箱
     * @param ccMails        抄送邮箱
     * @param bccMails       密送邮箱
     * @param templateCode   邮件模版编码
     * @param templateParams 邮件模版参数
     * @return 发送日志编号
     */
    default Long sendSingleMailToMember(Long userId,
                                        List<String> toMails, List<String> ccMails, List<String> bccMails,
                                        String templateCode, Map<String, Object> templateParams) {
        return sendSingleMail(toMails, ccMails, bccMails, userId, UserTypeEnum.MEMBER.getCode(),
                templateCode, templateParams);
    }

    /**
     * 发送单条邮件
     *
     * @param toMails        收件邮箱
     * @param ccMails        抄送邮箱
     * @param bccMails       密送邮箱
     * @param userId         用户编号
     * @param userType       用户类型
     * @param templateCode   邮件模版编码
     * @param templateParams 邮件模版参数
     * @return 发送日志编号
     */
    Long sendSingleMail(List<String> toMails, List<String> ccMails, List<String> bccMails,
                        Long userId, Integer userType,
                        String templateCode, Map<String, Object> templateParams);

    /**
     * 执行真正的邮件发送
     * 注意，该方法仅仅提供给 MQ Consumer 使用
     *
     * @param message 邮件
     */
    void doSendMail(MailSendMessage message);

}
