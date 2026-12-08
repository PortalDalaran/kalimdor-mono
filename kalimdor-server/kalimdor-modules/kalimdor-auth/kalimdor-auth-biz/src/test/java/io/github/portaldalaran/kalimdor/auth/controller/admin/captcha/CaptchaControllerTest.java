package io.github.portaldalaran.kalimdor.auth.controller.admin.captcha;

import com.anji.captcha.model.common.ResponseModel;
import com.anji.captcha.model.vo.CaptchaVO;
import com.anji.captcha.service.CaptchaService;
import io.github.portaldalaran.kalimdor.auth.support.MockMvcTestSupport;
import io.github.portaldalaran.kalimdor.framework.web.base.core.handler.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.filter.RequestContextFilter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link CaptchaController} 切片：获取和校验都会把 IP 与 User-Agent 写进浏览器信息。
 * {@code RequestUtils.getIp()} 读的是当前请求上下文，所以这里挂了 {@link RequestContextFilter}。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class CaptchaControllerTest extends MockMvcTestSupport {

    @Mock
    private CaptchaService captchaService;

    @InjectMocks
    private CaptchaController controller;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler("test", null))
                .setValidator(validator)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .addFilters(new RequestContextFilter())
                .build();
    }

    private static CaptchaVO captcha() {
        CaptchaVO data = new CaptchaVO();
        data.setCaptchaType("blockPuzzle");
        return data;
    }

    @Test
    @DisplayName("获取验证码时写入 IP 和 User-Agent")
    void fetch() throws Exception {
        when(captchaService.get(any())).thenReturn(ResponseModel.successMsg("ok"));

        mockMvc.perform(post("/auth/captcha/get")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Forwarded-for", "10.0.0.8")
                        .header("user-agent", "JUnit")
                        .content(json(captcha())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.repMsg").value("ok"));

        ArgumentCaptor<CaptchaVO> captor = ArgumentCaptor.forClass(CaptchaVO.class);
        verify(captchaService).get(captor.capture());
        assertEquals("10.0.0.8JUnit", captor.getValue().getBrowserInfo());
    }

    @Test
    @DisplayName("校验验证码时写入 IP 和 User-Agent")
    void checkCaptcha() throws Exception {
        when(captchaService.check(any())).thenReturn(ResponseModel.successMsg("pass"));

        mockMvc.perform(post("/auth/captcha/check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Forwarded-for", "10.0.0.8")
                        .header("user-agent", "JUnit")
                        .content(json(captcha())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.repMsg").value("pass"));

        ArgumentCaptor<CaptchaVO> captor = ArgumentCaptor.forClass(CaptchaVO.class);
        verify(captchaService).check(captor.capture());
        assertEquals("10.0.0.8JUnit", captor.getValue().getBrowserInfo());
    }
}
