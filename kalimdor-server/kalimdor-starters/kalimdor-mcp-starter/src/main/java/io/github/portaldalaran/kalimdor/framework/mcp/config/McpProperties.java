package io.github.portaldalaran.kalimdor.framework.mcp.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.Arrays;
import java.util.List;

/**
 * MCP 配置项。
 *
 * @author kalimdor
 */
@ConfigurationProperties(prefix = "kalimdor.mcp")
@Validated
@Data
public class McpProperties {

    /**
     * 是否启用 MCP 能力。关闭时所有 /mcp-api/** 端点不注册。
     */
    @NotNull
    private Boolean enabled = Boolean.TRUE;

    /**
     * MCP 协议版本（仅作 initialize 响应使用）。
     */
    @NotEmpty
    private String protocolVersion = "2024-11-05";

    /**
     * Server 名称（initialize 响应）。
     */
    @NotEmpty
    private String serverName = "kalimdor-mcp";

    /**
     * Server 版本（initialize 响应）。
     */
    @NotEmpty
    private String serverVersion = "0.0.1";

    /**
     * 线程池配置。
     */
    @Valid
    @NotNull
    private Executor executor = new Executor();

    /**
     * 限流配置。
     */
    @Valid
    @NotNull
    private RateLimit rateLimit = new RateLimit();

    /**
     * 审计配置。
     */
    @Valid
    @NotNull
    private Audit audit = new Audit();

    /**
     * 工具结果包装配置（{@code McpToolResult}、resource blob 大小等）。
     */
    @Valid
    @NotNull
    private ToolResult toolResult = new ToolResult();

    @Data
    public static class Executor {

        /**
         * SAFE 工具线程池：核心线程数。
         */
        @Min(1)
        private int safeCorePoolSize = 4;

        /**
         * SAFE 工具线程池：最大线程数。
         */
        @Min(1)
        private int safeMaxPoolSize = 16;

        /**
         * SAFE 工具线程池：队列容量。
         */
        @Min(1)
        private int safeQueueCapacity = 200;

        /**
         * SAFE 工具默认超时（秒）。
         */
        @Min(1)
        private int safeTimeoutSeconds = 30;

        /**
         * PRIVILEGED 工具线程池：核心线程数。
         */
        @Min(1)
        private int privilegedCorePoolSize = 2;

        /**
         * PRIVILEGED 工具线程池：最大线程数。
         */
        @Min(1)
        private int privilegedMaxPoolSize = 8;

        /**
         * PRIVILEGED 工具线程池：队列容量。
         */
        @Min(1)
        private int privilegedQueueCapacity = 50;

        /**
         * PRIVILEGED 工具默认超时（秒）。
         */
        @Min(1)
        private int privilegedTimeoutSeconds = 120;

        /**
         * DESTRUCTIVE 工具线程池：核心线程数。
         */
        @Min(1)
        private int destructiveCorePoolSize = 1;

        /**
         * DESTRUCTIVE 工具线程池：最大线程数。
         */
        @Min(1)
        private int destructiveMaxPoolSize = 2;

        /**
         * DESTRUCTIVE 工具线程池：队列容量。
         */
        @Min(1)
        private int destructiveQueueCapacity = 10;

        /**
         * DESTRUCTIVE 工具默认超时（秒）。
         */
        @Min(1)
        private int destructiveTimeoutSeconds = 300;
    }

    @Data
    public static class RateLimit {

        /**
         * 是否启用限流。有 Redis 时跨节点共享计数，否则退回进程内存。
         */
        @NotNull
        private Boolean enabled = Boolean.TRUE;

        /**
         * SAFE 工具，每客户端每分钟最大调用次数。
         */
        @Min(1)
        private int safeRpm = 600;

        /**
         * PRIVILEGED 工具，每客户端每分钟最大调用次数。
         */
        @Min(1)
        private int privilegedRpm = 60;

        /**
         * DESTRUCTIVE 工具，每客户端每分钟最大调用次数。
         */
        @Min(1)
        private int destructiveRpm = 10;
    }

    @Data
    public static class Audit {

        /**
         * 是否启用审计落库（写入 system_operate_log，type=MCP）。
         */
        @NotNull
        private Boolean enabled = Boolean.TRUE;

        /**
         * 审计前需要脱敏的字段名（大小写不敏感，参数中包含这些 key 时会被替换为 "***"）。
         */
        @NotNull
        private List<String> maskFields = Arrays.asList(
                "password", "secret", "token", "accessToken", "refreshToken",
                "idCard", "mobile", "phone", "creditCard",
                "fileContent", "contentBase64", "base64");
    }

    @Data
    public static class ToolResult {

        /**
         * 单个 resource.blob 允许的最大字节数（解码前原始大小），默认 8MB。
         */
        @Min(1)
        private long maxResourceBytes = 8L * 1024 * 1024;

        /**
         * 审计 extra 是否包含 resource Base64；默认 false，避免撑爆操作日志。
         */
        @NotNull
        private Boolean auditIncludeBlob = Boolean.FALSE;

        /**
         * 单次返回的源码正文总字节上限（UTF-8），默认 2MB。
         */
        @Min(1)
        private long maxCategoryContentBytes = 2L * 1024 * 1024;

        /**
         * 按分类拉取时最多返回的文件数；0 表示不限制文件个数（仍受 maxCategoryContentBytes 约束）。
         */
        @Min(0)
        private int maxCategoryFiles = 0;
    }
}
