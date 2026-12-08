package io.github.portaldalaran.kalimdor.framework.mq.redis.config;

import io.github.portaldalaran.kalimdor.framework.mq.redis.core.RedisMQTemplate;
import io.github.portaldalaran.kalimdor.framework.mq.redis.core.interceptor.RedisMessageInterceptor;
import io.github.portaldalaran.kalimdor.framework.redis.config.KalimdorRedisAutoConfiguration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.List;

/**
 * Redis 消息队列 Producer 配置类
 *
 * @author aohee@163.com
 */
@Slf4j
@AutoConfiguration(after = KalimdorRedisAutoConfiguration.class)
public class RedisMQProducerAutoConfiguration {

    @Bean
    public RedisMQTemplate redisMQTemplate(StringRedisTemplate redisTemplate,
                                           List<RedisMessageInterceptor> interceptors) {
        RedisMQTemplate redisMQTemplate = new RedisMQTemplate(redisTemplate);
        // 添加拦截器
        interceptors.forEach(redisMQTemplate::addInterceptor);
        return redisMQTemplate;
    }

}
