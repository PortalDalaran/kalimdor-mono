package io.github.portaldalaran.kalimdor.framework.tenant.core.context;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * {@link TenantContextHolder} get/set/isIgnore/clear/requiredTenantId 的分支。
 */
class TenantContextHolderTest {

    @AfterEach
    void tearDown() {
        TenantContextHolder.clear();
    }

    @Test
    @DisplayName("默认 tenantId 为 null；requiredTenantId 抛 NPE；isIgnore 默认 false")
    void defaults() {
        assertThat(TenantContextHolder.getTenantId()).isNull();
        assertThatThrownBy(TenantContextHolder::getRequiredTenantId).isInstanceOf(NullPointerException.class);
        assertThat(TenantContextHolder.isIgnore()).isFalse();
    }

    @Test
    @DisplayName("setTenantId + setIgnore → 取回；clear 后全部清")
    void setAndClear() {
        TenantContextHolder.setTenantId(42L);
        TenantContextHolder.setIgnore(true);

        assertThat(TenantContextHolder.getRequiredTenantId()).isEqualTo(42L);
        assertThat(TenantContextHolder.isIgnore()).isTrue();

        TenantContextHolder.clear();
        assertThat(TenantContextHolder.getTenantId()).isNull();
        assertThat(TenantContextHolder.isIgnore()).isFalse();
    }

    @Test
    @DisplayName("isIgnore 显式置 false 后不被当成 ignore")
    void isIgnore_falseExplicit() {
        TenantContextHolder.setIgnore(false);
        assertThat(TenantContextHolder.isIgnore()).isFalse();
    }
}
