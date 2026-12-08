package io.github.portaldalaran.kalimdor.framework.commons.http;

import com.google.common.base.Joiner;
import com.google.common.base.Objects;
import com.google.common.base.Strings;
import io.github.portaldalaran.kalimdor.framework.commons.text.StringConstants;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * Request工具类
 *
 * @author aohee@163.com
 */
@Slf4j
public class RequestUtils {

    /**
     * 工具类防止被初始化
     */
    private RequestUtils() {
    }

    /**
     * 从当前线程中获取Request
     */
    public static HttpServletRequest getRequest() {
        return ((ServletRequestAttributes) java.util.Objects.requireNonNull(RequestContextHolder.getRequestAttributes())).getRequest();
    }

    /**
     * 获取ContextPath路径
     */
    public static String getContextPath() {
        return getRequest().getContextPath();
    }

    /**
     * 获取服务器地址
     */
    public static String getServerUrl() {
        return getScheme() + "://" + getHost() + (getPort() == null ? "" : (":" + getPort()));
    }

    /**
     * 获取服务器地址
     */
    public static String getServerAndContextUrl() {
        HttpServletRequest request = getRequest();
        return getScheme() + "://" + getHost() + (getPort() == null ? "" : (":" + getPort())) +
                request.getContextPath();
    }

    /**
     * 获取争取的Scheme
     */
    public static String getScheme() {
        HttpServletRequest request = getRequest();
        String scheme = request.getHeader("X-Forwarded-Proto");
        if (Strings.isNullOrEmpty(scheme)) {
            scheme = request.getHeader("X-Forward-Proto");
        }
        if (Strings.isNullOrEmpty(scheme)) {
            scheme = request.getScheme();
        }
        return scheme;
    }

    /**
     * 获取请求的真实的Port
     */
    public static String getPort() {
        HttpServletRequest request = getRequest();
        String port = request.getHeader("X-Forwarded-Port");
        if (Strings.isNullOrEmpty(port)) {
            port = request.getHeader("X-Forward-Port");
        }
        if (Strings.isNullOrEmpty(port)) {
            port = String.valueOf(request.getServerPort());
        }
        String scheme = getScheme();
        // 需不需要增加端口
        if ((Objects.equal(scheme, "http") && Objects.equal(port, "80")) ||
                (Objects.equal(scheme, "https") && Objects.equal(port, "443"))) {
            port = null;
        }
        return port;
    }

    /**
     * 获取请求的真实的serverName
     */
    public static String getHost() {
        HttpServletRequest request = getRequest();
        String host = request.getHeader("X-Forwarded-Host");
        if (Strings.isNullOrEmpty(host)) {
            host = request.getHeader("X-Forward-Host");
        }
        if (Strings.isNullOrEmpty(host)) {
            host = request.getServerName();
        }
        return host;
    }


    public static String getIp() {
        HttpServletRequest request = getRequest();
        String ip = request.getHeader("X-Forwarded-for");
        if (Strings.isNullOrEmpty(ip)) {
            ip = request.getHeader("X-Forward-for");
        }
        if (Strings.isNullOrEmpty(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    /**
     * 获取当前请求的请求体内容
     *
     * @return 请求体内容字符串
     */
    public static String getBody() {
        return getBody(getRequest());
    }

    /**
     * 获取当前请求的请求体内容
     *
     * @return 请求体内容字符串
     */
    public static String getBody(HttpServletRequest request) {
        try {
            // 使用BufferedReader读取输入流
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(request.getInputStream(), StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining(System.lineSeparator()));
            }
        } catch (IOException e) {
            log.error("Failed to read request body", e);
            return "";
        }
    }

    public static Map<String, String> getParamMap(HttpServletRequest request) {
        Map<String, String> params = new HashMap<>();
        for (Map.Entry<String, String[]> entry : request.getParameterMap().entrySet()) {
            params.put(entry.getKey(), Joiner.on(StringConstants.COMMA).join(entry.getValue()));
        }
        return params;
    }
}

