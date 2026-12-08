package io.github.portaldalaran.kalimdor.infra.controller.admin.redis;

import io.github.portaldalaran.kalimdor.infra.support.MockMvcTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.Properties;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link RedisController} 切片：打桩 {@code StringRedisTemplate.execute}，不连 Redis。
 * 回调本身不执行，返回值交给真实的 {@code RedisConvert} 解析。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class RedisControllerTest extends MockMvcTestSupport {

    @Mock
    private StringRedisTemplate stringRedisTemplate;

    @InjectMocks
    private RedisController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    @Test
    @DisplayName("监控信息解析版本、键数量和命令统计")
    void monitorInfo() throws Exception {
        Properties info = new Properties();
        info.setProperty("redis_version", "7.2.0");
        Properties commandStats = new Properties();
        commandStats.setProperty("cmdstat_get", "calls=5,usec=12,usec_per_call=2.40");
        stubExecute(info, 16L, commandStats);

        mockMvc.perform(get("/infra/redis/get-monitor-info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.dbSize").value(16))
                .andExpect(jsonPath("$.data.info.redis_version").value("7.2.0"))
                .andExpect(jsonPath("$.data.commandStats[0].command").value("get"))
                .andExpect(jsonPath("$.data.commandStats[0].calls").value(5))
                .andExpect(jsonPath("$.data.commandStats[0].usec").value(12));
    }

    @Test
    @DisplayName("命令统计为空时转换失败，业务码 500")
    void nullCommandStats() throws Exception {
        Properties info = new Properties();
        info.setProperty("redis_version", "7.2.0");
        stubExecute(info, 16L, null);

        mockMvc.perform(get("/infra/redis/get-monitor-info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }

    /**
     * 三次 execute 依次返回 info、dbSize、commandStats。回调不执行。
     */
    @SuppressWarnings("unchecked")
    private void stubExecute(Properties info, Long dbSize, Properties commandStats) {
        doReturn(info).doReturn(dbSize).doReturn(commandStats)
                .when(stringRedisTemplate).execute(any(RedisCallback.class));
    }
}
