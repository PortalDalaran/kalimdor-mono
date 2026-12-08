package io.github.portaldalaran.kalimdor.infra.api.file;

import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * 读模型上的单个字符串字段（稳定 url 或 HTML），供 {@link FileDisplaySupport} 批量现签。
 *
 * @param getter 读取稳定值
 * @param setter 写回临时读地址 / 换签后的 HTML
 * @param <T>    VO 类型
 * @author aohee@163.com
 */
public record FileStringField<T>(Function<T, String> getter, BiConsumer<T, String> setter) {

    /**
     * 声明一个字符串字段
     *
     * @param getter 读取
     * @param setter 写回
     * @param <T>    VO 类型
     * @return 字段描述
     */
    public static <T> FileStringField<T> of(Function<T, String> getter, BiConsumer<T, String> setter) {
        return new FileStringField<>(getter, setter);
    }
}
