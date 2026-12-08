package io.github.portaldalaran.kalimdor.framework.web.encrypt.core.filter;

import io.github.portaldalaran.kalimdor.framework.commons.collection.CollectionUtils;
import io.github.portaldalaran.kalimdor.framework.commons.http.ServletUtils;
import io.github.portaldalaran.kalimdor.framework.core.config.WebProperties;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.web.base.core.filter.ApiRequestFilter;
import io.github.portaldalaran.kalimdor.framework.web.base.core.handler.GlobalExceptionHandler;
import io.github.portaldalaran.kalimdor.framework.web.encrypt.config.ApiEncryptProperties;
import io.github.portaldalaran.kalimdor.framework.web.encrypt.core.annotation.ApiEncryptIgnore;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;
import org.springframework.http.MediaType;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerExecutionChain;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import org.springframework.web.util.ServletRequestPathUtils;

import java.io.IOException;


/**
 * API 加密过滤器，处理全局请求解密与响应加密。
 *
 * @author aohee@163.com
 */
@Slf4j
public class ApiEncryptFilter extends ApiRequestFilter {

    /**
     * API 加解密配置。
     */
    private final ApiEncryptProperties apiEncryptProperties;

    /**
     * 用于解析请求映射并检查是否存在忽略注解。
     */
    private final RequestMappingHandlerMapping requestMappingHandlerMapping;

    /**
     * 过滤器内异常统一交给全局异常处理器兜底。
     */
    private final GlobalExceptionHandler globalExceptionHandler;

    /**
     * 路径排除规则匹配器。
     */
    private final AntPathMatcher antPathMatcher = new AntPathMatcher();

    public ApiEncryptFilter(WebProperties webProperties, ApiEncryptProperties apiEncryptProperties, RequestMappingHandlerMapping requestMappingHandlerMapping, GlobalExceptionHandler globalExceptionHandler) {
        super(webProperties);
        this.apiEncryptProperties = apiEncryptProperties;
        this.requestMappingHandlerMapping = requestMappingHandlerMapping;
        this.globalExceptionHandler = globalExceptionHandler;

        if (!Strings.CI.equalsAny(apiEncryptProperties.getAlgorithm(), "AES", "SM4", "RSA", "SM2")) {
            throw new IllegalArgumentException("不支持的加密算法：" + apiEncryptProperties.getAlgorithm());
        }
    }

    @Override
    @SuppressWarnings("NullableProblems")
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        if (!Boolean.TRUE.equals(apiEncryptProperties.getEnable())) {
            log.debug("API 加密过滤器未启用，直接放行: uri={}, method={}", request.getRequestURI(), request.getMethod());
            chain.doFilter(request, response);
            return;
        }

        boolean skipByRule = matchExcludeRule(request);
        boolean skipByAnnotation = hasApiEncryptIgnore(request);
        if (skipByRule || skipByAnnotation) {
            log.debug("命中 API 加密跳过条件: uri={}, method={}, skipByRule={}, skipByAnnotation={}",
                    request.getRequestURI(), request.getMethod(), skipByRule, skipByAnnotation);
            chain.doFilter(request, response);
            return;
        }

        ApiEncryptResponseWrapper responseWrapper = new ApiEncryptResponseWrapper(response);
        HttpServletRequest requestToUse = request;
        try {
            boolean shouldDecryptRequest = shouldDecryptRequest(request);
            if (log.isDebugEnabled()) {
                log.debug("进入 API 加密处理链: uri={}, method={}, shouldDecryptRequest={}, responseEncrypt=true",
                        request.getRequestURI(), request.getMethod(), shouldDecryptRequest);
            }
            if (shouldDecryptRequest) {
                requestToUse = new ApiDecryptRequestWrapper(request, apiEncryptProperties);
            }
            chain.doFilter(requestToUse, (HttpServletResponse) responseWrapper);
        } catch (Exception ex) {
            log.error("API 加密过滤器处理请求时出错: method={}, url={}, contentType={}, encryptHeader={}",
                    request.getMethod(),
                    buildRequestUrlForLog(request),
                    request.getContentType(),
                    request.getHeader(apiEncryptProperties.getHeader()),
                    ex);
            CommonResult<?> result = globalExceptionHandler.allExceptionHandler(request, ex);
            responseWrapper.reset();
            ServletUtils.writeJSON(responseWrapper, result);
        }

        boolean shouldSkipEncryptResponse = shouldSkipEncryptResponse(responseWrapper);
        if (log.isDebugEnabled()) {
            log.debug("响应加密决策完成: uri={}, method={}, shouldSkipEncryptResponse={}, contentType={}",
                    request.getRequestURI(), request.getMethod(), shouldSkipEncryptResponse, responseWrapper.getContentType());
        }
        if (shouldSkipEncryptResponse) {
            responseWrapper.writeOriginalBody();
        } else {
            responseWrapper.encrypt(apiEncryptProperties);
        }
    }

    /**
     * 覆盖父类逻辑，当前过滤器对所有路径生效。
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return false;
    }

    /**
     * 组装排障用请求地址：path + query。密文 query 过长时截断，避免刷屏。
     */
    private static String buildRequestUrlForLog(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String query = request.getQueryString();
        if (StringUtils.isBlank(query)) {
            return uri;
        }
        int maxQueryLen = 256;
        if (query.length() > maxQueryLen) {
            return uri + "?" + query.substring(0, maxQueryLen) + "...(len=" + query.length() + ")";
        }
        return uri + "?" + query;
    }

    /**
     * 请求携带加密 body、encryptData 或 GET 密文参数 `_enc` 时进入解密流程。
     */
    private boolean shouldDecryptRequest(HttpServletRequest request) {
        boolean hasEncryptedBody = hasEncryptedBody(request);
        boolean hasEncryptParam = StringUtils.isNotBlank(request.getParameter(ApiDecryptRequestWrapper.ENCRYPT_DATA_PARAM));
        boolean hasEncryptQuery = StringUtils.isNotBlank(request.getParameter(ApiDecryptRequestWrapper.ENCRYPT_QUERY_PARAM));
        if (log.isDebugEnabled()) {
            log.debug("请求解密判定: uri={}, method={}, hasEncryptedBody={}, hasEncryptParam={}, hasEncryptQuery={}",
                    request.getRequestURI(), request.getMethod(), hasEncryptedBody, hasEncryptParam, hasEncryptQuery);
        }
        return hasEncryptedBody || hasEncryptParam || hasEncryptQuery;
    }

    /**
     * 有请求体或携带加密标识头时，认为当前请求存在待解密载荷。
     */
    private boolean hasEncryptedBody(HttpServletRequest request) {
        boolean hasBody = request.getContentLengthLong() > 0;
        boolean hasEncryptHeader = StringUtils.isNotBlank(request.getHeader(apiEncryptProperties.getHeader()));
        return hasBody || hasEncryptHeader;
    }

    /**
     * 根据路径和 Content-Type 规则判断当前请求是否应跳过加解密。
     */
    private boolean matchExcludeRule(HttpServletRequest request) {
        String requestUri = request.getRequestURI();
        if (CollectionUtils.isAnyEmpty(apiEncryptProperties.getExcludeUrls())) {
            return matchExcludeContentType(request);
        }
        for (String excludeUrl : apiEncryptProperties.getExcludeUrls()) {
            if (antPathMatcher.match(excludeUrl, requestUri)) {
                log.debug("命中排除 URL 规则: uri={}, pattern={}", requestUri, excludeUrl);
                return true;
            }
        }
        return matchExcludeContentType(request);
    }

    /**
     * 按请求 Content-Type 判断是否跳过加解密。
     */
    private boolean matchExcludeContentType(HttpServletRequest request) {
        String contentType = request.getContentType();
        if (StringUtils.isBlank(contentType) || CollectionUtils.isAnyEmpty(apiEncryptProperties.getExcludeContentTypes())) {
            return false;
        }
        boolean matched = apiEncryptProperties.getExcludeContentTypes().stream()
                .filter(StringUtils::isNotBlank)
                .anyMatch(excludeType -> Strings.CI.startsWith(contentType, excludeType));
        if (matched) {
            log.debug("命中排除 Content-Type 规则: uri={}, contentType={}", request.getRequestURI(), contentType);
        }
        return matched;
    }

    /**
     * 检查请求对应的 Controller/方法是否标注了 {@link ApiEncryptIgnore}。
     */
    @SuppressWarnings("PatternVariableCanBeUsed")
    private boolean hasApiEncryptIgnore(HttpServletRequest request) {
        try {
            if (!ServletRequestPathUtils.hasParsedRequestPath(request)) {
                ServletRequestPathUtils.parseAndCache(request);
            }

            HandlerExecutionChain mappingHandler = requestMappingHandlerMapping.getHandler(request);
            if (mappingHandler == null) {
                return false;
            }
            Object handler = mappingHandler.getHandler();
            if (handler instanceof HandlerMethod) {
                HandlerMethod handlerMethod = (HandlerMethod) handler;
                ApiEncryptIgnore annotation = handlerMethod.getMethodAnnotation(ApiEncryptIgnore.class);
                if (annotation == null) {
                    annotation = handlerMethod.getBeanType().getAnnotation(ApiEncryptIgnore.class);
                }
                if (annotation != null) {
                    log.debug("命中 @ApiEncryptIgnore，跳过当前请求加解密: uri={}, handler={}.{}",
                            request.getRequestURI(),
                            handlerMethod.getBeanType().getSimpleName(),
                            handlerMethod.getMethod().getName());
                }
                return annotation != null;
            }
        } catch (Exception e) {
            log.error("[hasApiEncryptIgnore][url({}/{}) 获取 @ApiEncryptIgnore 注解失败]", request.getRequestURI(), request.getMethod(), e);
        }
        return false;
    }

    /**
     * 文件下载、流式响应等场景不适合统一加密，避免破坏协议语义。
     */
    private boolean shouldSkipEncryptResponse(ApiEncryptResponseWrapper responseWrapper) {
        String contentDisposition = responseWrapper.getHeader("Content-Disposition");
        if (StringUtils.isNotBlank(contentDisposition)) {
            log.debug("响应包含 Content-Disposition，跳过加密: contentDisposition={}", contentDisposition);
            return true;
        }
        String contentType = responseWrapper.getContentType();
        if (StringUtils.isBlank(contentType)) {
            return false;
        }
        boolean matched = Strings.CI.startsWithAny(contentType,
                MediaType.APPLICATION_OCTET_STREAM_VALUE,
                MediaType.MULTIPART_FORM_DATA_VALUE,
                MediaType.TEXT_EVENT_STREAM_VALUE);
        if (matched) {
            log.debug("响应命中跳过加密 Content-Type: contentType={}", contentType);
        }
        return matched;
    }

}
