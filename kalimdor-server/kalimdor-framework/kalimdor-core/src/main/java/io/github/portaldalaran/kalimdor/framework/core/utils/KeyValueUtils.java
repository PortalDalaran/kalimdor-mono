package io.github.portaldalaran.kalimdor.framework.core.utils;

import com.google.common.collect.Maps;
import io.github.portaldalaran.kalimdor.framework.core.pojo.KeyValue;

import java.util.List;
import java.util.Map;

/**
 * 键值对工具类
 *
 * @author aohee@163.com
 */
public class KeyValueUtils {
    public static <K, V> Map<K, V> convertMap(List<KeyValue<K, V>> keyValues) {
        Map<K, V> map = Maps.newLinkedHashMapWithExpectedSize(keyValues.size());
        keyValues.forEach(keyValue -> map.put(keyValue.getKey(), keyValue.getValue()));
        return map;
    }
}
