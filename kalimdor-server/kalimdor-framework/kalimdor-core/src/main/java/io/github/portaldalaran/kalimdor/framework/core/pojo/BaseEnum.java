package io.github.portaldalaran.kalimdor.framework.core.pojo;


import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import io.github.portaldalaran.kalimdor.framework.core.databind.EnumJsonDeserializer;

/**
 * 基础枚举接口
 *
 * @author aohee@163.com
 * <a href="https://blog.csdn.net/qq_33306246/article/details/106933613">如何优雅的处理枚举</a>
 * jackson,对于接口不能反序列化，所以需要配置JsonDeserialize
 */
@JsonDeserialize(using = EnumJsonDeserializer.class)
public interface BaseEnum<K, V> {
    /**
     * 获取编码
     *
     * @return 编码
     */
    K code();

    /**
     * 获取描述
     *
     * @return 描述
     */
    V desc();

    /**
     * 返回enum name
     *
     * @return
     */
    String getName();

    /**
     * 所有enum列表
     *
     * @return
     */
    K[] array();

}
