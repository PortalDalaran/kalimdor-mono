package io.github.portaldalaran.kalimdor.framework.redis.core;

import java.util.ArrayList;
import java.util.List;

/**
 * {@link RedisKey} 注册表
 *
 * @author david
 */
public class RedisKeyRegistry {

    /**
     * Redis RedisKeyDefine 数组
     */
    private static final List<RedisKey> DEFINES = new ArrayList<>();

    public static void add(RedisKey define) {
        if (!contains(define.getKeyTemplate())) {
            DEFINES.add(define);
        }
    }

    public static boolean contains(String keyTemplate) {
        return DEFINES.stream().anyMatch(key -> key.getKeyTemplate().equalsIgnoreCase(keyTemplate));
    }

    public static RedisKey get(String keyTemplate) {
        return DEFINES.stream().filter(key -> key.getKeyTemplate().equalsIgnoreCase(keyTemplate)).findFirst().orElse(null);
    }

    public static List<RedisKey> list() {
        return DEFINES;
    }

    public static int size() {
        return DEFINES.size();
    }

}
