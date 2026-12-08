package io.github.portaldalaran.kalimdor.framework.sms.core.client.impl;


import com.fasterxml.jackson.databind.JsonNode;
import com.google.common.annotations.VisibleForTesting;
import io.github.portaldalaran.kalimdor.framework.commons.http.HttpClient5Utils;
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
import org.apache.commons.lang3.StringUtils;
import org.bouncycastle.util.encoders.Hex;
import org.springframework.util.Assert;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 腾讯云短信功能实现
 * <p>
 * 参见 <a href="https://cloud.tencent.com/document/product/382/52077">文档</a>
 *
 * @author shiwp
 */
public class TencentSmsClient extends AbstractSmsClient {

    private static final String HOST = "sms.tencentcloudapi.com";
    private static final String VERSION = "2021-01-11";
    private static final String REGION = "ap-guangzhou";

    /**
     * 调用成功 code
     */
    public static final String API_CODE_SUCCESS = "Ok";

    /**
     * 是否国际/港澳台短信：
     * <p>
     * 0：表示国内短信。
     * 1：表示国际/港澳台短信。
     */
    private static final long INTERNATIONAL_CHINA = 0L;

    public TencentSmsClient(SmsChannelProperties properties) {
        super(properties);
        Assert.isTrue(StringUtils.isNotBlank(properties.getApiSecret()), "apiSecret 不能为空");
        validateSdkAppId(properties);
    }

    /**
     * 参数校验腾讯云的 SDK AppId
     * <p>
     * 原因是：腾讯云发放短信的时候，需要额外的参数 sdkAppId
     * <p>
     * 解决方案：考虑到不破坏原有的 apiKey + apiSecret 的结构，所以将 secretId 拼接到 apiKey 字段中，格式为 "secretId sdkAppId"。
     *
     * @param properties 配置
     */
    private static void validateSdkAppId(SmsChannelProperties properties) {
        String combineKey = properties.getApiKey();
        Assert.isTrue(StringUtils.isNotBlank(combineKey), "apiKey 不能为空");
        String[] keys = combineKey.trim().split(" ");
        Assert.isTrue(keys.length == 2, "腾讯云短信 apiKey 配置格式错误，请配置 为[secretId sdkAppId]");
    }

    private String getSdkAppId() {
        return CharSequenceUtils.subAfter(properties.getApiKey(), " ", true);
    }

    private String getApiKey() {
        return CharSequenceUtils.subBefore(properties.getApiKey(), " ", true);
    }

    @Override
    public SmsSendRespDTO sendSms(Long sendLogId, String mobile,
                                  String apiTemplateId, List<KeyValue<String, Object>> templateParams) throws Throwable {
        // 1. 执行请求
        // 参考链接 https://cloud.tencent.com/document/product/382/55981
        TreeMap<String, Object> body = new TreeMap<>();
        body.put("PhoneNumberSet", new String[]{mobile});
        body.put("SmsSdkAppId", getSdkAppId());
        body.put("SignName", properties.getSignature());
        body.put("TemplateId", apiTemplateId);
        body.put("TemplateParamSet", templateParams.stream().map(param -> String.valueOf(param.getValue())).toArray());
        JsonNode respNode = request("SendSms", body);

        // 2. 解析请求
        JsonNode responseResult = respNode.get("Response");
        JsonNode errorNode = responseResult.get("Error");
        if (errorNode != null) {
            return new SmsSendRespDTO().setSuccess(false)
                    .setApiRequestId(responseResult.get("RequestId").asText())
                    .setApiCode(errorNode.get("Code").asText())
                    .setApiMsg(errorNode.get("Message").asText());
        }
        JsonNode sendResult = responseResult.get("SendStatusSet").get(0);
        return new SmsSendRespDTO().setSuccess(Objects.equals(API_CODE_SUCCESS, sendResult.get("Code").asText()))
                .setApiRequestId(responseResult.get("RequestId").asText())
                .setSerialNo(sendResult.get("SerialNo").asText())
                .setApiMsg(sendResult.get("Message").asText());
    }

    @Override
    public List<SmsReceiveRespDTO> parseSmsReceiveStatus(String text) {
        JsonNode resultNode = JsonUtils.parseTree(text);
        List<SmsReceiveRespDTO> list = new ArrayList<>();
        // 字段参考
        if (resultNode.isArray()) {
            for (JsonNode item : resultNode) {
                SmsReceiveRespDTO respDTO = new SmsReceiveRespDTO()
                        .setSuccess("SUCCESS".equals(item.get("report_status").asText())) // 是否接收成功
                        .setErrorCode(item.get("errmsg").asText()) // 状态报告编码
                        .setMobile(item.get("mobile").asText()) // 手机号
                        .setReceiveTime(LocalDateTime.parse(item.get("user_receive_time").asText(), DateTimeFormatter.ISO_DATE_TIME)) // 状态报告时间
                        .setSerialNo(item.get("sid").asText()); // 发送序列号

                list.add(respDTO);
            }
        }
        return list;
    }

    @Override
    public SmsTemplateRespDTO getSmsTemplate(String apiTemplateId) throws Throwable {
        // 1. 构建请求
        // 参考链接 https://cloud.tencent.com/document/product/382/52067
        TreeMap<String, Object> body = new TreeMap<>();
        body.put("International", INTERNATIONAL_CHINA);
        body.put("TemplateIdSet", new Integer[]{Integer.valueOf(apiTemplateId)});
        JsonNode respNode = request("DescribeSmsTemplateList", body);

        // 2. 解析请求
        JsonNode statusResult = respNode.get("Response").get("DescribeTemplateStatusSet").get(0);
        return new SmsTemplateRespDTO().setId(apiTemplateId)
                .setContent(statusResult.get("TemplateContent").toString())
                .setAuditStatus(convertSmsTemplateAuditStatus(statusResult.get("StatusCode").asInt()))
                .setAuditReason(statusResult.get("ReviewReply").toString());
    }

    @VisibleForTesting
    Integer convertSmsTemplateAuditStatus(int templateStatus) {
        return switch (templateStatus) {
            case 1 -> SmsTemplateAuditStatusEnum.CHECKING.getCode();
            case 0 -> SmsTemplateAuditStatusEnum.SUCCESS.getCode();
            case -1 -> SmsTemplateAuditStatusEnum.FAIL.getCode();
            default -> throw new IllegalArgumentException(String.format("未知审核状态(%d)", templateStatus));
        };
    }

    /**
     * 请求腾讯云短信
     *
     * @param action 请求的 API 名称
     * @param body   请求参数
     * @return 请求结果
     * @see <a href="https://cloud.tencent.com/document/product/382/52072">签名方法 v3</a>
     */
    private JsonNode request(String action, TreeMap<String, Object> body) {
        // 1.1 请求 Header
        Map<String, Object> headers = new HashMap<>();
        headers.put("Content-Type", "application/json; charset=utf-8");
        headers.put("Host", HOST);
        headers.put("X-TC-Action", action);
        LocalDateTime now = LocalDateTime.now();
        String nowStr = LocalDateTime.now().atOffset(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        headers.put("X-TC-Timestamp", String.valueOf(now.toEpochSecond(ZoneOffset.of("+8"))));
        headers.put("X-TC-Version", VERSION);
        headers.put("X-TC-Region", REGION);

        String bodyStr = JsonUtils.toJsonString(body);
        // 1.2 构建签名 Header
        String canonicalQueryString = "";
        String canonicalHeaders = "content-type:application/json; charset=utf-8\n"
                + "host:" + HOST + "\n" + "x-tc-action:" + action.toLowerCase() + "\n";
        String signedHeaders = "content-type;host;x-tc-action";
        String canonicalRequest = "POST" + "\n" + "/" + "\n" + canonicalQueryString + "\n" + canonicalHeaders + "\n"
                + signedHeaders + "\n" + CryptHelper.getSHA(bodyStr, SHACoder.SHA_256);
        String credentialScope = nowStr + "/" + "sms" + "/" + "tc3_request";
        String stringToSign = "TC3-HMAC-SHA256" + "\n" + now.toEpochSecond(ZoneOffset.of("+8")) + "\n" + credentialScope + "\n" +
                CryptHelper.getSHA(canonicalRequest, SHACoder.SHA_256);
        byte[] secretService = hmac256(hmac256(("TC3" + properties.getApiSecret()).getBytes(StandardCharsets.UTF_8), nowStr), "sms");
        String signature = new String(Hex.encode(hmac256(hmac256(secretService, "tc3_request"), stringToSign)));
        headers.put("Authorization", "TC3-HMAC-SHA256" + " " + "Credential=" + getApiKey() + "/" + credentialScope + ", "
                + "SignedHeaders=" + signedHeaders + ", " + "Signature=" + signature);

        // 2. 发起请求
        String responseBody = HttpClient5Utils.httpPostRequest("https://" + HOST, headers, body);
        return JsonUtils.parseTree(responseBody);
    }

    private static byte[] hmac256(byte[] key, String msg) {
        return HMacUtils.sign(HMacUtils.HMAC_SHA256, msg.getBytes(StandardCharsets.UTF_8), key);

    }

}