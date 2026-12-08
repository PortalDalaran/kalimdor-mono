package io.github.portaldalaran.kalimdor.framework.sms.core.client.impl;


import com.fasterxml.jackson.databind.JsonNode;
import com.google.common.annotations.VisibleForTesting;
import io.github.portaldalaran.kalimdor.framework.commons.http.HttpClient5Utils;
import io.github.portaldalaran.kalimdor.framework.commons.json.JsonUtils;
import io.github.portaldalaran.kalimdor.framework.core.pojo.KeyValue;
import io.github.portaldalaran.kalimdor.framework.core.utils.KeyValueUtils;
import io.github.portaldalaran.kalimdor.framework.crypt.utils.HMacUtils;
import io.github.portaldalaran.kalimdor.framework.sms.core.client.dto.SmsReceiveRespDTO;
import io.github.portaldalaran.kalimdor.framework.sms.core.client.dto.SmsSendRespDTO;
import io.github.portaldalaran.kalimdor.framework.sms.core.client.dto.SmsTemplateRespDTO;
import io.github.portaldalaran.kalimdor.framework.sms.core.enums.SmsTemplateAuditStatusEnum;
import io.github.portaldalaran.kalimdor.framework.sms.core.property.SmsChannelProperties;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.Assert;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;


/**
 * 七牛云短信客户端的实现类
 *
 * @author scholar
 * @since 2024/08/26 15:35
 */
@Slf4j
public class QiniuSmsClient extends AbstractSmsClient {

    private static final String HOST = "sms.qiniuapi.com";

    public QiniuSmsClient(SmsChannelProperties properties) {
        super(properties);
        Assert.isTrue(StringUtils.isNotBlank(properties.getApiKey()), "apiKey 不能为空");
        Assert.isTrue(StringUtils.isNotBlank(properties.getApiSecret()), "apiSecret 不能为空");
    }

    @Override
    public SmsSendRespDTO sendSms(Long sendLogId, String mobile, String apiTemplateId,
                                  List<KeyValue<String, Object>> templateParams) throws Throwable {
        // 1. 执行请求
        // 参考链接 https://developer.qiniu.com/sms/5824/through-the-api-send-text-messages
        LinkedHashMap<String, Object> body = new LinkedHashMap<>();
        body.put("template_id", apiTemplateId);
        body.put("mobile", mobile);
        body.put("parameters", KeyValueUtils.convertMap(templateParams));
        body.put("seq", Long.toString(sendLogId));
        JsonNode response = request("POST", body, "/v1/message/single");

        // 2. 解析请求
        if (StringUtils.isNotBlank(response.get("error").asText())) {
            // 短信请求失败
            return new SmsSendRespDTO().setSuccess(false)
                    .setApiCode(response.get("error").asText())
                    .setApiRequestId(response.get("request_id").asText())
                    .setApiMsg(response.get("message").asText());
        }
        return new SmsSendRespDTO().setSuccess(response.has("message_id"))
                .setSerialNo(response.get("message_id").asText());
    }

    /**
     * 请求七牛云短信
     *
     * @param httpMethod http请求方法
     * @param body       http请求消息体
     * @param path       URL path
     * @return 请求结果
     * @see <a href="https://developer.qiniu.com/sms/5842/sms-api-authentication"</>
     */
    private JsonNode request(String httpMethod, LinkedHashMap<String, Object> body, String path) {

        String signDate = LocalDateTime.now().atOffset(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'"));
        ;

        // 1. 请求头
        Map<String, Object> header = new HashMap<>(4);
        header.put("HOST", HOST);
        header.put("Authorization", getSignature(httpMethod, path, body != null ? JsonUtils.toJsonString(body) : "", signDate));
        header.put("Content-Type", "application/json");
        header.put("X-Qiniu-Date", signDate);

        // 2. 发起请求
        String responseBody;
        if (Objects.equals(httpMethod, "POST")) {
            responseBody = HttpClient5Utils.httpPostRequest("https://" + HOST + path, header, body);
        } else {
            responseBody = HttpClient5Utils.httpGetRequest("https://" + HOST + path, header, new HashMap<>());

        }
        return JsonUtils.parseTree(responseBody);
    }

    private String getSignature(String method, String path, String body, String signDate) {
        StringBuilder dataToSign = new StringBuilder();
        dataToSign.append(method.toUpperCase()).append(" ").append(path)
                .append("\nHost: ").append(HOST)
                .append("\n").append("Content-Type").append(": ").append("application/json")
                .append("\n").append("X-Qiniu-Date").append(": ").append(signDate)
                .append("\n\n");
        if (StringUtils.isNotBlank(body)) {
            dataToSign.append(body);
        }

        String signature = HMacUtils.signBase64(HMacUtils.HMAC_SHA1, dataToSign.toString(), properties.getApiSecret());
        return "Qiniu " + properties.getApiKey() + ":" + signature;
    }

    @Override
    public List<SmsReceiveRespDTO> parseSmsReceiveStatus(String text) {
        JsonNode resultNode = JsonUtils.parseTree(text);
        // 字段参考 https://developer.qiniu.com/sms/5910/message-push
        /*
         * status: 短信状态报告枚举值  其中 DELIVRD 用户已成功收到短信。 EXPIRED 短信已超时。
         * mobile: 手机号
         * delivrd_at: 状态报告时间
         * message_id: 发送序列号
         * seq: 用户序列号
         */
        JsonNode itemNodes = resultNode.get("items");
        List<SmsReceiveRespDTO> list = new ArrayList<>();
        if (itemNodes.isArray()) {
            for (JsonNode item : itemNodes) {
                SmsReceiveRespDTO respDTO = new SmsReceiveRespDTO()
                        .setSuccess("DELIVRD".equals(item.get("status").asText()))
                        .setErrorMsg(item.get("status").asText())
                        .setMobile(item.get("mobile").asText())
                        .setReceiveTime(LocalDateTime.ofInstant(Instant.ofEpochMilli(item.get("delivrd_at").asLong() * 1000L), ZoneOffset.systemDefault()))
                        .setSerialNo(item.get("message_id").asText())
                        .setLogId(item.get("seq").asLong());
                list.add(respDTO);
            }
        }
        return list;
    }

    @Override
    public SmsTemplateRespDTO getSmsTemplate(String apiTemplateId) throws Throwable {
        // 1. 执行请求
        // 参考链接 https://developer.qiniu.com/sms/5969/query-a-single-template
        JsonNode respNode = request("GET", null, "/v1/template/" + apiTemplateId);

        // 2.2 解析请求
        return new SmsTemplateRespDTO()
                .setId(respNode.get("id").asText())
                .setContent(respNode.get("template").asText())
                .setAuditStatus(convertSmsTemplateAuditStatus(respNode.get("audit_status").asText()))
                .setAuditReason(respNode.get("reject_reason").asText());
    }

    @VisibleForTesting
    Integer convertSmsTemplateAuditStatus(String templateStatus) {
        return switch (templateStatus) {
            case "passed" -> SmsTemplateAuditStatusEnum.SUCCESS.getCode();
            case "reviewing" -> SmsTemplateAuditStatusEnum.CHECKING.getCode();
            case "rejected" -> SmsTemplateAuditStatusEnum.FAIL.getCode();
            default -> throw new IllegalArgumentException(String.format("未知审核状态(%str)", templateStatus));
        };
    }
}
