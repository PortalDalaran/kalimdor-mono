package io.github.portaldalaran.kalimdor.framework.redis.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Redis 超时类型枚举
 *
 * @author aohee@163.com
 */

@Getter
@AllArgsConstructor
public enum RedisTimeoutTypeEnum {
    /**
     * 永不超时
     */
    FOREVER(1),
    /**
     * 动态超时
     */
    DYNAMIC(2),
    /**
     * 固定超时
     */
    FIXED(3);

    /**
     * 类型
     */
    @JsonValue
    private final Integer type;

}