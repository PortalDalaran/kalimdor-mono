package io.github.portaldalaran.kalimdor.infra.service.sms.impl;

import com.google.common.annotations.VisibleForTesting;
import io.github.portaldalaran.kalimdor.framework.commons.collection.CollectionUtils;
import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.enums.UserTypeEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.KeyValue;
import io.github.portaldalaran.kalimdor.framework.dp.core.annotation.DataPermission;
import io.github.portaldalaran.kalimdor.framework.sms.core.client.SmsClient;
import io.github.portaldalaran.kalimdor.framework.sms.core.client.dto.SmsReceiveRespDTO;
import io.github.portaldalaran.kalimdor.framework.sms.core.client.dto.SmsSendRespDTO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.sms.SmsChannelDO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.sms.SmsTemplateDO;
import io.github.portaldalaran.kalimdor.infra.mq.message.sms.SmsSendMessage;
import io.github.portaldalaran.kalimdor.infra.mq.producer.sms.SmsProducer;
import io.github.portaldalaran.kalimdor.infra.service.sms.SmsChannelService;
import io.github.portaldalaran.kalimdor.infra.service.sms.SmsLogService;
import io.github.portaldalaran.kalimdor.infra.service.sms.SmsSendService;
import io.github.portaldalaran.kalimdor.infra.service.sms.SmsTemplateService;
import io.github.portaldalaran.kalimdor.system.api.user.AdminUserApi;
import io.github.portaldalaran.kalimdor.system.api.user.dto.AdminUserRespDTO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.text.MessageFormat;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static io.github.portaldalaran.kalimdor.framework.core.utils.ServiceExceptionUtils.exception;
import static io.github.portaldalaran.kalimdor.infra.constants.ErrorCodeConstants.*;

/**
 * 短信发送 Service 发送的实现
 *
 * @author 芋道源码
 */
@Service
@Slf4j
public class SmsSendServiceImpl implements SmsSendService {

    @Resource
    private AdminUserApi adminUserApi;
    @Resource
    private SmsChannelService smsChannelService;
    @Resource
    private SmsTemplateService smsTemplateService;
    @Resource
    private SmsLogService smsLogService;

    @Resource
    private SmsProducer smsProducer;

    @Override
    @DataPermission(enable = false) // 发送短信时，无需考虑数据权限
    public Long sendSingleSmsToAdmin(String mobile, Long userId, String templateCode, Map<String, Object> templateParams) {
        // 如果 mobile 为空，则加载用户编号对应的手机号（通过 API，避免依赖 system-biz Service）
        if (StringUtils.isBlank(mobile) && userId != null) {
            AdminUserRespDTO user = adminUserApi.getUser(userId);
            if (user != null) {
                mobile = user.getMobile();
            }
        }
        // 执行发送
        return sendSingleSms(mobile, userId, UserTypeEnum.ADMIN.getCode(), templateCode, templateParams);
    }

    @Override
    public Long sendSingleSms(String mobile, Long userId, Integer userType,
                              String templateCode, Map<String, Object> templateParams) {
        // 校验短信模板是否合法
        SmsTemplateDO template = validateSmsTemplate(templateCode);
        // 校验短信渠道是否合法
        SmsChannelDO smsChannel = validateSmsChannel(template.getChannelId());

        // 校验手机号码是否存在
        mobile = validateMobile(mobile);
        // 构建有序的模板参数。为什么放在这个位置，是提前保证模板参数的正确性，而不是到了插入发送日志
        List<KeyValue<String, Object>> newTemplateParams = buildTemplateParams(template, templateParams);

        // 创建发送日志。如果模板被禁用，则不发送短信，只记录日志
        Boolean isSend = CommonStatusEnum.ENABLE.getCode().equals(template.getStatus())
                && CommonStatusEnum.ENABLE.getCode().equals(smsChannel.getStatus());
        String content = smsTemplateService.formatSmsTemplateContent(template.getContent(), templateParams);
        Long sendLogId = smsLogService.createSmsLog(mobile, userId, userType, isSend, template, content, templateParams);

        // 发送 MQ 消息，异步执行发送短信
        if (isSend) {
            smsProducer.sendSmsSendMessage(sendLogId, mobile, template.getChannelId(),
                    template.getApiTemplateId(), newTemplateParams);
        }
        return sendLogId;
    }

    @VisibleForTesting
    SmsChannelDO validateSmsChannel(Long channelId) {
        // 获得短信模板。考虑到效率，从缓存中获取
        SmsChannelDO channelDO = smsChannelService.getSmsChannel(channelId);
        // 短信模板不存在
        if (channelDO == null) {
            throw exception(SMS_CHANNEL_NOT_EXISTS);
        }
        return channelDO;
    }

    @VisibleForTesting
    SmsTemplateDO validateSmsTemplate(String templateCode) {
        // 获得短信模板。考虑到效率，从缓存中获取
        SmsTemplateDO template = smsTemplateService.getSmsTemplateByCodeFromCache(templateCode);
        // 短信模板不存在
        if (template == null) {
            throw exception(SMS_SEND_TEMPLATE_NOT_EXISTS);
        }
        return template;
    }

    /**
     * 将参数模板，处理成有序的 KeyValue 数组
     * <p>
     * 原因是，部分短信平台并不是使用 key 作为参数，而是数组下标，例如说 <a href="https://cloud.tencent.com/document/product/382/39023">腾讯云</a>
     *
     * @param template       短信模板
     * @param templateParams 原始参数
     * @return 处理后的参数
     */
    @VisibleForTesting
    List<KeyValue<String, Object>> buildTemplateParams(SmsTemplateDO template, Map<String, Object> templateParams) {
        return template.getParams().stream().map(key -> {
            Object value = templateParams.get(key);
            if (value == null) {
                throw exception(SMS_SEND_MOBILE_TEMPLATE_PARAM_MISS, key);
            }
            return new KeyValue<>(key, value);
        }).collect(Collectors.toList());
    }

    @VisibleForTesting
    public String validateMobile(String mobile) {
        if (StringUtils.isBlank(mobile)) {
            throw exception(SMS_SEND_MOBILE_NOT_EXISTS);
        }
        return mobile;
    }

    @Override
    public void doSendSms(SmsSendMessage message) {
        // 获得渠道对应的 SmsClient 客户端
        SmsClient smsClient = smsChannelService.getSmsClient(message.getChannelId());
        Assert.notNull(smsClient, MessageFormat.format("短信客户端({0}) 不存在", message.getChannelId()));
        // 发送短信
        try {
            SmsSendRespDTO sendResponse = smsClient.sendSms(message.getLogId(), message.getMobile(),
                    message.getApiTemplateId(), message.getTemplateParams());
            smsLogService.updateSmsSendResult(message.getLogId(), sendResponse.getSuccess(),
                    sendResponse.getApiCode(), sendResponse.getApiMsg(),
                    sendResponse.getApiRequestId(), sendResponse.getSerialNo());
        } catch (Throwable ex) {
            log.error("[doSendSms][发送短信异常，日志编号({})]", message.getLogId(), ex);

            smsLogService.updateSmsSendResult(message.getLogId(), false,
                    "EXCEPTION", ExceptionUtils.getRootCauseMessage(ex), null, null);
        }
    }

    @Override
    public void receiveSmsStatus(String channelCode, String text) throws Throwable {
        // 获得渠道对应的 SmsClient 客户端
        SmsClient smsClient = smsChannelService.getSmsClient(channelCode);
        Assert.notNull(smsClient, MessageFormat.format("短信客户端({0}) 不存在", channelCode));
        // 解析内容
        List<SmsReceiveRespDTO> receiveResults = smsClient.parseSmsReceiveStatus(text);
        if (CollectionUtils.isEmpty(receiveResults)) {
            return;
        }
        // 更新短信日志的接收结果. 因为量一般不大，所以先使用 for 循环更新
        receiveResults.forEach(result -> {
            if (result.getLogId() != null) {
                smsLogService.updateSmsReceiveResult(result.getLogId(), result.getSuccess(),
                        result.getReceiveTime(), result.getErrorCode(), result.getErrorMsg());
                return;
            }
            if (StringUtils.isNotBlank(result.getSerialNo())) {
                smsLogService.updateSmsReceiveResultByApiSerialNo(result.getSerialNo(), result.getSuccess(),
                        result.getReceiveTime(), result.getErrorCode(), result.getErrorMsg());
            }
        });
    }

}
