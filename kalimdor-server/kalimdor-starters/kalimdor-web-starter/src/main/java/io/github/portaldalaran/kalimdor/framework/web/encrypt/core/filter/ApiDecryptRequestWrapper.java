package io.github.portaldalaran.kalimdor.framework.web.encrypt.core.filter;


import com.fasterxml.jackson.databind.JsonNode;
import io.github.portaldalaran.kalimdor.framework.commons.http.RequestUtils;
import io.github.portaldalaran.kalimdor.framework.commons.json.JsonUtils;
import io.github.portaldalaran.kalimdor.framework.crypt.CryptEnums;
import io.github.portaldalaran.kalimdor.framework.crypt.constant.ErrorCodeCryptConstants;
import io.github.portaldalaran.kalimdor.framework.crypt.exception.CryptException;
import io.github.portaldalaran.kalimdor.framework.crypt.sm.SM2Coder;
import io.github.portaldalaran.kalimdor.framework.crypt.sm.SM4Coder;
import io.github.portaldalaran.kalimdor.framework.crypt.utils.AESCoder;
import io.github.portaldalaran.kalimdor.framework.crypt.utils.RSACoder;
import io.github.portaldalaran.kalimdor.framework.web.encrypt.config.ApiEncryptProperties;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;
import org.bouncycastle.crypto.engines.SM2Engine;
import org.bouncycastle.util.encoders.Base64;
import org.bouncycastle.util.encoders.Hex;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static io.github.portaldalaran.kalimdor.framework.crypt.sm.SM4Coder.resolveSm4Iv;

/**
 * 解密请求 {@link HttpServletRequestWrapper} 实现类
 * <p>
 * 负责识别请求中的加密载荷，并在进入 Controller 前还原为普通 query/body 结构。
 *
 * @author 芋道源码
 */
@Slf4j
public class ApiDecryptRequestWrapper extends HttpServletRequestWrapper {

    /**
     * 表单场景下的加密参数名。
     */
    public static final String ENCRYPT_DATA_PARAM = "encryptData";

    /**
     * GET/query 场景下的加密参数名。
     */
    public static final String ENCRYPT_QUERY_PARAM = "_enc";

    /**
     * JSON 请求体中承载密文的字段名。
     */
    public static final String ENCRYPTED_DATA_FIELD = "encryptedData";

    /**
     * 解密后的请求体字节。
     */
    private final byte[] body;

    /**
     * 解密后的请求参数。
     */
    private final Map<String, String[]> parameterMap;

    /**
     * GET 密文已解开。参数表为空时也不能退回原始 query，否则 {@code _enc} 会留在请求里。
     */
    private final boolean replaceQueryParameters;

    public ApiDecryptRequestWrapper(HttpServletRequest request,
                                    ApiEncryptProperties apiEncryptProperties) throws IOException {
        super(request);
        RequestPayload payload = parseRequestPayload(request, apiEncryptProperties);
        this.body = buildRequestBody(payload);
        this.parameterMap = buildParameterMap(payload);
        this.replaceQueryParameters = payload.replaceQueryParameters;
        if (log.isDebugEnabled()) {
            log.debug("API 请求解密完成: uri={}, method={}, bodyLength={}, paramSize={}",
                    request.getRequestURI(), request.getMethod(), this.body.length, this.parameterMap.size());
        }
    }

    /**
     * 解析请求中的密文并还原为统一载荷对象。
     */
    private RequestPayload parseRequestPayload(HttpServletRequest request,
                                               ApiEncryptProperties apiEncryptProperties) {
        EncryptedRequest encryptedRequest = resolveEncryptedPayload(request);
        if (encryptedRequest == null || StringUtils.isBlank(encryptedRequest.payload)) {
            log.debug("未解析到可解密载荷: uri={}, method={}", request.getRequestURI(), request.getMethod());
            return new RequestPayload();
        }
        String decryptedPayload = decryptValue(encryptedRequest.payload, apiEncryptProperties);
        if (StringUtils.isBlank(decryptedPayload)) {
            log.debug("密文解密后为空: uri={}, source={}", request.getRequestURI(), encryptedRequest.source);
            return markDecryptedQuery(new RequestPayload(), encryptedRequest);
        }
        try {
            RequestPayload payload = JsonUtils.parseObject(decryptedPayload, RequestPayload.class);
            if (hasStructuredContent(payload)) {
                log.debug("按新封包协议解析成功: uri={}, source={}", request.getRequestURI(), encryptedRequest.source);
                return markDecryptedQuery(payload, encryptedRequest);
            }
        } catch (RuntimeException ex) {
            log.debug("按新封包协议解析失败，回退旧协议兼容: uri={}, source={}", request.getRequestURI(), encryptedRequest.source, ex);
        }
        if (encryptedRequest.source == PayloadSource.QUERY) {
            return markDecryptedQuery(buildQueryPayload(request, decryptedPayload), encryptedRequest);
        }
        return markDecryptedQuery(buildBodyPayload(request, decryptedPayload), encryptedRequest);
    }

    /**
     * GET 的 {@code _enc} 解开后替换原 query。明文是空对象时参数表为空，
     * 不能退回原始 query，否则 {@code _enc} 会进入查询条件。
     */
    private RequestPayload markDecryptedQuery(RequestPayload payload, EncryptedRequest encryptedRequest) {
        if (payload == null) {
            payload = new RequestPayload();
        }
        if (encryptedRequest != null && encryptedRequest.source == PayloadSource.QUERY) {
            payload.replaceQueryParameters = true;
            if (payload.params == null) {
                payload.params = new LinkedHashMap<>();
            }
        }
        return payload;
    }

    /**
     * 判断是否命中新版统一封包结构。
     */
    private boolean hasStructuredContent(RequestPayload payload) {
        return payload != null && (payload.params != null || payload.body != null || StringUtils.isNotBlank(payload.rawBody));
    }

    /**
     * 兼容 query 仅传单段密文的旧协议。
     */
    private RequestPayload buildQueryPayload(HttpServletRequest request, String decryptedPayload) {
        RequestPayload payload = new RequestPayload();
        if (JsonUtils.isJson(decryptedPayload)) {
            JsonNode paramsNode = JsonUtils.parseTree(decryptedPayload);
            if (paramsNode != null && paramsNode.isObject()) {
                payload.params = new LinkedHashMap<>();
                paramsNode.properties().forEach(entry -> payload.params.put(entry.getKey(), entry.getValue()));
                log.debug("按旧 query JSON 协议解析成功: uri={}, paramSize={}", request.getRequestURI(), payload.params.size());
                return payload;
            }
        }
        payload.params = Collections.singletonMap(ENCRYPT_QUERY_PARAM, JsonUtils.parseTree(JsonUtils.toJsonString(decryptedPayload)));
        log.debug("按旧 query 单值协议解析成功: uri={}", request.getRequestURI());
        return payload;
    }

    /**
     * 兼容 body 直接传输原始 JSON/文本的旧协议。
     */
    private RequestPayload buildBodyPayload(HttpServletRequest request, String decryptedPayload) {
        RequestPayload payload = new RequestPayload();
        payload.body = JsonUtils.isJson(decryptedPayload) ? JsonUtils.parseTree(decryptedPayload) : null;
        if (payload.body == null) {
            payload.rawBody = decryptedPayload;
            log.debug("按旧 body 文本协议解析成功: uri={}, bodyLength={}",
                    request.getRequestURI(), decryptedPayload.length());
        } else {
            log.debug("按旧 body JSON 协议解析成功: uri={}", request.getRequestURI());
        }
        return payload;
    }

    /**
     * 优先从 query、表单、JSON body 中解析密文。
     */
    private EncryptedRequest resolveEncryptedPayload(HttpServletRequest request) {
        String encryptedPayload = request.getParameter(ENCRYPT_QUERY_PARAM);
        if (StringUtils.isNotBlank(encryptedPayload)) {
            log.debug("从 query 参数中检测到加密载荷: uri={}", request.getRequestURI());
            return new EncryptedRequest(normalizeEncryptedPayload(encryptedPayload), PayloadSource.QUERY);
        }
        encryptedPayload = request.getParameter(ENCRYPT_DATA_PARAM);
        if (StringUtils.isNotBlank(encryptedPayload)) {
            log.debug("从表单参数中检测到加密载荷: uri={}", request.getRequestURI());
            return new EncryptedRequest(normalizeEncryptedPayload(encryptedPayload), PayloadSource.BODY);
        }
        String contentType = request.getContentType();
        if (Strings.CI.startsWith(contentType, "application/x-www-form-urlencoded")) {
            log.debug("检测到 form-urlencoded 请求，尝试从 encryptData 读取密文: uri={}", request.getRequestURI());
            return new EncryptedRequest(normalizeEncryptedPayload(request.getParameter(ENCRYPT_DATA_PARAM)), PayloadSource.BODY);
        }
        String requestBody = normalizeEncryptedPayload(RequestUtils.getBody(request));
        if (StringUtils.isBlank(requestBody)) {
            return null;
        }
        if (JsonUtils.isJsonObject(requestBody)) {
            JsonNode bodyNode = JsonUtils.parseTree(requestBody);
            JsonNode encryptedDataNode = bodyNode == null ? null : bodyNode.get(ENCRYPTED_DATA_FIELD);
            if (encryptedDataNode != null && encryptedDataNode.isTextual()) {
                log.debug("从 JSON body 的 encryptedData 字段中检测到加密载荷: uri={}", request.getRequestURI());
                return new EncryptedRequest(normalizeEncryptedPayload(encryptedDataNode.asText()), PayloadSource.BODY);
            }
            JsonNode encQueryNode = bodyNode == null ? null : bodyNode.get(ENCRYPT_QUERY_PARAM);
            if (encQueryNode != null && encQueryNode.isTextual()) {
                log.debug("从 JSON body 的 _enc 字段中检测到加密载荷: uri={}", request.getRequestURI());
                return new EncryptedRequest(normalizeEncryptedPayload(encQueryNode.asText()), PayloadSource.QUERY);
            }
        }
        log.debug("将整个请求体视为密文处理: uri={}, bodyLength={}", request.getRequestURI(), requestBody.length());
        return new EncryptedRequest(requestBody, PayloadSource.BODY);
    }

    /**
     * 将解密后的 body 节点转换为字节数组，供后续请求链路重复读取。
     */
    private byte[] buildRequestBody(RequestPayload payload) {
        if (StringUtils.isNotBlank(payload.rawBody)) {
            return payload.rawBody.getBytes(StandardCharsets.UTF_8);
        }
        if (payload.body == null || payload.body.isNull()) {
            return new byte[0];
        }
        String bodyText = payload.body.isTextual() ? payload.body.asText() : payload.body.toString();
        if (StringUtils.isBlank(bodyText)) {
            return new byte[0];
        }
        return bodyText.getBytes(StandardCharsets.UTF_8);
    }

    /**
     * 将 JsonNode 参数映射转换为 Servlet 标准参数结构。
     */
    private Map<String, String[]> buildParameterMap(RequestPayload payload) {
        if ((payload.params == null || payload.params.isEmpty()) && !payload.replaceQueryParameters) {
            return Collections.emptyMap();
        }
        Map<String, String[]> result = new LinkedHashMap<>();
        if (payload.params != null) {
            payload.params.forEach((key, value) -> {
                if (value == null || value.isNull()) {
                    result.put(key, new String[]{null});
                } else if (value.isArray()) {
                    String[] values = new String[value.size()];
                    for (int i = 0; i < value.size(); i++) {
                        values[i] = convertNodeValue(value.get(i));
                    }
                    result.put(key, values);
                } else {
                    result.put(key, new String[]{convertNodeValue(value)});
                }
            });
        }
        result.remove(ENCRYPT_QUERY_PARAM);
        result.remove(ENCRYPT_DATA_PARAM);
        return result;
    }

    /**
     * 将 JsonNode 统一转换为字符串，保证框架参数绑定可直接复用。
     */
    private String convertNodeValue(JsonNode node) {
        if (node == null || node.isNull()) {
            return null;
        }
        if (node.isTextual() || node.isNumber() || node.isBoolean()) {
            return node.asText();
        }
        return node.toString();
    }

    /**
     * 按配置算法解密密文。
     */
    private String decryptValue(String encryptedValue, ApiEncryptProperties apiEncryptProperties) {
        String algorithm = apiEncryptProperties.getAlgorithm();
        log.debug("开始解密请求载荷: algorithm={}, payloadLength={}", algorithm, encryptedValue.length());
        switch (CryptEnums.getByDesc(algorithm)) {
            case AES:
                try {
                    return AESCoder.decrypt(encryptedValue, apiEncryptProperties.getRequestKey());
                } catch (Exception e) {
                    throw new CryptException(ErrorCodeCryptConstants.AES_DECRYPT_ERROR);
                }
            case SM4:
                try {
                    return new String(SM4Coder.decrypt(resolveSm4CipherText(encryptedValue),
                            Base64.decode(apiEncryptProperties.getSm4Key()),
                            apiEncryptProperties.getSm4Mode(),
                            resolveSm4Iv(apiEncryptProperties.getSm4Iv())), StandardCharsets.UTF_8);
                } catch (Exception e) {
                    throw new CryptException(ErrorCodeCryptConstants.SM4_DECRYPT_ERROR);
                }
            case RSA:
                try {
                    return RSACoder.decryptByPrivateKey(encryptedValue, apiEncryptProperties.getRequestKey());
                } catch (Exception e) {
                    throw new CryptException(ErrorCodeCryptConstants.RSA_DECRYPT_ERROR);
                }
            case SM2:
                try {
                    return new String(SM2Coder.decrypt(encryptedValue.getBytes(StandardCharsets.UTF_8),
                            apiEncryptProperties.getSm2PrivateKey(),
                            SM2Engine.Mode.C1C2C3), StandardCharsets.UTF_8);
                } catch (Exception e) {
                    throw new CryptException(ErrorCodeCryptConstants.SM2_DECRYPT_ERROR);
                }
            default:
                throw new IllegalArgumentException("不支持的加密算法：" + algorithm);
        }
    }

    /**
     * SM4 同时兼容十六进制和 Base64 密文。
     */
    private byte[] resolveSm4CipherText(String encryptedValue) {
        if (StringUtils.isBlank(encryptedValue)) {
            return new byte[0];
        }
        String trimValue = encryptedValue.trim();
        if (trimValue.matches("^[0-9a-fA-F]+$") && trimValue.length() % 2 == 0) {
            return Hex.decode(trimValue);
        }
        return Base64.decode(trimValue);
    }

    /**
     * 清理外围引号和空白，避免前端序列化差异导致解密失败。
     */
    private String normalizeEncryptedPayload(String encryptedPayload) {
        if (StringUtils.isBlank(encryptedPayload)) {
            return encryptedPayload;
        }
        String trimValue = encryptedPayload.trim();
        if (trimValue.length() >= 2 && trimValue.startsWith("\"") && trimValue.endsWith("\"")) {
            return trimValue.substring(1, trimValue.length() - 1);
        }
        return trimValue;
    }

    @Override
    public BufferedReader getReader() {
        return new BufferedReader(new InputStreamReader(this.getInputStream(), StandardCharsets.UTF_8));
    }

    @Override
    public int getContentLength() {
        return body.length;
    }

    @Override
    public long getContentLengthLong() {
        return body.length;
    }

    @Override
    public ServletInputStream getInputStream() {
        ByteArrayInputStream stream = new ByteArrayInputStream(body);
        return new ServletInputStream() {

            @Override
            public int read() {
                return stream.read();
            }

            @Override
            public int available() {
                return stream.available();
            }

            @Override
            public boolean isFinished() {
                return stream.available() == 0;
            }

            @Override
            public boolean isReady() {
                return true;
            }

            @Override
            public void setReadListener(ReadListener readListener) {
            }

        };
    }

    @Override
    public Map<String, String[]> getParameterMap() {
        return useParsedParameters() ? parameterMap : super.getParameterMap();
    }

    @Override
    public String[] getParameterValues(String name) {
        return useParsedParameters() ? parameterMap.get(name) : super.getParameterValues(name);
    }

    @Override
    public String getParameter(String name) {
        String[] values = getParameterValues(name);
        return values != null && values.length > 0 ? values[0] : null;
    }

    @Override
    public Enumeration<String> getParameterNames() {
        return useParsedParameters() ? new Vector<>(parameterMap.keySet()).elements() : super.getParameterNames();
    }

    /**
     * 解密后的 query 已经替换原请求。空表也算替换完成，避免再读出 {@code _enc}。
     */
    private boolean useParsedParameters() {
        return replaceQueryParameters || !parameterMap.isEmpty();
    }

    @Override
    public String getQueryString() {
        if (!useParsedParameters()) {
            return super.getQueryString();
        }
        if (parameterMap.isEmpty()) {
            return null;
        }
        StringBuilder queryBuilder = new StringBuilder();
        parameterMap.forEach((key, values) -> {
            if (values == null || values.length == 0) {
                appendQueryParam(queryBuilder, key, null);
                return;
            }
            for (String value : values) {
                appendQueryParam(queryBuilder, key, value);
            }
        });
        return queryBuilder.toString();
    }

    private void appendQueryParam(StringBuilder queryBuilder, String key, String value) {
        if (!queryBuilder.isEmpty()) {
            queryBuilder.append('&');
        }
        queryBuilder.append(URLEncoder.encode(key, StandardCharsets.UTF_8));
        if (value != null) {
            queryBuilder.append('=').append(URLEncoder.encode(value, StandardCharsets.UTF_8));
        }
    }

    private static class RequestPayload {

        public Map<String, JsonNode> params;

        public JsonNode body;

        public String rawBody;

        /**
         * GET 密文已解密。即使 {@link #params} 为空，也不再暴露原始 {@code _enc}。
         */
        public boolean replaceQueryParameters;

    }

    private enum PayloadSource {
        QUERY,
        BODY
    }

    private record EncryptedRequest(String payload, PayloadSource source) {

    }
}
