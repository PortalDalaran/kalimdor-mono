package io.github.portaldalaran.kalimdor.infra.controller.admin.sms;

import io.github.portaldalaran.kalimdor.framework.sms.core.enums.SmsChannelEnum;
import io.github.portaldalaran.kalimdor.infra.service.sms.SmsSendService;
import io.github.portaldalaran.kalimdor.infra.support.MockMvcTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;

import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link SmsCallbackController} 切片：各云厂商回调把原文交给发送服务。
 * 阿里云、腾讯云从请求流读取正文；华为云、七牛、京东云走 {@code @RequestBody String}。
 * 京东云返回 {@code {"status": true}}，其余返回通用成功结果。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class SmsCallbackControllerTest extends MockMvcTestSupport {

    @Mock
    private SmsSendService smsSendService;

    @InjectMocks
    private SmsCallbackController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private void callback(String path, String channel, String body, boolean commonResult) throws Throwable {
        var result = mockMvc.perform(post("/infra/sms/callback/" + path)
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(body))
                .andExpect(status().isOk());
        if (commonResult) {
            result.andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.data").value(true));
        } else {
            result.andExpect(jsonPath("$.status").value(true));
        }
        verify(smsSendService).receiveSmsStatus(channel, body);
    }

    @Test
    @DisplayName("阿里云回调按渠道编码上送原文")
    void aliyun() throws Throwable {
        callback("aliyun", SmsChannelEnum.ALIYUN.getCode(), "aliyun-body", true);
    }

    @Test
    @DisplayName("腾讯云回调按渠道编码上送原文")
    void tencent() throws Throwable {
        callback("tencent", SmsChannelEnum.TENCENT.getCode(), "tencent-body", true);
    }

    @Test
    @DisplayName("华为云回调按渠道编码上送原文")
    void huawei() throws Throwable {
        callback("huawei", SmsChannelEnum.HUAWEI.getCode(), "huawei-body", true);
    }

    @Test
    @DisplayName("七牛云回调按渠道编码上送原文")
    void qiniu() throws Throwable {
        callback("qiniu", SmsChannelEnum.QINIU.getCode(), "qiniu-body", true);
    }

    @Test
    @DisplayName("京东云回调返回 status=true")
    void jingdong() throws Throwable {
        callback("jdcloud", SmsChannelEnum.JINGDONG.getCode(), "jd-body", false);
    }
}
