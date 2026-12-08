package io.github.portaldalaran.kalimdor.system.service.mail;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.mail.vo.log.MailLogPageReqVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.mail.MailAccountDO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.mail.MailLogDO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.mail.MailTemplateDO;
import io.github.portaldalaran.kalimdor.system.dal.mysql.mail.MailLogMapper;
import io.github.portaldalaran.kalimdor.system.enums.mail.MailSendStatusEnum;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static org.apache.commons.lang3.exception.ExceptionUtils.getRootCauseMessage;

/**
 * 邮件日志 Service 实现类
 *
 * @author wangjingyi
 * @since 2022-03-21
 */
@Service
@Validated
public class MailLogServiceImpl implements MailLogService {

    @Resource
    private MailLogMapper mailLogMapper;

    @Override
    public PageResult<MailLogDO> getMailLogPage(MailLogPageReqVO pageVO) {
        return mailLogMapper.selectPage(pageVO);
    }

    @Override
    public MailLogDO getMailLog(Long id) {
        return mailLogMapper.selectById(id);
    }

    @Override
    public Long createMailLog(Long userId, Integer userType,
                              List<String> toMails, List<String> ccMails, List<String> bccMails,
                              MailAccountDO account, MailTemplateDO template,
                              String templateContent, Map<String, Object> templateParams, Boolean isSend) {
        MailLogDO.MailLogDOBuilder logBuilder = MailLogDO.builder();
        // 根据是否要发送，设置状态
        logBuilder.sendStatus(Objects.equals(isSend, true) ? MailSendStatusEnum.INIT.getCode()
                        : MailSendStatusEnum.IGNORE.getCode())
                // 用户信息
                .userId(userId).userType(userType)
                .toMails(toMails).ccMails(ccMails).bccMails(bccMails)
                .accountId(account.getId()).fromMail(account.getMail())
                // 模板相关字段
                .templateId(template.getId()).templateCode(template.getCode()).templateNickname(template.getNickname())
                .templateTitle(template.getTitle()).templateContent(templateContent).templateParams(templateParams);

        // 插入数据库
        MailLogDO logDO = logBuilder.build();
        mailLogMapper.insert(logDO);
        return logDO.getId();
    }

    @Override
    public void updateMailSendResult(Long logId, String messageId, Exception exception) {
        // 1. 成功
        if (exception == null) {
            mailLogMapper.updateById(new MailLogDO().setId(logId).setSendTime(LocalDateTime.now())
                    .setSendStatus(MailSendStatusEnum.SUCCESS.getCode()).setSendMessageId(messageId));
            return;
        }
        // 2. 失败
        mailLogMapper.updateById(new MailLogDO().setId(logId).setSendTime(LocalDateTime.now())
                .setSendStatus(MailSendStatusEnum.FAILURE.getCode()).setSendException(getRootCauseMessage(exception)));


    }

}
