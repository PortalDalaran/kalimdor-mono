package io.github.portaldalaran.kalimdor.framework.commons.utils;

import java.util.UUID;

/**
 * UUID工具类
 *
 * @author aohee@163.com
 */
public class UUIDUtils {
    public static String get(boolean isPureStr) {
        String result = UUID.randomUUID().toString();
        if (isPureStr) {
            result = result.replaceAll("-", "");
        }
        return result;
    }

    public static String get() {
        return get(true);
    }
}
