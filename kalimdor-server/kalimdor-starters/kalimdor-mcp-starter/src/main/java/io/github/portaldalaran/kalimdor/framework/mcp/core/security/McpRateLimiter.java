package io.github.portaldalaran.kalimdor.framework.mcp.core.security;

import io.github.portaldalaran.kalimdor.framework.mcp.config.McpProperties;
import io.github.portaldalaran.kalimdor.framework.mcp.core.annotation.RiskLevel;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * MCP 限流器：有 Redis 时按分钟计数跨节点共享，否则退回进程内滑动窗口。
 *
 * @author aohee@163.com
 */
public class McpRateLimiter {

    private final McpProperties.RateLimit cfg;
    /** Redis key 前缀，区分不同 MCP 入口的计数 */
    private final String keyPrefix;
    private final StringRedisTemplate stringRedisTemplate;
    /** key = clientKey + "|" + risk + "|" + minuteEpoch, value = 当前计数 */
    private final ConcurrentHashMap<String, AtomicInteger> counters = new ConcurrentHashMap<>();

    /**
     * @param cfg                 限流配置
     * @param keyPrefix           Redis 前缀，如 {@code mcp}
     * @param stringRedisTemplate 可空；空则只用内存
     */
    public McpRateLimiter(McpProperties.RateLimit cfg, String keyPrefix, StringRedisTemplate stringRedisTemplate) {
        this.cfg = cfg;
        this.keyPrefix = keyPrefix == null || keyPrefix.isEmpty() ? "mcp" : keyPrefix;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    /**
     * 兼容旧构造：仅内存限流。
     */
    public McpRateLimiter(McpProperties.RateLimit cfg) {
        this(cfg, "mcp", null);
    }

    /**
     * 尝试获取一个调用配额。
     *
     * @return true 通过；false 触发限流
     */
    public boolean tryAcquire(String clientKey, RiskLevel risk) {
        if (!Boolean.TRUE.equals(cfg.getEnabled())) {
            return true;
        }
        int limit = limitOf(risk);
        long minute = System.currentTimeMillis() / 60_000L;
        if (stringRedisTemplate != null) {
            return tryAcquireRedis(clientKey, risk, minute, limit);
        }
        return tryAcquireMemory(clientKey, risk, minute, limit);
    }

    private boolean tryAcquireRedis(String clientKey, RiskLevel risk, long minute, int limit) {
        String key = keyPrefix + ":rl:" + clientKey + ":" + risk.name() + ":" + minute;
        Long value = stringRedisTemplate.opsForValue().increment(key);
        if (value != null && value == 1L) {
            stringRedisTemplate.expire(key, Duration.ofMinutes(2));
        }
        return value == null || value <= limit;
    }

    private boolean tryAcquireMemory(String clientKey, RiskLevel risk, long minute, int limit) {
        String key = clientKey + "|" + risk.name() + "|" + minute;
        AtomicInteger counter = counters.computeIfAbsent(key, k -> new AtomicInteger());
        int v = counter.incrementAndGet();
        if (counters.size() > 4096) {
            counters.entrySet().removeIf(e -> {
                String[] parts = e.getKey().split("\\|");
                return parts.length == 3 && Long.parseLong(parts[2]) < minute - 1;
            });
        }
        return v <= limit;
    }

    private int limitOf(RiskLevel risk) {
        return switch (risk) {
            case PRIVILEGED -> cfg.getPrivilegedRpm();
            case DESTRUCTIVE -> cfg.getDestructiveRpm();
            default -> cfg.getSafeRpm();
        };
    }
}
