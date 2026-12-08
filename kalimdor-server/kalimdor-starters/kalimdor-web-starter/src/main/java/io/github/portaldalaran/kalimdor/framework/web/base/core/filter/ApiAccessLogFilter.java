package io.github.portaldalaran.kalimdor.framework.web.base.core.filter;

import com.fasterxml.jackson.databind.JsonNode;
import io.github.portaldalaran.kalimdor.framework.commons.exception.ExceptionUtils;
import io.github.portaldalaran.kalimdor.framework.commons.http.RequestUtils;
import io.github.portaldalaran.kalimdor.framework.commons.http.ServletUtils;
import io.github.portaldalaran.kalimdor.framework.commons.json.JsonUtils;
import io.github.portaldalaran.kalimdor.framework.commons.monitor.TracerUtils;
import io.github.portaldalaran.kalimdor.framework.core.annotation.AccessLog;
import io.github.portaldalaran.kalimdor.framework.core.api.logger.AccessLogCommonApi;
import io.github.portaldalaran.kalimdor.framework.core.api.logger.dto.AccessLogCreateReqDTO;
import io.github.portaldalaran.kalimdor.framework.core.config.WebProperties;
import io.github.portaldalaran.kalimdor.framework.core.constant.ErrorCodeGlobalConstants;
import io.github.portaldalaran.kalimdor.framework.core.enums.MethodEnum;
import io.github.portaldalaran.kalimdor.framework.core.helper.AuthenticationHolder;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.method.HandlerMethod;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static io.github.portaldalaran.kalimdor.framework.commons.json.JsonUtils.toJsonString;
import static io.github.portaldalaran.kalimdor.framework.web.base.interceptor.ApiAccessLogInterceptor.ATTRIBUTE_HANDLER_METHOD;

/**
 * API 访问日志 Filter
 * 目的：记录 API 访问日志到数据库中
 *
 * @author aohee@163.com
 */
@Slf4j
public class ApiAccessLogFilter extends ApiRequestFilter {

    private static final String[] SANITIZE_KEYS = new String[]{"password", "token", "accessToken", "refreshToken"};

    private final String applicationName;

    private final AccessLogCommonApi accessLogApi;

    public ApiAccessLogFilter(WebProperties webProperties, String applicationName, AccessLogCommonApi accessLogApi) {
        super(webProperties);
        this.applicationName = applicationName;
        this.accessLogApi = accessLogApi;
    }

    @Override
    @SuppressWarnings("NullableProblems")
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        // 获得开始时间
        LocalDateTime beginTime = LocalDateTime.now();
        // 提前获得参数，避免 XssFilter 过滤处理
        Map<String, String> queryString = RequestUtils.getParamMap(request);
        String requestBody = ServletUtils.isJsonRequest(request) ? RequestUtils.getBody(request) : null;

        try {
            // 继续过滤器
            filterChain.doFilter(request, response);
            // 正常执行，记录日志
            createApiAccessLog(request, beginTime, queryString, requestBody, null);
        } catch (Exception ex) {
            // 异常执行，记录日志
            createApiAccessLog(request, beginTime, queryString, requestBody, ex);
            throw ex;
        }
    }

    private void createApiAccessLog(HttpServletRequest request, LocalDateTime beginTime,
                                    Map<String, String> queryString, String requestBody, Exception ex) {
        AccessLogCreateReqDTO accessLog = new AccessLogCreateReqDTO();
        try {
            boolean enable = buildApiAccessLog(accessLog, request, beginTime, queryString, requestBody, ex);
            if (!enable) {
                return;
            }
            accessLogApi.createAccessLogAsync(accessLog);
        } catch (Throwable th) {
            log.error("[createAccessLog][url({}) log({}) 发生异常]", request.getRequestURI(), toJsonString(accessLog), th);
        }
    }

    private boolean buildApiAccessLog(AccessLogCreateReqDTO accessLog, HttpServletRequest request, LocalDateTime beginTime,
                                      Map<String, String> queryString, String requestBody, Exception ex) {
        // 判断：是否要记录操作日志
        HandlerMethod handlerMethod = (HandlerMethod) request.getAttribute(ATTRIBUTE_HANDLER_METHOD);
        AccessLog accessLogAnnotation = null;
        if (handlerMethod != null) {
            accessLogAnnotation = handlerMethod.getMethodAnnotation(AccessLog.class);
            if (accessLogAnnotation != null && !accessLogAnnotation.enable()) {
                return false;
            }
        }

        // 处理用户信息
        accessLog.setUserId(AuthenticationHolder.getLoginUserId(request))
                .setUserType(AuthenticationHolder.getLoginUserType(request));
        // 设置访问结果
        CommonResult<?> result = AuthenticationHolder.getCommonResult(request);
        if (result != null) {
            accessLog.setResultCode(result.getCode()).setResultMsg(result.getMsg());
        } else if (ex != null) {
            accessLog.setResultCode(ErrorCodeGlobalConstants.INTERNAL_SERVER_ERROR.getCode())
                    .setResultMsg(ExceptionUtils.getRootCauseMessage(ex));
        } else {
            accessLog.setResultCode(ErrorCodeGlobalConstants.SUCCESS.getCode()).setResultMsg("");
        }
        // 设置请求字段
        accessLog.setTraceId(TracerUtils.getTraceId()).setApplicationName(applicationName)
                .setRequestUrl(request.getRequestURI()).setRequestMethod(request.getMethod())
                .setUserAgent(ServletUtils.getUserAgent(request)).setUserIp(RequestUtils.getIp());
        String[] sanitizeKeys = accessLogAnnotation != null ? accessLogAnnotation.sanitizeKeys() : null;
        boolean requestEnable = accessLogAnnotation != null ? accessLogAnnotation.requestEnable() : Boolean.TRUE;
        // 默认记录，所以判断 !false
        if (requestEnable) {
            Map<String, Object> requestParams = new HashMap<>();
            requestParams.put("query", sanitizeMap(queryString, sanitizeKeys));
            requestParams.put("body", sanitizeJson(requestBody, sanitizeKeys));
            accessLog.setRequestParams(toJsonString(requestParams));
        }
        boolean responseEnable = accessLogAnnotation != null ? accessLogAnnotation.responseEnable() : Boolean.FALSE;
        // 默认不记录，默认强制要求 true
        if (responseEnable) {
            accessLog.setResponseBody(sanitizeJson(result, sanitizeKeys));
        }

        // 持续时间
        accessLog.setBeginTime(beginTime).setEndTime(LocalDateTime.now())
                .setDuration((int) ChronoUnit.MILLIS.between(accessLog.getBeginTime(), accessLog.getEndTime()));

        // 操作模块
        if (handlerMethod != null) {
            String operateModule = accessLogAnnotation != null && StringUtils.isNotBlank(accessLogAnnotation.operateModule())
                    ? accessLogAnnotation.operateModule() : null;
            String operateName = accessLogAnnotation != null && StringUtils.isNotBlank(accessLogAnnotation.operateName()) ?
                    accessLogAnnotation.operateName() : null;
            MethodEnum operateType = accessLogAnnotation != null && accessLogAnnotation.operateType().length > 0 ?
                    accessLogAnnotation.operateType()[0] : parseOperateLogType(request);

            if (StringUtils.isBlank(operateName)) {
                operateName = operateType.desc();
            }
            accessLog.setOperateModule(operateModule).setOperateName(operateName).setOperateType(operateType.code());
        }
        return true;
    }

    // ========== 解析 @ApiAccessLog 注解  ==========
    private static MethodEnum parseOperateLogType(HttpServletRequest request) {
        RequestMethod requestMethod = RequestMethod.resolve(request.getMethod());
        if (requestMethod == null) {
            return MethodEnum.OTHER;
        }
        switch (requestMethod) {
            case GET:
                return MethodEnum.GET;
            case POST:
                return MethodEnum.SAVE;
            case PUT:
                return MethodEnum.MODIFY;
            case DELETE:
                return MethodEnum.REMOVE;
            default:
                return MethodEnum.OTHER;
        }
    }

    // ========== 请求和响应的脱敏逻辑，移除类似 password、token 等敏感字段 ==========

    private static String sanitizeMap(Map<String, ?> map, String[] sanitizeKeys) {
        if (Objects.isNull(map) || map.isEmpty()) {
            return null;
        }
        if (sanitizeKeys != null) {
            for (String key : sanitizeKeys) {
                map.remove(key);
            }
        }
        for (String key : SANITIZE_KEYS) {
            map.remove(key);
        }
        return JsonUtils.toJsonString(map);
    }

    private static String sanitizeJson(String jsonString, String[] sanitizeKeys) {
        if (StringUtils.isBlank(jsonString)) {
            return null;
        }
        try {
            JsonNode rootNode = JsonUtils.parseTree(jsonString);
            sanitizeJson(rootNode, sanitizeKeys);
            return JsonUtils.toJsonString(rootNode);
        } catch (Exception e) {
            // 脱敏失败的情况下，直接忽略异常，避免影响用户请求
            log.error("[sanitizeJson][脱敏({}) 发生异常]", jsonString, e);
            return jsonString;
        }
    }

    private static String sanitizeJson(CommonResult<?> commonResult, String[] sanitizeKeys) {
        if (commonResult == null) {
            return null;
        }
        String jsonString = toJsonString(commonResult);
        try {
            JsonNode rootNode = JsonUtils.parseTree(jsonString);
            sanitizeJson(rootNode.get("data"), sanitizeKeys); // 只处理 data 字段，不处理 code、msg 字段，避免错误被脱敏掉
            return JsonUtils.toJsonString(rootNode);
        } catch (Exception e) {
            // 脱敏失败的情况下，直接忽略异常，避免影响用户请求
            log.error("[sanitizeJson][脱敏({}) 发生异常]", jsonString, e);
            return jsonString;
        }
    }

    private static void sanitizeJson(JsonNode node, String[] sanitizeKeys) {
        // 情况一：数组，遍历处理
        if (node.isArray()) {
            for (JsonNode childNode : node) {
                sanitizeJson(childNode, sanitizeKeys);
            }
            return;
        }
        // 情况二：非 Object，只是某个值，直接返回
        if (!node.isObject()) {
            return;
        }
        //  情况三：Object，遍历处理
        Iterator<Map.Entry<String, JsonNode>> iterator = node.properties().iterator();
        List<String> inputSanitizeKeysList = Arrays.asList(sanitizeKeys);
        List<String> staticSanitizeKeysList = Arrays.asList(SANITIZE_KEYS);
        while (iterator.hasNext()) {
            Map.Entry<String, JsonNode> entry = iterator.next();
            if (inputSanitizeKeysList.contains(entry.getKey())
                    || staticSanitizeKeysList.contains(entry.getKey())) {
                iterator.remove();
                continue;
            }
            sanitizeJson(entry.getValue(), sanitizeKeys);
        }
    }

}
