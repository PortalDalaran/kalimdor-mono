package io.github.portaldalaran.kalimdor.framework.sms.core.client.impl;


import com.fasterxml.jackson.databind.JsonNode;
import io.github.portaldalaran.kalimdor.framework.commons.http.HttpClient5Utils;
import io.github.portaldalaran.kalimdor.framework.commons.http.HttpContextUtils;
import io.github.portaldalaran.kalimdor.framework.commons.json.JsonUtils;
import io.github.portaldalaran.kalimdor.framework.commons.text.CharSequenceUtils;
import io.github.portaldalaran.kalimdor.framework.core.pojo.KeyValue;
import io.github.portaldalaran.kalimdor.framework.crypt.CryptHelper;
import io.github.portaldalaran.kalimdor.framework.crypt.utils.HMacUtils;
import io.github.portaldalaran.kalimdor.framework.crypt.utils.SHACoder;
import io.github.portaldalaran.kalimdor.framework.sms.core.client.dto.SmsReceiveRespDTO;
import io.github.portaldalaran.kalimdor.framework.sms.core.client.dto.SmsSendRespDTO;
import io.github.portaldalaran.kalimdor.framework.sms.core.client.dto.SmsTemplateRespDTO;
import io.github.portaldalaran.kalimdor.framework.sms.core.enums.SmsTemplateAuditStatusEnum;
import io.github.portaldalaran.kalimdor.framework.sms.core.property.SmsChannelProperties;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.bouncycastle.util.encoders.Hex;
import org.springframework.util.Assert;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static io.github.portaldalaran.kalimdor.framework.commons.collection.CollectionUtils.convertList;

/**
 * 华为短信客户端的实现类
 *
 * @author scholar
 * @since 2024/6/02 11:55
 */
@Slf4j
public class HuaweiSmsClient extends AbstractSmsClient {
    //APP接入地址+接口访问URI
    private static final String URL = "https://smsapi.cn-north-4.myhuaweicloud.com:443/sms/batchSendSms/v1";
    private static final String HOST = "smsapi.cn-north-4.myhuaweicloud.com:443";
    private static final String SIGNED_HEADERS = "content-type;host;x-sdk-date";

    private static final String RESPONSE_CODE_SUCCESS = "000000";

    public HuaweiSmsClient(SmsChannelProperties properties) {
        super(properties);
        Assert.isTrue(StringUtils.isNotBlank(properties.getApiKey()), "apiKey 不能为空");
        Assert.isTrue(StringUtils.isNotBlank(properties.getApiSecret()), "apiSecret 不能为空");
        validateSender(properties);
    }

    /**
     * 参数校验华为云的 sender 通道号
     * 原因是：验华为云发放短信的时候，需要额外的参数 sender
     * 解决方案：考虑到不破坏原有的 apiKey + apiSecret 的结构，所以将 secretId 拼接到 apiKey 字段中，格式为 "secretId sdkAppId"。
     *
     * @param properties 配置
     */
    private static void validateSender(SmsChannelProperties properties) {
        String combineKey = properties.getApiKey();
        Assert.isTrue(StringUtils.isNotBlank(combineKey), "apiKey 不能为空");
        String[] keys = combineKey.trim().split(" ");
        Assert.isTrue(keys.length == 2, "华为云短信 apiKey 配置格式错误，请配置 为[accessKeyId sender]");
    }

    private String getAccessKey() {
        return CharSequenceUtils.subBefore(properties.getApiKey(), " ", true);
    }

    private String getSender() {
        return CharSequenceUtils.subAfter(properties.getApiKey(), " ", true);
    }

    @Override
    public SmsSendRespDTO sendSms(Long sendLogId, String mobile, String apiTemplateId,
                                  List<KeyValue<String, Object>> templateParams) throws Throwable {
        StringBuilder requestBody = new StringBuilder();
        appendToBody(requestBody, "from=", getSender());
        appendToBody(requestBody, "&to=", mobile);
        appendToBody(requestBody, "&templateId=", apiTemplateId);
        appendToBody(requestBody, "&templateParas=", JsonUtils.toJsonString(convertList(templateParams, KeyValue::getValue)));
        appendToBody(requestBody, "&statusCallback=", properties.getCallbackUrl());
        appendToBody(requestBody, "&extend=", String.valueOf(sendLogId));
        JsonNode response = request("/sms/batchSendSms/v1/", "POST", requestBody.toString());

        // 2. 解析请求
        // 例如说：密钥不正确
        if (!response.has("result")) {
            return new SmsSendRespDTO().setSuccess(false)
                    .setApiCode(response.get("code").asText())
                    .setApiMsg(response.get("description").asText());
        }
        JsonNode sendResult = response.get("result");
        return new SmsSendRespDTO().setSuccess(RESPONSE_CODE_SUCCESS.equals(response.get("code").asText()))
                .setSerialNo(sendResult.get("smsMsgId").asText()).setApiCode(sendResult.get("status").asText());
    }

    /**
     * 请求华为云短信
     *
     * @param uri         请求 URI
     * @param method      请求 Method
     * @param requestBody 请求 Body
     * @return 请求结果
     * @see <a href="认证鉴权">https://support.huaweicloud.com/api-msgsms/sms_05_0046.html</a>
     */
    private JsonNode request(String uri, String method, String requestBody) {
        // 1.1 请求 Header
        TreeMap<String, Object> headers = new TreeMap<>();
        headers.put("Content-Type", "application/x-www-form-urlencoded");

        String sdkDate = LocalDateTime.now().atOffset(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'"));
        headers.put("X-Sdk-Date", sdkDate);
        headers.put("host", HOST);

        // 1.2 构建签名 Header
        // 查询参数为空
        String canonicalQueryString = "";
        String canonicalHeaders = "content-type:application/x-www-form-urlencoded\n"
                + "host:" + HOST + "\n" + "x-sdk-date:" + sdkDate + "\n";

        String canonicalRequest = method + "\n" + uri + "\n" + canonicalQueryString + "\n"
                + canonicalHeaders + "\n" + SIGNED_HEADERS + "\n" + CryptHelper.getSHA(requestBody, SHACoder.SHA_256);
        String stringToSign = "SDK-HMAC-SHA256" + "\n" + sdkDate + "\n" + CryptHelper.getSHA(canonicalRequest, SHACoder.SHA_256);
        // 计算签名
        byte[] signatureBytes = HMacUtils.sign(HMacUtils.HMAC_SHA256, stringToSign, properties.getApiSecret());
        assert signatureBytes != null;
        String signature = new String(Hex.encode(signatureBytes));
        headers.put("Authorization", "SDK-HMAC-SHA256" + " " + "Access=" + getAccessKey()
                + ", " + "SignedHeaders=" + SIGNED_HEADERS + ", " + "Signature=" + signature);

        // 2. 发起请求
        String responseBody = HttpClient5Utils.httpPostRequest(URL, headers, requestBody);
        return JsonUtils.parseTree(responseBody);
    }

    @Override
    public List<SmsReceiveRespDTO> parseSmsReceiveStatus(String requestBody) {
        Map<String, String> params = HttpContextUtils.decodeParamMap(requestBody, StandardCharsets.UTF_8);

        // 字段参考 https://support.huaweicloud.com/api-msgsms/sms_05_0003.html
        /*
         * status: 短信状态报告枚举值  其中 DELIVRD 用户已成功收到短信。 EXPIRED 短信已超时。
         * statusDesc: 错误码描述
         * to: 本条状态报告对应的短信的接收方号码，仅当状态报告中携带了extend参数时才会同时携带该参数。
         * updateTime: 短信资源的更新时间，通常为短信平台接收短信状态报告的时间，为UTC时间，格式为：yyyy-MM-dd'T'HH:mm:ss'Z'，该时间会通过urlencode转义为%3a。
         * smsMsgId: 发送短信成功时返回的短信唯一标识。
         * extend: 扩展字段，由用户在发送短信的请求中携带。若用户发送短信时未携带extend参数，则状态报告中也不会携带extend参数。
         */
        return Collections.singletonList(new SmsReceiveRespDTO()
                .setSuccess("DELIVRD".equals(params.get("status")))
                .setErrorCode(params.get("status"))
                .setErrorMsg(params.get("statusDesc"))
                .setMobile(params.get("to"))
                .setReceiveTime(LocalDateTime.ofInstant(Instant.parse(params.get("updateTime")), ZoneId.of("UTC")))
                .setSerialNo(params.get("smsMsgId"))
                .setLogId(Long.valueOf(params.get("extend"))));
    }

    @Override
    public SmsTemplateRespDTO getSmsTemplate(String apiTemplateId) throws Throwable {
        // 华为短信模板查询和发送短信，是不同的两套 key 和 secret，与阿里、腾讯的区别较大，这里模板查询校验暂不实现
        String[] strs = apiTemplateId.split(" ");
        Assert.isTrue(strs.length == 2, "格式不正确，需要满足：apiTemplateId sender");
        return new SmsTemplateRespDTO().setId(apiTemplateId).setContent(null)
                .setAuditStatus(SmsTemplateAuditStatusEnum.SUCCESS.getCode()).setAuditReason(null);
    }

    private static void appendToBody(StringBuilder body, String key, String value) {
        if (StringUtils.isNotBlank(value)) {
            body.append(key).append(HttpContextUtils.encodeUtf8(value));
        }
    }

}