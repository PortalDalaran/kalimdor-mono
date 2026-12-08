package io.github.portaldalaran.kalimdor.framework.sms.core.client.impl;


import io.github.portaldalaran.kalimdor.framework.commons.http.HttpClient5Utils;
import io.github.portaldalaran.kalimdor.framework.commons.json.JsonUtils;
import io.github.portaldalaran.kalimdor.framework.commons.utils.UUIDUtils;
import io.github.portaldalaran.kalimdor.framework.core.pojo.KeyValue;
import io.github.portaldalaran.kalimdor.framework.core.utils.KeyValueUtils;
import io.github.portaldalaran.kalimdor.framework.crypt.utils.HMacUtils;
import io.github.portaldalaran.kalimdor.framework.sms.core.client.dto.SmsReceiveRespDTO;
import io.github.portaldalaran.kalimdor.framework.sms.core.client.dto.SmsSendRespDTO;
import io.github.portaldalaran.kalimdor.framework.sms.core.client.dto.SmsTemplateRespDTO;
import io.github.portaldalaran.kalimdor.framework.sms.core.enums.SmsTemplateAuditStatusEnum;
import io.github.portaldalaran.kalimdor.framework.sms.core.property.SmsChannelProperties;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.Assert;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 基于钉钉 WebHook 实现的调试的短信客户端实现类
 * <p>
 * 考虑到省钱，我们使用钉钉 WebHook 模拟发送短信，方便调试。
 *
 * @author 芋道源码
 */
public class DebugDingTalkSmsClient extends AbstractSmsClient {

    public DebugDingTalkSmsClient(SmsChannelProperties properties) {
        super(properties);
        Assert.isTrue(StringUtils.isNotBlank(properties.getApiKey()), "apiKey 不能为空");
        Assert.isTrue(StringUtils.isNotBlank(properties.getApiSecret()), "apiSecret 不能为空");
    }

    @Override
    public SmsSendRespDTO sendSms(Long sendLogId, String mobile,
                                  String apiTemplateId, List<KeyValue<String, Object>> templateParams) throws Throwable {
        // 构建请求
        String url = buildUrl("robot/send");
        Map<String, Object> params = new HashMap<>();
        params.put("msgtype", "text");

        String content = String.format("【模拟短信】\n手机号：%s\n短信日志编号：%d\n模板参数：%s",
                mobile, sendLogId, KeyValueUtils.convertMap(templateParams));
        params.put("text", new HashMap<>().put("content", content));
        // 执行请求
        String responseText = HttpClient5Utils.httpPostRequest(url, params);
        // 解析结果
        Map<?, ?> responseObj = JsonUtils.parseObject(responseText, Map.class);
        String errorCode = responseObj.get("errcode").toString();
        return new SmsSendRespDTO().setSuccess(Objects.equals(errorCode, "0")).setSerialNo(UUIDUtils.get())
                .setApiCode(errorCode).setApiMsg(responseObj.get("errorMsg").toString());
    }

    /**
     * 构建请求地址
     * <p>
     * 参见 <a href="https://developers.dingtalk.com/document/app/custom-robot-access/title-nfv-794-g71">文档</a>
     *
     * @param path 请求路径
     * @return 请求地址
     */
    @SuppressWarnings("SameParameterValue")
    private String buildUrl(String path) {
        // 生成 timestamp
        long timestamp = System.currentTimeMillis();
        // 生成 sign
        String secret = properties.getApiSecret();
        String stringToSign = timestamp + "\n" + secret;
        String sign = HMacUtils.signBase64(HMacUtils.HMAC_SHA256, stringToSign, secret);
        // 构建最终 URL
        return String.format("https://oapi.dingtalk.com/%s?access_token=%s&timestamp=%d&sign=%s",
                path, properties.getApiKey(), timestamp, sign);
    }

    @Override
    public List<SmsReceiveRespDTO> parseSmsReceiveStatus(String text) {
        throw new UnsupportedOperationException("模拟短信客户端，暂时无需解析回调");
    }

    @Override
    public SmsTemplateRespDTO getSmsTemplate(String apiTemplateId) {
        return new SmsTemplateRespDTO().setId(apiTemplateId).setContent("")
                .setAuditStatus(SmsTemplateAuditStatusEnum.SUCCESS.getCode()).setAuditReason("");
    }

}
