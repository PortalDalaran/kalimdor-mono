package io.github.portaldalaran.kalimdor.framework.redis.core;

import io.github.portaldalaran.kalimdor.framework.redis.enums.RedisKeyTypeEnum;
import io.github.portaldalaran.kalimdor.framework.redis.enums.RedisTimeoutTypeEnum;
import lombok.Data;

import java.text.MessageFormat;
import java.time.Duration;
import java.util.List;

/**
 * RedisKey 定义类
 *
 * @author AronKen
 */
@Data
public class RedisKey {

    /**
     * Key 模板
     */
    private final String keyTemplate;
    /**
     * Key 类型的枚举
     */
    private final RedisKeyTypeEnum keyType;
    /**
     * Value 类型
     * <p>
     * 如果是使用分布式锁，设置为 {@link java.util.concurrent.locks.Lock} 类型
     */
    private final Class<?> valueType;
    /**
     * 超时类型
     */
    private final RedisTimeoutTypeEnum timeoutType;
    /**
     * 过期时间
     */
    private final Duration timeout;
    /**
     * 备注
     */
    private final String memo;

    /**
     * 参数
     */
    private List<Object> parameters;

    private RedisKey(String memo, String keyTemplate, RedisKeyTypeEnum keyType, Class<?> valueType,
                     RedisTimeoutTypeEnum timeoutType, Duration timeout) {
        this.memo = memo;
        this.keyTemplate = keyTemplate;
        this.keyType = keyType;
        this.valueType = valueType;
        this.timeout = timeout;
        this.timeoutType = timeoutType;
        // 添加注册表
        RedisKeyRegistry.add(this);
    }

    public RedisKey(String memo, String keyTemplate, RedisKeyTypeEnum keyType, Class<?> valueType, Duration timeout) {
        this(memo, keyTemplate, keyType, valueType, RedisTimeoutTypeEnum.FIXED, timeout);
    }

    public RedisKey(String memo, String keyTemplate, RedisKeyTypeEnum keyType, Class<?> valueType, RedisTimeoutTypeEnum timeoutType) {
        this(memo, keyTemplate, keyType, valueType, timeoutType, Duration.ZERO);
    }

    public void setParameters(Object... parameters) {
        this.parameters = List.of(parameters);
    }

    /**
     * 格式化 Key
     * <p>
     * 注意，内部采用 {@link MessageFormat#format(String, Object...)} 实现
     *
     * @param args 格式化的参数
     * @return Key
     */
    public String formatKey(Object... args) {
        return MessageFormat.format(keyTemplate, args);
    }

    /**
     * 必须设置parameters
     *
     * @return Key
     */
    public String formatKey() {
        return MessageFormat.format(keyTemplate, parameters);
    }
}
