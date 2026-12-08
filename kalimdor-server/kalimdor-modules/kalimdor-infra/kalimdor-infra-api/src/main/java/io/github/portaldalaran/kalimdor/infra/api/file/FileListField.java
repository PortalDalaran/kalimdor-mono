package io.github.portaldalaran.kalimdor.infra.api.file;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * 读模型上的 URL 列表字段（如 roomImages），供 {@link FileDisplaySupport} 批量现签。
 *
 * @param getter 读取稳定 url 列表
 * @param setter 写回临时读地址列表
 * @param <T>    VO 类型
 * @author aohee@163.com
 */
public record FileListField<T>(Function<T, List<String>> getter, BiConsumer<T, List<String>> setter) {

    /**
     * 声明一个 URL 列表字段
     *
     * @param getter 读取
     * @param setter 写回
     * @param <T>    VO 类型
     * @return 字段描述
     */
    public static <T> FileListField<T> of(Function<T, List<String>> getter, BiConsumer<T, List<String>> setter) {
        return new FileListField<>(getter, setter);
    }
}
