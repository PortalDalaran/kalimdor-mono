package io.github.portaldalaran.kalimdor.framework.mcp.core.audit;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.github.portaldalaran.kalimdor.framework.core.api.logger.OperateLogCommonApi;
import io.github.portaldalaran.kalimdor.framework.core.api.logger.dto.OperateLogCreateReqDTO;
import io.github.portaldalaran.kalimdor.framework.core.enums.UserTypeEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.LoginUser;
import io.github.portaldalaran.kalimdor.framework.mcp.config.McpProperties;
import io.github.portaldalaran.kalimdor.framework.mcp.core.registry.McpMappingDefinition;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

/**
 * MCP 工具调用审计 — 写入 {@code system_operate_log} 表，{@code type=MCP}，{@code userType=MCP.code}。
 * <p>
 * 通过 {@link OperateLogCommonApi#createOperateLogAsync} 异步落库。
 *
 * @author kalimdor
 */
@Slf4j
@RequiredArgsConstructor
public class McpAuditService {

    private static final String AUDIT_TYPE = "MCP";

    private final OperateLogCommonApi operateLogApi;
    private final McpSensitiveDataMasker masker;
    private final ObjectMapper objectMapper;
    private final McpProperties properties;
    /**
     * 写入操作日志的用户类型。未指定时按 MCP。
     */
    private final Integer auditUserType;

    public void audit(McpMappingDefinition def,
                      LoginUser loginUser,
                      JsonNode arguments,
                      HttpServletRequest request,
                      long durationMs,
                      String status,
                      Integer errorCode,
                      String errorMessage) {
        if (!Boolean.TRUE.equals(properties.getAudit().getEnabled())) {
            return;
        }
        try {
            OperateLogCreateReqDTO dto = new OperateLogCreateReqDTO();
            dto.setTraceId(safeMdc("traceId"));
            dto.setUserId(loginUser != null && loginUser.getId() != null ? loginUser.getId() : 0L);
            dto.setUserType(auditUserType != null ? auditUserType : UserTypeEnum.MCP.getCode());
            dto.setType(AUDIT_TYPE);
            dto.setSubType(def != null ? def.getName() : "unknown");
            dto.setBizId(0L);
            dto.setAction(def != null
                    ? "[" + def.getModule() + "] " + def.getDescription()
                    : "MCP tool call");
            dto.setExtra(buildExtra(def, arguments, durationMs, status, errorCode, errorMessage));
            dto.setRequestMethod(request != null ? request.getMethod() : "POST");
            dto.setRequestUrl(request != null ? request.getRequestURI() : "/mcp-api");
            dto.setUserIp(request != null ? clientIp(request) : "unknown");
            dto.setUserAgent(request != null ? safeUa(request) : "unknown");

            operateLogApi.createOperateLogAsync(dto);
        } catch (Exception e) {
            log.error("[McpAuditService] audit failed for tool={}, fall back to log",
                    def != null ? def.getName() : "?", e);
        }
    }

    private String buildExtra(McpMappingDefinition def, JsonNode arguments,
                              long durationMs, String status,
                              Integer errorCode, String errorMessage) {
        ObjectNode extra = objectMapper.createObjectNode();
        if (def != null) {
            extra.put("module", def.getModule());
            extra.put("toolName", def.getName());
            extra.put("risk", def.getRisk().name());
            extra.put("scope", def.getScope() == null ? "" : def.getScope());
        }
        extra.put("durationMs", durationMs);
        extra.put("status", status);
        if (errorCode != null) {
            extra.put("errorCode", errorCode);
        }
        if (errorMessage != null) {
            extra.put("errorMessage", errorMessage);
        }
        if (arguments != null) {
            String masked = masker.mask(arguments);
            if (masked != null) {
                extra.put("argsMasked", masked);
            }
        }
        try {
            return objectMapper.writeValueAsString(extra);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }

    private static String safeMdc(String key) {
        try {
            String v = MDC.get(key);
            return v == null ? "" : v;
        } catch (Exception e) {
            return "";
        }
    }

    private static String clientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip == null || ip.isEmpty() ? "unknown" : ip;
    }

    private static String safeUa(HttpServletRequest request) {
        String ua = request.getHeader("User-Agent");
        return ua == null || ua.isEmpty() ? "unknown" : ua;
    }

    /**
     * 状态枚举字符串常量。
     */
    public static final class Status {
        public static final String SUCCESS = "SUCCESS";
        public static final String FAIL = "FAIL";
        public static final String DENIED = "DENIED";
        public static final String TIMEOUT = "TIMEOUT";
        public static final String RATE_LIMITED = "RATE_LIMITED";

        private Status() {
        }
    }
}
