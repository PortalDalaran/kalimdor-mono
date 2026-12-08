package io.github.portaldalaran.kalimdor.framework.commons.number;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 数值精度转换工具类
 * 用于处理float、double等浮点数的精度问题
 *
 * @author shinyatime
 */
public class PrecisionUtils {

    /**
     * 转换数值精度
     *
     * @param value        原始数值
     * @param scale        保留小数位数
     * @param roundingMode 舍入模式
     * @param <T>          返回类型，与输入类型相同
     * @return 转换后的数值
     */
    @SuppressWarnings("unchecked")
    public static <T extends Number> T convert(T value, int scale, RoundingMode roundingMode) {
        if (roundingMode == null) {
            roundingMode = RoundingMode.HALF_UP;
        }
        if (value == null) {
            return null;
        }

        BigDecimal decimal = new BigDecimal(value.toString());
        decimal = decimal.setScale(scale, roundingMode);

        // 根据原始类型返回对应类型的结果
        if (value instanceof Float) {
            return (T) Float.valueOf(decimal.floatValue());
        } else if (value instanceof Double) {
            return (T) Double.valueOf(decimal.doubleValue());
        } else if (value instanceof BigDecimal) {
            return (T) decimal;
        } else {
            // 对于整数类型，直接返回原值
            return value;
        }
    }

    /**
     * 转换数值精度，默认使用四舍五入模式
     *
     * @param value 原始数值
     * @param scale 保留小数位数
     * @param <T>   返回类型，与输入类型相同
     * @return 转换后的数值
     */
    public static <T extends Number> T convert(T value, int scale) {
        return convert(value, scale, RoundingMode.HALF_UP);
    }

    /**
     * 转换为Float，指定精度和舍入模式
     *
     * @param value        原始浮点数
     * @param scale        保留小数位数
     * @param roundingMode 舍入模式
     * @return 转换后的Float
     */
    public static Float toFloat(Number value, int scale, RoundingMode roundingMode) {
        if (value == null) {
            return null;
        }
        return BigDecimal.valueOf(value.doubleValue())
                .setScale(scale, roundingMode)
                .floatValue();
    }

    /**
     * 转换为Double，指定精度和舍入模式
     *
     * @param value        原始浮点数
     * @param scale        保留小数位数
     * @param roundingMode 舍入模式
     * @return 转换后的Double
     */
    public static Double toDouble(Number value, int scale, RoundingMode roundingMode) {
        if (value == null) {
            return null;
        }
        return BigDecimal.valueOf(value.doubleValue())
                .setScale(scale, roundingMode)
                .doubleValue();
    }

    /**
     * 转换为BigDecimal，指定精度和舍入模式
     *
     * @param value        原始浮点数
     * @param scale        保留小数位数
     * @param roundingMode 舍入模式
     * @return 转换后的BigDecimal
     */
    public static BigDecimal toBigDecimal(Number value, int scale, RoundingMode roundingMode) {
        if (value == null) {
            return null;
        }
        return BigDecimal.valueOf(value.doubleValue())
                .setScale(scale, roundingMode);
    }

    /**
     * 转换为Float，默认四舍五入
     *
     * @param value 原始浮点数
     * @param scale 保留小数位数
     * @return 转换后的Float
     */
    public static Float toFloat(Number value, int scale) {
        return toFloat(value, scale, RoundingMode.HALF_UP);
    }

    /**
     * 转换为Double，默认四舍五入
     *
     * @param value 原始浮点数
     * @param scale 保留小数位数
     * @return 转换后的Double
     */
    public static Double toDouble(Number value, int scale) {
        return toDouble(value, scale, RoundingMode.HALF_UP);
    }

    /**
     * 转换为BigDecimal，默认四舍五入
     *
     * @param value 原始浮点数
     * @param scale 保留小数位数
     * @return 转换后的BigDecimal
     */
    public static BigDecimal toBigDecimal(Number value, int scale) {
        return toBigDecimal(value, scale, RoundingMode.HALF_UP);
    }

    /**
     * 将数值转换为指定精度，向上取整
     *
     * @param value 原始浮点数
     * @param scale 保留小数位数
     * @param <T>   返回类型，与输入类型相同
     * @return 转换后的数值
     */
    public static <T extends Number> T ceiling(T value, int scale) {
        return convert(value, scale, RoundingMode.CEILING);
    }

    /**
     * 将数值转换为指定精度，向下取整
     *
     * @param value 原始浮点数
     * @param scale 保留小数位数
     * @param <T>   返回类型，与输入类型相同
     * @return 转换后的数值
     */
    public static <T extends Number> T floor(T value, int scale) {
        return convert(value, scale, RoundingMode.FLOOR);
    }

    /**
     * 将数值转换为指定精度，四舍五入
     *
     * @param value 原始浮点数
     * @param scale 保留小数位数
     * @param <T>   返回类型，与输入类型相同
     * @return 转换后的数值
     */
    public static <T extends Number> T round(T value, int scale) {
        return convert(value, scale, RoundingMode.HALF_UP);
    }
}
