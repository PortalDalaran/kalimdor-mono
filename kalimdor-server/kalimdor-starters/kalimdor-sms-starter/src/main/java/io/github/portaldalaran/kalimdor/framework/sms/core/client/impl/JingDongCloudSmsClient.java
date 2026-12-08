package io.github.portaldalaran.kalimdor.framework.sms.core.client.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.google.common.annotations.VisibleForTesting;
import com.jdcloud.sdk.JdcloudSdkException;
import com.jdcloud.sdk.auth.StaticCredentialsProvider;
import com.jdcloud.sdk.http.HttpRequestConfig;
import com.jdcloud.sdk.http.Protocol;
import com.jdcloud.sdk.model.ServiceError;
import com.jdcloud.sdk.service.sms.client.SmsClient;
import com.jdcloud.sdk.service.sms.model.BatchSendRequest;
import com.jdcloud.sdk.service.sms.model.BatchSendResp;
import com.jdcloud.sdk.service.sms.model.BatchSendResponse;
import com.jdcloud.sdk.service.sms.model.BatchSendResult;
import io.github.portaldalaran.kalimdor.framework.commons.date.DateUtils;
import io.github.portaldalaran.kalimdor.framework.commons.json.JsonUtils;
import io.github.portaldalaran.kalimdor.framework.commons.text.CharSequenceUtils;
import io.github.portaldalaran.kalimdor.framework.core.pojo.KeyValue;
import io.github.portaldalaran.kalimdor.framework.sms.core.client.dto.SmsReceiveRespDTO;
import io.github.portaldalaran.kalimdor.framework.sms.core.client.dto.SmsSendRespDTO;
import io.github.portaldalaran.kalimdor.framework.sms.core.client.dto.SmsTemplateRespDTO;
import io.github.portaldalaran.kalimdor.framework.sms.core.property.SmsChannelProperties;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.Assert;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 京东云文本短信客户端（OpenAPI {@code sms} SDK）
 * <p>
 * 参见 <a href="https://docs.jdcloud.com/cn/text-message/java">Java SDK 文档</a>
 * <p>
 * 配置说明：
 * <ul>
 *     <li>{@link SmsChannelProperties#getApiKey()}：{@code accessKeyId} 或 {@code accessKeyId regionId}（regionId 默认 {@value #DEFAULT_REGION_ID}）</li>
 *     <li>{@link SmsChannelProperties#getApiSecret()}：京东云 AccessKey Secret</li>
 *     <li>{@link SmsChannelProperties#getSignature()}：短信签名 ID（signId）</li>
 * </ul>
 */
@Slf4j
public class JingDongCloudSmsClient extends AbstractSmsClient {

    private static final String DEFAULT_REGION_ID = "cn-north-1";

    private volatile SmsClient smsClient;
    private volatile String clientCacheKey;

    public JingDongCloudSmsClient(SmsChannelProperties properties) {
        super(properties);
        Assert.isTrue(StringUtils.isNotBlank(properties.getApiSecret()), "apiSecret 不能为空");
        Assert.isTrue(StringUtils.isNotBlank(properties.getApiKey()), "apiKey 不能为空");
    }

    private String getAccessKeyId() {
        String apiKey = properties.getApiKey().trim();
        if (apiKey.contains(" ")) {
            return CharSequenceUtils.subBefore(apiKey, " ", true);
        }
        return apiKey;
    }

    private String getRegionId() {
        String apiKey = properties.getApiKey().trim();
        if (apiKey.contains(" ")) {
            return CharSequenceUtils.subAfter(apiKey, " ", true);
        }
        return DEFAULT_REGION_ID;
    }

    private SmsClient getClient() {
        String cacheKey = getAccessKeyId() + "|" + properties.getApiSecret() + "|" + getRegionId();
        if (smsClient == null || !cacheKey.equals(clientCacheKey)) {
            synchronized (this) {
                if (smsClient == null || !cacheKey.equals(clientCacheKey)) {
                    smsClient = buildClient();
                    clientCacheKey = cacheKey;
                }
            }
        }
        return smsClient;
    }

    private SmsClient buildClient() {
        return SmsClient.builder()
                .credentialsProvider(new StaticCredentialsProvider(getAccessKeyId(), properties.getApiSecret()))
                .httpRequestConfig(new HttpRequestConfig.Builder().protocol(Protocol.HTTPS).build())
                .build();
    }

    @Override
    public SmsSendRespDTO sendSms(Long sendLogId, String mobile, String apiTemplateId,
                                  List<KeyValue<String, Object>> templateParams) throws Throwable {
        Assert.isTrue(StringUtils.isNotBlank(properties.getSignature()), "短信签名 ID 不能为空");
        BatchSendRequest request = new BatchSendRequest();
        request.setRegionId(getRegionId());
        request.setSignId(properties.getSignature());
        request.setTemplateId(apiTemplateId);
        request.setPhoneList(Collections.singletonList(mobile));
        if (templateParams != null && !templateParams.isEmpty()) {
            request.setParams(templateParams.stream().map(param -> String.valueOf(param.getValue())).toList());
        }

        BatchSendResponse response;
        try {
            response = getClient().batchSend(request);
        } catch (JdcloudSdkException ex) {
            log.error("[sendSms][发送短信失败，logId({}) mobile({})]", sendLogId, mobile, ex);
            return new SmsSendRespDTO().setSuccess(false).setApiMsg(ex.getMessage());
        }

        ServiceError error = response.getError();
        if (error != null) {
            return new SmsSendRespDTO().setSuccess(false)
                    .setApiRequestId(response.getRequestId())
                    .setApiCode(String.valueOf(error.getCode()))
                    .setApiMsg(error.getMessage());
        }

        BatchSendResult result = response.getResult();
        if (result == null) {
            return new SmsSendRespDTO().setSuccess(false)
                    .setApiRequestId(response.getRequestId())
                    .setApiMsg("发送响应为空");
        }
        BatchSendResp data = result.getData();
        boolean success = isSendSuccess(result);
        return new SmsSendRespDTO().setSuccess(success)
                .setApiRequestId(response.getRequestId())
                .setSerialNo(data != null ? data.getSequenceNumber() : null)
                .setApiCode(result.getCode() != null ? String.valueOf(result.getCode()) : null)
                .setApiMsg(result.getMessage());
    }

    @VisibleForTesting
    boolean isSendSuccess(BatchSendResult result) {
        if (!Boolean.TRUE.equals(result.getStatus())) {
            return false;
        }
        BatchSendResp data = result.getData();
        return data != null && StringUtils.isNotBlank(data.getSequenceNumber());
    }

    @Override
    public List<SmsReceiveRespDTO> parseSmsReceiveStatus(String text) {
        JsonNode rootNode = JsonUtils.parseTree(text);
        List<SmsReceiveRespDTO> result = new ArrayList<>();
        if (rootNode.isArray()) {
            for (JsonNode item : rootNode) {
                parseReceiveNode(item, result);
            }
        } else {
            parseReceiveNode(rootNode, result);
        }
        return result;
    }

    /**
     * 解析短信回执（兼容 OpenAPI 推送与云鼎回调两种 JSON 格式）
     */
    private void parseReceiveNode(JsonNode item, List<SmsReceiveRespDTO> result) {
        if (item == null || item.isNull()) {
            return;
        }
        // 云鼎/旧版回调：reqid + status(字符串)
        if (item.has("status") && item.get("status").isTextual()) {
            String timeStr = item.has("time") ? item.get("time").asText() : null;
            LocalDateTime receiveTime = StringUtils.isNotBlank(timeStr)
                    ? LocalDateTime.parse(timeStr, DateUtils.getDefaultFormatter()) : null;
            result.add(new SmsReceiveRespDTO()
                    .setSuccess("0".equals(item.get("status").asText()))
                    .setErrorCode(item.has("code") ? item.get("code").asText() : null)
                    .setErrorMsg(item.has("desc") ? item.get("desc").asText() : null)
                    .setMobile(item.has("phone") ? item.get("phone").asText() : null)
                    .setReceiveTime(receiveTime)
                    .setSerialNo(item.has("reqid") ? item.get("reqid").asText() : null));
            return;
        }
        // OpenAPI 回执：sequenceNumber + status(数值)
        if (item.has("sequenceNumber") || item.has("phoneNum")) {
            Integer status = item.has("status") && item.get("status").isNumber()
                    ? item.get("status").asInt() : null;
            String timeStr = item.has("reportTime") ? item.get("reportTime").asText()
                    : (item.has("sendTime") ? item.get("sendTime").asText() : null);
            LocalDateTime receiveTime = StringUtils.isNotBlank(timeStr)
                    ? LocalDateTime.parse(timeStr, DateUtils.getDefaultFormatter()) : null;
            result.add(new SmsReceiveRespDTO()
                    .setSuccess(status != null && status == 0)
                    .setErrorCode(item.has("code") ? item.get("code").asText() : null)
                    .setMobile(item.has("phoneNum") ? item.get("phoneNum").asText() : null)
                    .setReceiveTime(receiveTime)
                    .setSerialNo(item.has("sequenceNumber") ? item.get("sequenceNumber").asText() : null));
        }
    }

    @Override
    public SmsTemplateRespDTO getSmsTemplate(String apiTemplateId) {
        // sms SDK 1.3.3 未暴露模板查询 OpenAPI，需在控制台维护模板
        log.debug("[getSmsTemplate][模版编号({}) sms SDK 不支持模板查询，跳过]", apiTemplateId);
        return null;
    }

}
