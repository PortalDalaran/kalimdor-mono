package io.github.portaldalaran.kalimdor.framework.sms.core.client.impl;


import com.fasterxml.jackson.databind.JsonNode;
import com.google.common.annotations.VisibleForTesting;
import io.github.portaldalaran.kalimdor.framework.commons.date.DateUtils;
import io.github.portaldalaran.kalimdor.framework.commons.http.HttpClient5Utils;
import io.github.portaldalaran.kalimdor.framework.commons.http.HttpContextUtils;
import io.github.portaldalaran.kalimdor.framework.commons.json.JsonUtils;
import io.github.portaldalaran.kalimdor.framework.commons.utils.UUIDUtils;
import io.github.portaldalaran.kalimdor.framework.core.pojo.KeyValue;
import io.github.portaldalaran.kalimdor.framework.core.utils.KeyValueUtils;
import io.github.portaldalaran.kalimdor.framework.crypt.CryptHelper;
import io.github.portaldalaran.kalimdor.framework.crypt.utils.HMacUtils;
import io.github.portaldalaran.kalimdor.framework.crypt.utils.SHACoder;
import io.github.portaldalaran.kalimdor.framework.sms.core.client.dto.SmsReceiveRespDTO;
import io.github.portaldalaran.kalimdor.framework.sms.core.client.dto.SmsSendRespDTO;
import io.github.portaldalaran.kalimdor.framework.sms.core.client.dto.SmsTemplateRespDTO;
import io.github.portaldalaran.kalimdor.framework.sms.core.enums.SmsTemplateAuditStatusEnum;
import io.github.portaldalaran.kalimdor.framework.sms.core.property.SmsChannelProperties;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.bouncycastle.util.encoders.Hex;
import org.springframework.util.Assert;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 阿里短信客户端的实现类
 *
 * @author zzf
 * @since 2021/1/25 14:17
 */
@Slf4j
public class AliyunSmsClient extends AbstractSmsClient {

    private static final String URL = "https://dysmsapi.aliyuncs.com";
    private static final String HOST = "dysmsapi.aliyuncs.com";
    private static final String VERSION = "2017-05-25";

    private static final String RESPONSE_CODE_SUCCESS = "OK";

    public AliyunSmsClient(SmsChannelProperties properties) {
        super(properties);
        Assert.isTrue(StringUtils.isNotBlank(properties.getApiKey()), "apiKey 不能为空");
        Assert.isTrue(StringUtils.isNotBlank(properties.getApiSecret()), "apiSecret 不能为空");
    }

    @Override
    public SmsSendRespDTO sendSms(Long sendLogId, String mobile, String apiTemplateId,
                                  List<KeyValue<String, Object>> templateParams) throws Throwable {
        Assert.isTrue(StringUtils.isNotBlank(properties.getSignature()), "短信签名不能为空");
        // 1. 执行请求
        // 参考链接 https://api.aliyun.com/document/Dysmsapi/2017-05-25/SendSms
        TreeMap<String, Object> queryParam = new TreeMap<>();
        queryParam.put("PhoneNumbers", mobile);
        queryParam.put("SignName", properties.getSignature());
        queryParam.put("TemplateCode", apiTemplateId);
        queryParam.put("TemplateParam", JsonUtils.toJsonString(KeyValueUtils.convertMap(templateParams)));
        queryParam.put("OutId", sendLogId);
        JsonNode response = request("SendSms", queryParam);

        // 2. 解析请求
        return new SmsSendRespDTO()
                .setSuccess(Objects.equals(RESPONSE_CODE_SUCCESS, response.get("Code").asText()))
                .setSerialNo(response.get("BizId").asText())
                .setApiRequestId(response.get("RequestId").asText())
                .setApiCode(response.get("Code").asText())
                .setApiMsg(response.get("Message").asText());
    }

    @Override
    public List<SmsReceiveRespDTO> parseSmsReceiveStatus(String text) {
        JsonNode receiveJsonNode = JsonUtils.parseTree(text);
        // 字段参考 https://help.aliyun.com/zh/sms/developer-reference/smsreport-2
        /*
         * success: 是否接收成功
         * err_code: 状态报告编码
         * err_msg: 状态报告说明
         * phone_number: 手机号
         * report_time: 状态报告时间，格式为yyyy-MM-dd HH:mm:ss
         * biz_id: 发送回执ID，即发送流水号。
         * out_id: 用户序列号
         */
        List<SmsReceiveRespDTO> result = new ArrayList<>();
        if (receiveJsonNode.isArray()) {
            for (JsonNode receiveObj : receiveJsonNode) {
                String reportTimeStr = receiveObj.get("report_time").asText();
                LocalDateTime reportTime = LocalDateTime.parse(reportTimeStr, DateUtils.getDefaultFormatter());
                SmsReceiveRespDTO respDTO = new SmsReceiveRespDTO()
                        .setSuccess(receiveObj.get("success").asBoolean())
                        .setErrorCode(receiveObj.get("err_code").asText())
                        .setErrorMsg(receiveObj.get("err_msg").asText())
                        .setMobile(receiveObj.get("phone_number").asText())
                        .setReceiveTime(reportTime)
                        .setSerialNo(receiveObj.get("biz_id").asText())
                        .setLogId(receiveObj.get("out_id").asLong());
                result.add(respDTO);
            }
        }
        return result;
    }

    @Override
    public SmsTemplateRespDTO getSmsTemplate(String apiTemplateId) throws Throwable {
        // 1. 执行请求
        // 参考链接 https://api.aliyun.com/document/Dysmsapi/2017-05-25/QuerySmsTemplate
        TreeMap<String, Object> queryParam = new TreeMap<>();
        queryParam.put("TemplateCode", apiTemplateId);
        JsonNode response = request("QuerySmsTemplate", queryParam);

        // 2.1 请求失败
        String code = response.get("Code").asText();
        if (!RESPONSE_CODE_SUCCESS.equalsIgnoreCase(code)) {
            log.error("[getSmsTemplate][模版编号({}) 响应不正确({})]", apiTemplateId, response);
            return null;
        }
        // 2.2 请求成功
        return new SmsTemplateRespDTO()
                .setId(response.get("TemplateCode").asText())
                .setContent(response.get("TemplateContent").asText())
                .setAuditStatus(convertSmsTemplateAuditStatus(response.get("TemplateStatus").asInt()))
                .setAuditReason(response.get("Reason").asText());
    }

    @VisibleForTesting
    Integer convertSmsTemplateAuditStatus(Integer templateStatus) {
        return switch (templateStatus) {
            case 0 -> SmsTemplateAuditStatusEnum.CHECKING.getCode();
            case 1 -> SmsTemplateAuditStatusEnum.SUCCESS.getCode();
            case 2 -> SmsTemplateAuditStatusEnum.FAIL.getCode();
            default -> throw new IllegalArgumentException(String.format("未知审核状态(%d)", templateStatus));
        };
    }

    /**
     * 请求阿里云短信
     *
     * @param apiName     请求的 API 名称
     * @param queryParams 请求参数
     * @return 请求结果
     * @see <a href="https://help.aliyun.com/zh/sdk/product-overview/v3-request-structure-and-signature">V3 版本请求体&签名机制</>
     */
    private JsonNode request(String apiName, TreeMap<String, Object> queryParams) {
        // 1. 请求参数
        String queryString = queryParams.entrySet().stream()
                .map(entry -> percentCode(entry.getKey()) + "=" + percentCode(String.valueOf(entry.getValue())))
                .collect(Collectors.joining("&"));

        // 2.1 请求 Header
        TreeMap<String, Object> headers = new TreeMap<>();
        headers.put("host", HOST);
        headers.put("x-acs-version", VERSION);
        headers.put("x-acs-action", apiName);
        headers.put("x-acs-date", LocalDateTime.now().atOffset(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'")));
        headers.put("x-acs-signature-nonce", UUIDUtils.get());

        // 2.2 构建签名 Header
        // 构造请求头，多个规范化消息头，按照消息头名称（小写）的字符代码顺序以升序排列后拼接在一起
        StringBuilder canonicalHeaders = new StringBuilder();
        // 已签名消息头列表，多个请求头名称（小写）按首字母升序排列并以英文分号（;）分隔
        StringBuilder signedHeadersBuilder = new StringBuilder();
        headers.entrySet().stream().filter(entry -> entry.getKey().toLowerCase().startsWith("x-acs-")
                        || "host".equalsIgnoreCase(entry.getKey())
                        || "content-type".equalsIgnoreCase(entry.getKey()))
                .sorted(Map.Entry.comparingByKey()).forEach(entry -> {
                    String lowerKey = entry.getKey().toLowerCase();
                    canonicalHeaders.append(lowerKey).append(":").append(String.valueOf(entry.getValue()).trim()).append("\n");
                    signedHeadersBuilder.append(lowerKey).append(";");
                });
        String signedHeaders = signedHeadersBuilder.substring(0, signedHeadersBuilder.length() - 1);

        // 3. 请求 Body
        // 短信 API 为 RPC 接口，query parameters 在 uri 中拼接，因此 request body 如果没有特殊要求，设置为空。
        String requestBody = "";
        String hashedRequestBody = CryptHelper.getSHA(requestBody, SHACoder.SHA_256);

        // 4. 构建 Authorization 签名
        String canonicalRequest = "POST" + "\n" + "/" + "\n" + queryString + "\n"
                + canonicalHeaders + "\n" + signedHeaders + "\n" + hashedRequestBody;
        String hashedCanonicalRequest = CryptHelper.getSHA(canonicalRequest, SHACoder.SHA_256);
        String stringToSign = "ACS3-HMAC-SHA256" + "\n" + hashedCanonicalRequest;
        byte[] signatureBytes = HMacUtils.sign(HMacUtils.HMAC_SHA256, stringToSign, properties.getApiSecret());
        assert signatureBytes != null;
        String signature = new String(Hex.encode(signatureBytes));
        headers.put("Authorization", "ACS3-HMAC-SHA256" + " " + "Credential=" + properties.getApiKey()
                + ", " + "SignedHeaders=" + signedHeaders + ", " + "Signature=" + signature);

        // 5. 发起请求 requestBody为空
        String responseBody = HttpClient5Utils.httpPostRequest(URL + "?" + queryString, headers, new HashMap<>());
        return JsonUtils.parseTree(responseBody);
    }

    /**
     * 对指定的字符串进行 URL 编码，并对特定的字符进行替换，以符合URL编码规范
     *
     * @param str 需要进行 URL 编码的字符串
     * @return 编码后的字符串
     */
    @SneakyThrows
    private static String percentCode(String str) {
        Assert.notNull(str, "str 不能为空");
        return HttpContextUtils.encodeUtf8(str)
                // 加号 "+" 被替换为 "%20"
                .replace("+", "%20")
                // 星号 "*" 被替换为 "%2A"
                .replace("*", "%2A")
                // 波浪号 "%7E" 被替换为 "~"
                .replace("%7E", "~");
    }

}