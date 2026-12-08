package io.github.portaldalaran.kalimdor.infra.dal.redis;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

import static io.github.portaldalaran.kalimdor.infra.dal.redis.RedisKeyConstants.SMS_CODE_IP_DAY;
import static io.github.portaldalaran.kalimdor.infra.dal.redis.RedisKeyConstants.SMS_CODE_IP_HOUR;

/**
 * 短信验证码 IP 限流 Redis DAO（INCR + TTL）
 *
 * @author aohee@163.com
 */
@Repository
@Slf4j
public class SmsCodeRedisDAO {

    private static final ZoneId ZONE_SHANGHAI = ZoneId.of("Asia/Shanghai");
    private static final DateTimeFormatter HOUR_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHH");
    private static final DateTimeFormatter DAY_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
    /** 整点小时 Key 的 TTL，覆盖当前小时并留余量 */
    private static final long HOUR_KEY_TTL_HOURS = 2L;
    /** 自然日 Key 的 TTL，覆盖当天并留余量 */
    private static final long DAY_KEY_TTL_HOURS = 26L;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 累加该 IP 当前整点小时的发码次数，并在首次写入时设置过期
     *
     * @param ip 计数桶（空 IP 已由调用方归一为 unknown）
     * @return 累加后的次数；Redis 异常时返回 {@code null}
     */
    public Long incrementHourCount(String ip) {
        LocalDateTime now = LocalDateTime.now(ZONE_SHANGHAI);
        String key = String.format(SMS_CODE_IP_HOUR, ip, now.format(HOUR_FORMATTER));
        return increment(key, HOUR_KEY_TTL_HOURS);
    }

    /**
     * 累加该 IP 当天（自然日）的发码次数，并在首次写入时设置过期
     *
     * @param ip 计数桶（空 IP 已由调用方归一为 unknown）
     * @return 累加后的次数；Redis 异常时返回 {@code null}
     */
    public Long incrementDayCount(String ip) {
        LocalDateTime now = LocalDateTime.now(ZONE_SHANGHAI);
        String key = String.format(SMS_CODE_IP_DAY, ip, now.format(DAY_FORMATTER));
        return increment(key, DAY_KEY_TTL_HOURS);
    }

    /**
     * INCR 后若为 1 则 EXPIRE，保证日历窗 Key 会过期
     */
    private Long increment(String key, long ttlHours) {
        try {
            Long count = stringRedisTemplate.opsForValue().increment(key);
            if (count != null && count == 1L) {
                stringRedisTemplate.expire(key, ttlHours, TimeUnit.HOURS);
            }
            return count;
        } catch (Exception ex) {
            log.error("[increment][短信 IP 限流 Redis 失败 key({})]", key, ex);
            return null;
        }
    }

}
