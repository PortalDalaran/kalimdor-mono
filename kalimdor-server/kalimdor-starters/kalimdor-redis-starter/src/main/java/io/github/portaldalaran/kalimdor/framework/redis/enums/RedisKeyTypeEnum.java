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
public enum RedisKeyTypeEnum {
    /**
     *
     */
    STRING("String"),
    LIST("List"),
    HASH("Hash"),
    SET("Set"),
    ZSET("Sorted Set"),
    STREAM("Stream"),
    PUBSUB("Pub/Sub");

    /**
     * 类型
     */
    @JsonValue
    private final String type;

}
