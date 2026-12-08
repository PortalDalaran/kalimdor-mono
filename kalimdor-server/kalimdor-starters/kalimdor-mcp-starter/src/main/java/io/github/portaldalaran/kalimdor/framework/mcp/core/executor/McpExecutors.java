package io.github.portaldalaran.kalimdor.framework.mcp.core.executor;

import com.alibaba.ttl.threadpool.TtlExecutors;
import io.github.portaldalaran.kalimdor.framework.mcp.config.McpProperties;
import io.github.portaldalaran.kalimdor.framework.mcp.core.annotation.RiskLevel;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 按 {@link RiskLevel} 持有三个独立线程池，并通过 {@link TtlExecutors} 包装
 * 让 {@code SecurityContextHolder} / 租户上下文等 ThreadLocal 自动透传。
 * <p>
 * 饱和策略：
 * <ul>
 *   <li>SAFE：CallerRuns（保护下游不被打满，慢但不丢请求）</li>
 *   <li>PRIVILEGED / DESTRUCTIVE：Abort + 抛 {@link RejectedExecutionException}，由 {@code McpMappingExecutor} 转换为 RATE_LIMITED 错误</li>
 * </ul>
 *
 * @author kalimdor
 */
@Slf4j
public class McpExecutors implements AutoCloseable {

    @Getter
    private final ExecutorService safeExecutor;

    @Getter
    private final ExecutorService privilegedExecutor;

    @Getter
    private final ExecutorService destructiveExecutor;

    private final ThreadPoolExecutor[] rawPools;

    public McpExecutors(McpProperties properties) {
        McpProperties.Executor cfg = properties.getExecutor();

        ThreadPoolExecutor safe = build("kalimdor-mcp-safe-",
                cfg.getSafeCorePoolSize(), cfg.getSafeMaxPoolSize(), cfg.getSafeQueueCapacity(),
                new ThreadPoolExecutor.CallerRunsPolicy());
        ThreadPoolExecutor privileged = build("kalimdor-mcp-priv-",
                cfg.getPrivilegedCorePoolSize(), cfg.getPrivilegedMaxPoolSize(), cfg.getPrivilegedQueueCapacity(),
                new ThreadPoolExecutor.AbortPolicy());
        ThreadPoolExecutor destructive = build("kalimdor-mcp-dest-",
                cfg.getDestructiveCorePoolSize(), cfg.getDestructiveMaxPoolSize(), cfg.getDestructiveQueueCapacity(),
                new ThreadPoolExecutor.AbortPolicy());

        this.rawPools = new ThreadPoolExecutor[]{safe, privileged, destructive};
        this.safeExecutor = TtlExecutors.getTtlExecutorService(safe);
        this.privilegedExecutor = TtlExecutors.getTtlExecutorService(privileged);
        this.destructiveExecutor = TtlExecutors.getTtlExecutorService(destructive);

        log.info("[McpExecutors] initialized: safe={}/{}/{} priv={}/{}/{} dest={}/{}/{}",
                cfg.getSafeCorePoolSize(), cfg.getSafeMaxPoolSize(), cfg.getSafeQueueCapacity(),
                cfg.getPrivilegedCorePoolSize(), cfg.getPrivilegedMaxPoolSize(), cfg.getPrivilegedQueueCapacity(),
                cfg.getDestructiveCorePoolSize(), cfg.getDestructiveMaxPoolSize(), cfg.getDestructiveQueueCapacity());
    }

    public ExecutorService forRisk(RiskLevel risk) {
        return switch (risk) {
            case PRIVILEGED -> privilegedExecutor;
            case DESTRUCTIVE -> destructiveExecutor;
            default -> safeExecutor;
        };
    }

    private static ThreadPoolExecutor build(String namePrefix,
                                            int core, int max, int queueCap,
                                            RejectedExecutionHandler rejected) {
        return new ThreadPoolExecutor(core, max, 60L, TimeUnit.SECONDS,
                queueCap > 0 ? new ArrayBlockingQueue<>(queueCap) : new SynchronousQueue<>(),
                new NamedThreadFactory(namePrefix), rejected);
    }

    @Override
    public void close() {
        for (ThreadPoolExecutor pool : rawPools) {
            pool.shutdown();
        }
    }

    private static final class NamedThreadFactory implements ThreadFactory {
        private final String prefix;
        private final AtomicInteger counter = new AtomicInteger();

        NamedThreadFactory(String prefix) {
            this.prefix = prefix;
        }

        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, prefix + counter.incrementAndGet());
            t.setDaemon(false);
            return t;
        }
    }
}
