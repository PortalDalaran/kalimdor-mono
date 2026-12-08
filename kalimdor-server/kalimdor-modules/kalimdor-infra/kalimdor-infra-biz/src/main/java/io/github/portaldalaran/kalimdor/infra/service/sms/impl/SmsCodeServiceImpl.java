package io.github.portaldalaran.kalimdor.infra.service.sms.impl;


import io.github.portaldalaran.kalimdor.framework.sms.config.SmsCodeProperties;
import io.github.portaldalaran.kalimdor.infra.api.sms.dto.code.SmsCodeSendReqDTO;
import io.github.portaldalaran.kalimdor.infra.api.sms.dto.code.SmsCodeUseReqDTO;
import io.github.portaldalaran.kalimdor.infra.api.sms.dto.code.SmsCodeValidateReqDTO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.sms.SmsCodeDO;
import io.github.portaldalaran.kalimdor.infra.dal.mysql.sms.SmsCodeMapper;
import io.github.portaldalaran.kalimdor.infra.dal.redis.SmsCodeRedisDAO;
import io.github.portaldalaran.kalimdor.infra.enums.sms.SmsSceneEnum;
import io.github.portaldalaran.kalimdor.infra.service.sms.SmsCodeService;
import io.github.portaldalaran.kalimdor.infra.service.sms.SmsSendService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.validation.annotation.Validated;

import java.text.MessageFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static io.github.portaldalaran.kalimdor.framework.commons.date.DateUtils.isToday;
import static io.github.portaldalaran.kalimdor.framework.core.utils.ServiceExceptionUtils.exception;
import static io.github.portaldalaran.kalimdor.infra.constants.ErrorCodeConstants.*;

/**
 * 短信验证码 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class SmsCodeServiceImpl implements SmsCodeService {

    /** 取不到客户端 IP 时的 Redis 计数桶，避免完全不限流 */
    private static final String UNKNOWN_IP_BUCKET = "unknown";

    @Resource
    private SmsCodeProperties smsCodeProperties;

    @Resource
    private SmsCodeMapper smsCodeMapper;

    @Resource
    private SmsSendService smsSendService;

    @Resource
    private SmsCodeRedisDAO smsCodeRedisDAO;

    @Override
    public void sendSmsCode(SmsCodeSendReqDTO reqDTO) {
        SmsSceneEnum sceneEnum = SmsSceneEnum.valueOf(reqDTO.getScene());
        Assert.notNull(sceneEnum, MessageFormat.format("验证码场景({0}) 查找不到配置", reqDTO.getScene()));
        // 创建验证码
        String code = createSmsCode(reqDTO.getMobile(), reqDTO.getScene(), reqDTO.getCreateIp());
        // 发送验证码
        Map<String, Object> templateParams = new HashMap<>();
        templateParams.put("code", code);
        smsSendService.sendSingleSms(reqDTO.getMobile(), null, null,
                sceneEnum.getTemplateCode(), templateParams);
    }

    private String createSmsCode(String mobile, Integer scene, String ip) {
        // 校验是否可以发送验证码，不用筛选场景
        SmsCodeDO lastSmsCode = smsCodeMapper.selectLastByMobile(mobile, null, null);
        if (lastSmsCode != null) {

            if (Duration.between(lastSmsCode.getCreateTime(), LocalDateTime.now()).toMillis()
                    < smsCodeProperties.getSendFrequency().toMillis()) {
                throw exception(SMS_CODE_SEND_TOO_FAST);
            }
            // 必须是今天，才能计算超过当天的上限
            if (isToday(lastSmsCode.getCreateTime()) &&
                    lastSmsCode.getTodayIndex() >= smsCodeProperties.getSendMaximumQuantityPerDay()) { // 超过当天发送的上限。
                throw exception(SMS_CODE_EXCEED_SEND_MAXIMUM_QUANTITY_PER_DAY);
            }
        }
        // IP 限额与该手机号是否发过码无关，拦换号刷码
        checkIpSendLimit(ip);

        // 创建验证码记录
        String code = String.format("%0" + smsCodeProperties.getEndCode().toString().length() + "d",
                RandomUtils.insecure().randomInt(smsCodeProperties.getBeginCode(), smsCodeProperties.getEndCode() + 1));
        SmsCodeDO newSmsCode = SmsCodeDO.builder().mobile(mobile).code(code).scene(scene)
                .todayIndex(lastSmsCode != null && isToday(lastSmsCode.getCreateTime()) ? lastSmsCode.getTodayIndex() + 1 : 1)
                .createIp(ip).used(false).build();
        smsCodeMapper.insert(newSmsCode);
        return code;
    }

    /**
     * 按 IP 检查并占用 Redis 小时/日额度。配置 {@code <= 0} 时跳过对应窗口。
     *
     * @param ip 请求 IP，空则计入 {@link #UNKNOWN_IP_BUCKET}
     */
    private void checkIpSendLimit(String ip) {
        String bucket = StringUtils.isBlank(ip) ? UNKNOWN_IP_BUCKET : ip.trim();
        Integer hourLimit = smsCodeProperties.getSendMaximumQuantityPerHourPerIp();
        if (hourLimit != null && hourLimit > 0) {
            Long hourCount = smsCodeRedisDAO.incrementHourCount(bucket);
            if (hourCount == null || hourCount > hourLimit) {
                log.warn("[checkIpSendLimit][IP 小时限额 ip({}) count({}) limit({})]", bucket, hourCount, hourLimit);
                throw exception(SMS_CODE_EXCEED_SEND_MAXIMUM_QUANTITY_PER_HOUR_PER_IP);
            }
        }
        Integer dayLimit = smsCodeProperties.getSendMaximumQuantityPerDayPerIp();
        if (dayLimit != null && dayLimit > 0) {
            Long dayCount = smsCodeRedisDAO.incrementDayCount(bucket);
            if (dayCount == null || dayCount > dayLimit) {
                log.warn("[checkIpSendLimit][IP 日限额 ip({}) count({}) limit({})]", bucket, dayCount, dayLimit);
                throw exception(SMS_CODE_EXCEED_SEND_MAXIMUM_QUANTITY_PER_DAY_PER_IP);
            }
        }
    }

    @Override
    public void useSmsCode(SmsCodeUseReqDTO reqDTO) {
        // 检测验证码是否有效
        SmsCodeDO lastSmsCode = validateSmsCode0(reqDTO.getMobile(), reqDTO.getCode(), reqDTO.getScene());
        // 使用验证码
        smsCodeMapper.updateById(SmsCodeDO.builder().id(lastSmsCode.getId())
                .used(true).usedTime(LocalDateTime.now()).usedIp(reqDTO.getUsedIp()).build());
    }

    @Override
    public void validateSmsCode(SmsCodeValidateReqDTO reqDTO) {
        validateSmsCode0(reqDTO.getMobile(), reqDTO.getCode(), reqDTO.getScene());
    }

    private SmsCodeDO validateSmsCode0(String mobile, String code, Integer scene) {
        // 校验验证码
        SmsCodeDO lastSmsCode = smsCodeMapper.selectLastByMobile(mobile, code, scene);
        // 若验证码不存在，抛出异常
        if (lastSmsCode == null) {
            throw exception(SMS_CODE_NOT_FOUND);
        }
        // 超过时间
        if (Duration.between(lastSmsCode.getCreateTime(), LocalDateTime.now()).toMillis()
                >= smsCodeProperties.getExpireTimes().toMillis()) { // 验证码已过期
            throw exception(SMS_CODE_EXPIRED);
        }
        // 判断验证码是否已被使用
        if (Boolean.TRUE.equals(lastSmsCode.getUsed())) {
            throw exception(SMS_CODE_USED);
        }
        return lastSmsCode;
    }

}
