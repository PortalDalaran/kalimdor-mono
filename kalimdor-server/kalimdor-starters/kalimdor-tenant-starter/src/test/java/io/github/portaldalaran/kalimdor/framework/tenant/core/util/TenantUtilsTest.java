package io.github.portaldalaran.kalimdor.framework.tenant.core.util;

import io.github.portaldalaran.kalimdor.framework.tenant.core.context.TenantContextHolder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * {@link TenantUtils} 四个 execute 变体 + addTenantHeader。
 */
class TenantUtilsTest {

    @AfterEach
    void tearDown() {
        TenantContextHolder.clear();
    }

    @Test
    @DisplayName("execute(Runnable)：执行中 tenantId 切换，finally 恢复原值，ignore 被置为 false")
    void runnable_restoresContext() {
        TenantContextHolder.setTenantId(1L);
        TenantContextHolder.setIgnore(true);
        AtomicLong seen = new AtomicLong(-1);

        TenantUtils.execute(99L, () -> {
            seen.set(TenantContextHolder.getTenantId());
            assertThat(TenantContextHolder.isIgnore()).isFalse();
        });

        assertThat(seen.get()).isEqualTo(99L);
        assertThat(TenantContextHolder.getTenantId()).isEqualTo(1L);
        assertThat(TenantContextHolder.isIgnore()).isTrue();
    }

    @Test
    @DisplayName("execute(Callable)：正常返回值 + 上下文恢复")
    void callable_returnsAndRestores() throws Exception {
        TenantContextHolder.setTenantId(2L);

        String result = TenantUtils.execute(7L, () -> {
            assertThat(TenantContextHolder.getTenantId()).isEqualTo(7L);
            return "ok";
        });

        assertThat(result).isEqualTo("ok");
        assertThat(TenantContextHolder.getTenantId()).isEqualTo(2L);
    }

    @Test
    @DisplayName("execute(Callable)：callable 抛异常时 finally 仍恢复")
    void callable_exception_restoresContext() {
        TenantContextHolder.setTenantId(3L);

        assertThatThrownBy(() -> TenantUtils.execute(8L, () -> {
            throw new RuntimeException("boom");
        })).isInstanceOf(RuntimeException.class).hasMessageContaining("boom");

        assertThat(TenantContextHolder.getTenantId()).isEqualTo(3L);
    }

    @Test
    @DisplayName("executeIgnore(Runnable)：期间 ignore=true，结束恢复原值")
    void runnableIgnore_restores() {
        AtomicBoolean wasIgnoredInside = new AtomicBoolean(false);

        TenantUtils.executeIgnore(() -> {
            wasIgnoredInside.set(TenantContextHolder.isIgnore());
        });

        assertThat(wasIgnoredInside.get()).isTrue();
        assertThat(TenantContextHolder.isIgnore()).isFalse();
    }

    @Test
    @DisplayName("executeIgnore(Callable)：正常返回")
    void callableIgnore_returns() throws Exception {
        String out = TenantUtils.executeIgnore(() -> {
            assertThat(TenantContextHolder.isIgnore()).isTrue();
            return "x";
        });
        assertThat(out).isEqualTo("x");
    }

    @Test
    @DisplayName("addTenantHeader：tenantId 为 null 时不加；否则加 HEADER_TENANT_ID")
    void addTenantHeader_conditionally() {
        Map<String, String> headers = new HashMap<>();
        TenantUtils.addTenantHeader(headers, null);
        assertThat(headers).isEmpty();

        TenantUtils.addTenantHeader(headers, 42L);
        assertThat(headers.get("tenant-id")).isEqualTo("42");
    }
}
