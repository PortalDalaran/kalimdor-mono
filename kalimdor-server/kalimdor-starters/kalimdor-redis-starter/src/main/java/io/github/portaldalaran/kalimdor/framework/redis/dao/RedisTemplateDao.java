package io.github.portaldalaran.kalimdor.framework.redis.dao;

import io.github.portaldalaran.kalimdor.framework.redis.core.RedisKey;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.concurrent.TimeUnit;

/**
 * RedisTemplate 操作类
 *
 * @author aohee@163.com
 */
@Repository
public class RedisTemplateDao {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    public void set(RedisKey redisKey, String code, long expire, TimeUnit timeUnit) {
        stringRedisTemplate.opsForValue().set(redisKey.formatKey(), code, expire, timeUnit);
    }

    public void increment(RedisKey limitTimeKey, long l) {
        stringRedisTemplate.opsForValue().increment(limitTimeKey.formatKey(), l);
    }

    public void expire(RedisKey limitTimeKey, int limitInterval, TimeUnit hours) {
        stringRedisTemplate.expire(limitTimeKey.formatKey(), limitInterval, hours);
    }

    public String get(RedisKey redisKey) {
        return stringRedisTemplate.opsForValue().get(redisKey.formatKey());
    }

    public void delKey(RedisKey redisKey) {
        stringRedisTemplate.delete(redisKey.formatKey());
    }
}
