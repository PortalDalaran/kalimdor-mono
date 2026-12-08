package io.github.portaldalaran.kalimdor.framework.commons.http;

import lombok.SneakyThrows;
import org.apache.hc.client5.http.ClientProtocolException;
import org.apache.hc.client5.http.async.methods.SimpleHttpRequest;
import org.apache.hc.client5.http.async.methods.SimpleHttpResponse;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.entity.UrlEncodedFormEntity;
import org.apache.hc.client5.http.impl.async.CloseableHttpAsyncClient;
import org.apache.hc.client5.http.impl.async.HttpAsyncClients;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.HttpStatus;
import org.apache.hc.core5.http.Method;
import org.apache.hc.core5.http.NameValuePair;
import org.apache.hc.core5.http.io.HttpClientResponseHandler;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.http.message.BasicNameValuePair;
import org.apache.hc.core5.net.URIBuilder;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.Future;

/**
 * HttpClient5
 *
 * @author aohee@163.com
 */
public class HttpClient5Utils {
    private static PoolingHttpClientConnectionManager cm;
    private static final String EMPTY_STR = "";

    private static void init() {
        if (cm == null) {
            cm = new PoolingHttpClientConnectionManager();
            // 整个连接池最大连接数
            cm.setMaxTotal(50);
            // 每路由最大连接数，默认值是2
            cm.setDefaultMaxPerRoute(5);
        }
    }

    /**
     * 通过连接池获取HttpClient
     *
     * @return CloseableHttpClient
     */
    private static CloseableHttpClient getHttpClient() {
        init();
        return HttpClients.custom().setConnectionManager(cm).build();
    }

    /**
     * @param url 请求地址
     */
    @SneakyThrows
    public static String httpGetRequest(String url) {
        try (CloseableHttpClient httpclient = getHttpClient()) {
            HttpGet httpGet = new HttpGet(url);
            return httpclient.execute(httpGet, getResponseHandler());
        }
    }

    private static HttpClientResponseHandler<String> getResponseHandler() {
        return response -> {
            final int status = response.getCode();
            if (status >= HttpStatus.SC_SUCCESS && status < HttpStatus.SC_REDIRECTION) {
                HttpEntity entity = response.getEntity();
                return Objects.nonNull(entity) ? EntityUtils.toString(entity) : null;
            } else {
                throw new ClientProtocolException("Unexpected response status: " + status);
            }
        };
    }

    @SneakyThrows
    public static String httpGetRequest(String url, Map<String, Object> params) {
        return httpGetRequest(url, new HashMap<>(0), params);
    }

    @SneakyThrows
    public static String httpGetRequest(String url, Map<String, Object> headers, Map<String, Object> params) {
        try (CloseableHttpClient httpclient = getHttpClient()) {
            URIBuilder ub = new URIBuilder();
            ub.setPath(url);

            List<NameValuePair> pairs = covertParams(params);
            ub.setParameters(pairs);

            HttpGet httpGet = new HttpGet(ub.build());
            for (Map.Entry<String, Object> param : headers.entrySet()) {
                httpGet.addHeader(param.getKey(), String.valueOf(param.getValue()));
            }
            return httpclient.execute(httpGet, getResponseHandler());
        }
    }

    @SneakyThrows
    public static String httpPostRequest(String url) {
        return httpPostRequest(url, new HashMap<>(0), new HashMap<>(0));
    }

    @SneakyThrows
    public static String httpPostRequest(String url, Map<String, Object> params) {
        return httpPostRequest(url, new HashMap<>(0), params);
    }

    @SneakyThrows
    public static String httpPostRequest(String url, Map<String, Object> headers, Map<String, Object> params) {
        try (CloseableHttpClient httpclient = getHttpClient()) {
            HttpPost httpPost = new HttpPost(url);

            for (Map.Entry<String, Object> param : headers.entrySet()) {
                httpPost.addHeader(param.getKey(), String.valueOf(param.getValue()));
            }

            List<NameValuePair> pairs = covertParams(params);
            httpPost.setEntity(new UrlEncodedFormEntity(pairs, StandardCharsets.UTF_8));
            return httpclient.execute(httpPost, getResponseHandler());

        }
    }

    @SneakyThrows
    public static String httpPostRequest(String url, Map<String, Object> headers, String body) {
        try (CloseableHttpClient httpclient = getHttpClient()) {
            HttpPost httpPost = new HttpPost(url);

            for (Map.Entry<String, Object> param : headers.entrySet()) {
                httpPost.addHeader(param.getKey(), String.valueOf(param.getValue()));
            }
            httpPost.setEntity(new StringEntity(body, StandardCharsets.UTF_8));
            return httpclient.execute(httpPost, getResponseHandler());

        }
    }

    private static List<NameValuePair> covertParams(Map<String, Object> params) {
        if (Objects.isNull(params)) {
            return new ArrayList<>();
        }
        List<NameValuePair> pairs = new ArrayList<>();
        for (Map.Entry<String, Object> param : params.entrySet()) {
            pairs.add(new BasicNameValuePair(param.getKey(), String.valueOf(param.getValue())));
        }
        return pairs;
    }

    /**
     * 简单示例，
     * <a href="https://hc.apache.org/httpcomponents-client-5.2.x/quickstart.html">现多参考</a>
     *
     * @param url 请求地址
     * @return String
     */
    @SneakyThrows
    public static String httpGetAsyncRequest(String url, Map<String, Object> headers, Map<String, Object> params) {
        try (CloseableHttpAsyncClient httpclient = HttpAsyncClients.createDefault()) {
            httpclient.start();
            URIBuilder ub = new URIBuilder();
            ub.setPath(url);

            List<NameValuePair> pairs = covertParams(params);
            ub.setParameters(pairs);

            SimpleHttpRequest request = SimpleHttpRequest.create(Method.GET, ub.build());
            for (Map.Entry<String, Object> param : headers.entrySet()) {
                request.addHeader(param.getKey(), String.valueOf(param.getValue()));
            }

            Future<SimpleHttpResponse> future = httpclient.execute(request, null);
            // and wait until response is received
            SimpleHttpResponse response = future.get();
            return response.getBody().toString();
        }
    }
}
