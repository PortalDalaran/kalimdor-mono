package io.github.portaldalaran.kalimdor.framework.commons.number;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 金额工具：全系统统一「元」{@link BigDecimal}，最小单位 0.01 元（两位小数）。
 */
public final class MoneyUtils {

    /** 金额小数位数（0.01 元） */
    public static final int YUAN_SCALE = 2;

    private static final RoundingMode MONEY_ROUNDING = RoundingMode.HALF_UP;

    private MoneyUtils() {
    }

    /**
     * 规范为元，保留两位小数（四舍五入）
     */
    public static BigDecimal normalizeYuan(BigDecimal yuan) {
        if (yuan == null) {
            return null;
        }
        return yuan.setScale(YUAN_SCALE, MONEY_ROUNDING);
    }
}
