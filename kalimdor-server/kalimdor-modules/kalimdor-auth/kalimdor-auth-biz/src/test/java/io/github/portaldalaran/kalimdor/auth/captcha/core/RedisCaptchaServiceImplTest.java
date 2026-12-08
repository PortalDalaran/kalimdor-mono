package io.github.portaldalaran.kalimdor.auth.captcha.core;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link RedisCaptchaServiceImpl} 窄测——验证缓存操作正确委托 Redis，并带过期时间。
 */
@ExtendWith(MockitoExtension.class)
class RedisCaptchaServiceImplTest {

    @InjectMocks
    private RedisCaptchaServiceImpl service;

    @Mock
    private StringRedisTemplate stringRedisTemplate;
    @Mock
    private ValueOperations<String, String> valueOperations;

    @Test
    @DisplayName("type 固定为 redis")
    void type() {
        assertThat(service.type()).isEqualTo("redis");
    }

    @Test
    @DisplayName("set：写入值时携带秒级过期时间")
    void set() {
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);

        service.set("k", "v", 180);

        verify(valueOperations).set("k", "v", 180, TimeUnit.SECONDS);
    }

    @Test
    @DisplayName("exists 委托 hasKey")
    void exists() {
        when(stringRedisTemplate.hasKey("k")).thenReturn(true);

        assertThat(service.exists("k")).isTrue();
    }

    @Test
    @DisplayName("delete 委托 delete")
    void delete() {
        service.delete("k");

        verify(stringRedisTemplate).delete("k");
    }

    @Test
    @DisplayName("get 委托 opsForValue().get")
    void get() {
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("k")).thenReturn("v");

        assertThat(service.get("k")).isEqualTo("v");
    }

    @Test
    @DisplayName("increment 委托 opsForValue().increment")
    void increment() {
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.increment("k", 2)).thenReturn(5L);

        assertThat(service.increment("k", 2)).isEqualTo(5L);
    }
}
