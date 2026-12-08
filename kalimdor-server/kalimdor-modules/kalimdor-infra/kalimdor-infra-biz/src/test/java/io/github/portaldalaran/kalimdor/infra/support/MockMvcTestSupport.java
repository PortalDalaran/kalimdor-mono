package io.github.portaldalaran.kalimdor.infra.support;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.portaldalaran.kalimdor.framework.web.base.core.handler.GlobalExceptionHandler;
import io.github.portaldalaran.taming.core.QueryCriteriaMethodArgumentResolver;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

/**
 * infra-biz Controller 切片测试基类：standaloneSetup + 真实全局异常处理 + JSR-303 校验 + Jackson。
 * 另注册纯文本转换器，供短信回调这类 {@code @RequestBody String} 使用。
 * {@code @RequestQueryParam} 走 taming 的条件解析器，和 {@code WebAutoConfiguration} 同一条。
 *
 * @author aohee@163.com
 */
public abstract class MockMvcTestSupport {

    protected final ObjectMapper objectMapper = Jackson2ObjectMapperBuilder.json().build();

    protected MockMvc mockMvc;

    /**
     * 装配单个控制器，不启动 Spring 容器。
     *
     * @param controller 被测控制器
     */
    protected void initMockMvc(Object controller) {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler("test", null))
                .setValidator(validator)
                .setCustomArgumentResolvers(new QueryCriteriaMethodArgumentResolver())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper),
                        new StringHttpMessageConverter())
                .build();
    }

    /**
     * 把请求体写成 JSON。
     *
     * @param value 请求对象
     * @return JSON 字符串
     */
    protected String json(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }
}
