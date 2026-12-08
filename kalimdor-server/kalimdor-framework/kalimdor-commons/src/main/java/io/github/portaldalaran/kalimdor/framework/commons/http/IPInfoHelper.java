package io.github.portaldalaran.kalimdor.framework.commons.http;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.type.TypeReference;
import io.github.portaldalaran.kalimdor.framework.commons.json.JsonUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * IP信息帮助类
 * 从ip.taobao.com取IP信息
 *
 * @author aohee@163.com
 */
@Slf4j
public class IPInfoHelper {

    public static final String IP_URL = "http://ip.taobao.com/outGetIpInfo.php?ip=";

    public static String getIpAddr(HttpServletRequest request) {
        String xip = request.getHeader("X-Real-IP");
        String xFor = request.getHeader("X-Forwarded-For");
        if (StringUtils.isNotEmpty(xFor) && !"unKnown".equalsIgnoreCase(xFor)) {
            //多次反向代理后会有多个ip值，第一个ip才是真实ip
            int index = xFor.indexOf(",");
            if (index != -1) {
                return xFor.substring(0, index);
            } else {
                return xFor;
            }
        }
        xFor = xip;
        if (StringUtils.isNotEmpty(xFor) && !"unKnown".equalsIgnoreCase(xFor)) {
            return xFor;
        }
        if (StringUtils.isBlank(xFor) || "unknown".equalsIgnoreCase(xFor)) {
            xFor = request.getHeader("Proxy-Client-IP");
        }
        if (StringUtils.isBlank(xFor) || "unknown".equalsIgnoreCase(xFor)) {
            xFor = request.getHeader("WL-Proxy-Client-IP");
        }
        if (StringUtils.isBlank(xFor) || "unknown".equalsIgnoreCase(xFor)) {
            xFor = request.getHeader("HTTP_CLIENT_IP");
        }
        if (StringUtils.isBlank(xFor) || "unknown".equalsIgnoreCase(xFor)) {
            xFor = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (StringUtils.isBlank(xFor) || "unknown".equalsIgnoreCase(xFor)) {
            xFor = request.getRemoteAddr();
        }
        return xFor;
    }

    /**
     * 根据IP地址 从淘宝IP库API返回地址信息
     *
     * @param ip
     * @return: TaoBaoIPInfo ex:country=中国, city=重庆, isp=电信, region=重庆, country_id=CN, city_id=500100, isp_id=100017, region_id=500000
     */
    public static TaoBaoIPInfo getIPInfoByTaoBaoAPI(String ip) {

        Map<String, Object> headers = new HashMap<>();
        headers.put("accept", "*/*");
        headers.put("connection", "Keep-Alive");
        headers.put("user-agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1;SV1)");
        String rspStr = HttpClient5Utils.httpGetRequest(IP_URL + ip);

        //String rspStr="{\"data\":{\"area\":\"\",\"country\":\"中国\",\"isp_id\":\"100017\",\"queryIp\":\"113.251.59.72\",\"city\":\"重庆\",\"ip\":\"113.251.59.72\",\"isp\":\"电信\",\"county\":\"\",\"region_id\":\"500000\",\"area_id\":\"\",\"county_id\":null,\"region\":\"重庆\",\"country_id\":\"CN\",\"city_id\":\"500100\"},\"msg\":\"query success\",\"code\":0}";
        if (StringUtils.isBlank(rspStr)) {
            log.error("获取地理位置异常 {}", ip);
            return null;
        }
        Map<String, Object> respMaps = JsonUtils.parseObject(rspStr, new TypeReference<Map<String, Object>>() {
        });

        Object respData = respMaps.get("data");
        return JsonUtils.parseObject(JsonUtils.toJsonString(respData), TaoBaoIPInfo.class);
    }


    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TaoBaoIPInfo {
        private String country;
        private String city;
        private String isp;
        private String region;
        private String country_id;
        private String city_id;
        private String isp_id;
        private String region_id;
    }
}

