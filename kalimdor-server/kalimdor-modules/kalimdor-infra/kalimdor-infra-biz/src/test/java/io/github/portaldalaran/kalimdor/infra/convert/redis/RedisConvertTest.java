package io.github.portaldalaran.kalimdor.infra.convert.redis;

import io.github.portaldalaran.kalimdor.infra.controller.admin.redis.vo.RedisMonitorRespVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Properties;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@link RedisConvert#build} 窄测——解析 INFO 指令结果，不连 Redis。
 */
class RedisConvertTest {

    private final RedisConvert convert = RedisConvert.INSTANCE;

    private static Properties properties(String... kv) {
        Properties properties = new Properties();
        for (int i = 0; i < kv.length; i += 2) {
            properties.setProperty(kv[i], kv[i + 1]);
        }
        return properties;
    }

    @Test
    @DisplayName("info / dbSize 原样携带，commandStats 解析出 command/calls/usec")
    void build() {
        Properties info = properties("redis_version", "7.2.0", "connected_clients", "3");
        Properties commandStats = properties(
                "cmdstat_get", "calls=5,usec=12,usec_per_call=2.40",
                "cmdstat_set", "calls=3,usec=7,usec_per_call=2.33");

        RedisMonitorRespVO resp = convert.build(info, 42L, commandStats);

        assertThat(resp.getInfo()).isSameAs(info);
        assertThat(resp.getDbSize()).isEqualTo(42L);
        assertThat(resp.getCommandStats()).hasSize(2);

        Map<String, RedisMonitorRespVO.CommandStat> byCommand = resp.getCommandStats().stream()
                .collect(Collectors.toMap(RedisMonitorRespVO.CommandStat::getCommand, stat -> stat));
        assertThat(byCommand).containsOnlyKeys("get", "set");
        assertThat(byCommand.get("get").getCalls()).isEqualTo(5L);
        assertThat(byCommand.get("get").getUsec()).isEqualTo(12L);
        assertThat(byCommand.get("set").getCalls()).isEqualTo(3L);
        assertThat(byCommand.get("set").getUsec()).isEqualTo(7L);
    }

    @Test
    @DisplayName("commandStats 为空 → 空数组，dbSize 可为 null")
    void emptyCommandStats() {
        RedisMonitorRespVO resp = convert.build(new Properties(), null, new Properties());

        assertThat(resp.getDbSize()).isNull();
        assertThat(resp.getCommandStats()).isEmpty();
    }
}
