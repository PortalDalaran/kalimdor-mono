package io.github.portaldalaran.kalimdor.framework.commons.http;

import io.github.portaldalaran.kalimdor.framework.commons.collection.MapUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/**
 * Http 工具类
 *
 * @author aohee@163.com
 */
public class HttpContextUtils {

    /**
     * 针对ClassPath路径的伪协议前缀（兼容Spring）: "classpath:"
     */
    public static final String CLASSPATH_URL_PREFIX = "classpath:";
    /**
     * URL 前缀表示文件: "file:"
     */
    public static final String FILE_URL_PREFIX = "file:";
    /**
     * URL 前缀表示jar: "jar:"
     */
    public static final String JAR_URL_PREFIX = "jar:";
    /**
     * URL 前缀表示war: "war:"
     */
    public static final String WAR_URL_PREFIX = "war:";
    /**
     * URL 协议表示文件: "file"
     */
    public static final String URL_PROTOCOL_FILE = "file";
    /**
     * URL 协议表示Jar文件: "jar"
     */
    public static final String URL_PROTOCOL_JAR = "jar";
    /**
     * URL 协议表示zip文件: "zip"
     */
    public static final String URL_PROTOCOL_ZIP = "zip";
    /**
     * URL 协议表示WebSphere文件: "wsjar"
     */
    public static final String URL_PROTOCOL_WSJAR = "wsjar";
    /**
     * URL 协议表示JBoss zip文件: "vfszip"
     */
    public static final String URL_PROTOCOL_VFSZIP = "vfszip";
    /**
     * URL 协议表示JBoss文件: "vfsfile"
     */
    public static final String URL_PROTOCOL_VFSFILE = "vfsfile";
    /**
     * URL 协议表示JBoss VFS资源: "vfs"
     */
    public static final String URL_PROTOCOL_VFS = "vfs";
    /**
     * Jar路径以及内部文件路径的分界符: "!/"
     */
    public static final String JAR_URL_SEPARATOR = "!/";
    /**
     * WAR路径及内部文件路径分界符
     */
    public static final String WAR_URL_SEPARATOR = "*/";

    public static HttpServletRequest getHttpServletRequest() {
        return ((ServletRequestAttributes) Objects.requireNonNull(RequestContextHolder.getRequestAttributes())).getRequest();
    }

    public static HttpServletResponse getHttpServletResponse() {
        return ((ServletRequestAttributes) Objects.requireNonNull(RequestContextHolder.getRequestAttributes())).getResponse();
    }

    public static boolean isAjax() {
        HttpServletRequest httpRequest = HttpContextUtils.getHttpServletRequest();
        String requestHeader = httpRequest.getHeader("X-Requested-With");
        return "XMLHttpRequest".equals(requestHeader);
    }

    /**
     * 检测是否https
     *
     * @param url URL
     * @return 是否https
     */
    public static boolean isHttps(String url) {
        return Strings.CI.startsWith(url, "https:");
    }

    /**
     * 检测是否http
     *
     * @param url URL
     * @return 是否http
     * @since 5.3.8
     */
    public static boolean isHttp(String url) {
        return Strings.CI.startsWith(url, "http:");
    }


    /**
     * 从流中获取raw包的参数
     */
    public static String readRaw(HttpServletRequest request) {
        ByteArrayOutputStream outSteam = new ByteArrayOutputStream();
        InputStream inputStream = null;
        String result = "";
        try {
            inputStream = request.getInputStream();
            byte[] buffer = new byte[1024];

            int len;
            while ((len = inputStream.read(buffer)) != -1) {
                outSteam.write(buffer, 0, len);
            }

            result = outSteam.toString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                outSteam.close();
                assert inputStream != null;
                inputStream.close();
            } catch (Exception ignored) {

            }
        }
        return result;
    }


    /**
     * 编码 URL 参数
     *
     * @param value 参数
     * @return 编码后的参数
     */
    public static String encodeUtf8(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    public static String removeUrlQuery(String url) {
        if (StringUtils.isBlank(url) || !url.contains("?")) {
            return url;
        }
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(url);
        URI redirectUri;
        try {
            // assume it's encoded to start with (if it came in over the wire)
            redirectUri = builder.build(true).toUri();
        } catch (Exception e) {
            // ... but allow client registrations to contain hard-coded non-encoded values
            redirectUri = builder.build().toUri();
            builder = UriComponentsBuilder.fromUri(redirectUri);
        }
        // 移除 query、fragment
        builder.query(null);
        builder.fragment(null);
        return builder.build().toString();
    }

    private String append(String base, Map<String, ?> query, boolean fragment) {
        return append(base, query, null, fragment);
    }

    /**
     * 拼接 URL
     * <p>
     * copy from Spring Security OAuth2 的 AuthorizationEndpoint 类的 append 方法
     *
     * @param base     基础 URL
     * @param query    查询参数
     * @param keys     query 的 key，对应的原本的 key 的映射。例如说 query 里有个 key 是 xx，实际它的 key 是 extra_xx，则通过 keys 里添加这个映射
     * @param fragment URL 的 fragment，即拼接到 # 中
     * @return 拼接后的 URL
     */
    public static String append(String base, Map<String, ?> query, Map<String, String> keys, boolean fragment) {
        UriComponentsBuilder template = UriComponentsBuilder.newInstance();
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(base);
        URI redirectUri;
        try {
            // assume it's encoded to start with (if it came in over the wire)
            redirectUri = builder.build(true).toUri();
        } catch (Exception e) {
            // ... but allow client registrations to contain hard-coded non-encoded values
            redirectUri = builder.build().toUri();
            builder = UriComponentsBuilder.fromUri(redirectUri);
        }
        template.scheme(redirectUri.getScheme()).port(redirectUri.getPort()).host(redirectUri.getHost())
                .userInfo(redirectUri.getUserInfo()).path(redirectUri.getPath());

        if (fragment) {
            StringBuilder values = new StringBuilder();
            if (redirectUri.getFragment() != null) {
                String append = redirectUri.getFragment();
                values.append(append);
            }
            for (String key : query.keySet()) {
                if (!values.isEmpty()) {
                    values.append("&");
                }
                String name = key;
                if (keys != null && keys.containsKey(key)) {
                    name = keys.get(key);
                }
                values.append(name).append("={").append(key).append("}");
            }
            if (!values.isEmpty()) {
                template.fragment(values.toString());
            }
            UriComponents encoded = template.build().expand(query).encode();
            builder.fragment(encoded.getFragment());
        } else {
            for (String key : query.keySet()) {
                String name = key;
                if (keys != null && keys.containsKey(key)) {
                    name = keys.get(key);
                }
                template.queryParam(name, "{" + key + "}");
            }
            template.fragment(redirectUri.getFragment());
            UriComponents encoded = template.build().expand(query).encode();
            builder.query(encoded.getQuery());
        }
        return builder.build().toUriString();
    }

    public static String[] obtainBasicAuthorization(HttpServletRequest request) {
        String clientId;
        String clientSecret;
        // 先从 Header 中获取
        String authorization = request.getHeader("Authorization");

        authorization = authorization.substring(authorization.lastIndexOf("Basic ") + "Basic ".length());
        if (StringUtils.isNotBlank(authorization)) {
            authorization = new String(Base64.decodeBase64(authorization));

            clientId = authorization.substring(0, authorization.indexOf(":"));
            clientSecret = authorization.substring(authorization.indexOf(":") + 1);
            // 再从 Param 中获取
        } else {
            clientId = request.getParameter("client_id");
            clientSecret = request.getParameter("client_secret");
        }

        // 如果两者非空，则返回
        if (StringUtils.isNotBlank(clientId) && StringUtils.isNotBlank(clientSecret)) {
            return new String[]{clientId, clientSecret};
        }
        return null;
    }

    /**
     * 将URL参数解析为Map（也可以解析Post中的键值对参数）
     *
     * @param paramsStr 参数字符串（或者带参数的Path）
     * @param charset   字符集
     * @return 参数Map
     * @since 5.2.6
     */
    public static Map<String, String> decodeParamMap(String paramsStr, Charset charset) {
        String queryStr = paramsStr;
        // 去掉Path部分
        int pathEndPos = queryStr.indexOf('?');
        if (pathEndPos > -1) {
            queryStr = StringUtils.substring(queryStr, pathEndPos + 1);
            if (StringUtils.isBlank(queryStr)) {
                return new HashMap<>();
            }
        } else if (Strings.CI.startsWith(queryStr, "http://") || Strings.CI.startsWith(queryStr, "https://")) {
            // issue#IBRVE4 用户传入只有URL，没有param部分，返回空
            return new HashMap<>();
        }

        final Map<String, String> queryMap = doParse(queryStr, charset);
        if (MapUtils.isEmpty(queryMap)) {
            return new HashMap<>();
        }
        return queryMap;
    }


    /**
     * 解析URL中的查询字符串
     *
     * @param queryStr 查询字符串，类似于key1=v1&amp;key2=&amp;key3=v3
     * @param charset  decode编码，null表示不做decode
     * @return this
     * @since 5.5.8
     */
    private static Map<String, String> doParse(String queryStr, Charset charset) {
        Map<String, String> queryMap = new TreeMap<>();
        final int len = queryStr.length();
        String name = null;
        // 未处理字符开始位置
        int pos = 0;
        // 未处理字符结束位置
        int i;
        // 当前字符
        char c;
        for (i = 0; i < len; i++) {
            c = queryStr.charAt(i);
            switch (c) {
                case '=':
                    if (null == name) {
                        // name可以是""
                        name = queryStr.substring(pos, i);
                        // 开始位置从分节符后开始
                        pos = i + 1;
                    }
                    // 当=不作为分界符时，按照普通字符对待
                    break;
                case '&':
                    addParam(queryMap, name, queryStr.substring(pos, i), charset);
                    name = null;
                    if (i + 4 < len && "amp;".equals(queryStr.substring(i + 1, i + 5))) {
                        i += 4;
                    }
                    // 开始位置从分节符后开始
                    pos = i + 1;
                    break;
            }
        }

        // 处理结尾
        addParam(queryMap, name, queryStr.substring(pos, i), charset);

        return queryMap;
    }

    /**
     * 将键值对加入到值为List类型的Map中,，情况如下：
     * <pre>
     *     1、key和value都不为null，类似于 "a=1"或者"=1"，直接put
     *     2、key不为null，value为null，类似于 "a="，值传""
     *     3、key为null，value不为null，类似于 "1"
     *     4、key和value都为null，忽略之，比如&&
     * </pre>
     *
     * @param key     key，为null则value作为key
     * @param value   value，为null且key不为null时传入""
     * @param charset 编码
     */
    private static void addParam(Map<String, String> queryMap, String key, String value, Charset charset) {
        if (null != key) {
            final String actualKey = URLDecoder.decode(key, charset);
            queryMap.put(actualKey, URLDecoder.decode(value, charset));
        } else if (null != value) {
            // name为空，value作为name，value赋值null
            queryMap.put(URLDecoder.decode(value, charset), null);
        }
    }
}