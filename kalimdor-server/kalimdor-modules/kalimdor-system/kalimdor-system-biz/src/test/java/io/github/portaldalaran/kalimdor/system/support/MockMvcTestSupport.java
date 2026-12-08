package io.github.portaldalaran.kalimdor.system.support;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.portaldalaran.kalimdor.framework.web.base.core.handler.GlobalExceptionHandler;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

/**
 * system-biz Controller 切片测试基类：standaloneSetup + 真实全局异常处理 + JSR-303 校验 + Jackson。
 *
 * @see <a href="https://docs.spring.io/spring-framework/reference/testing/mvc.html">Spring MVC 测试</a>
 */
public abstract class MockMvcTestSupport {

    protected final ObjectMapper objectMapper = Jackson2ObjectMapperBuilder.json().build();

    protected MockMvc mockMvc;

    protected void initMockMvc(Object controller) {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler("test", null))
                .setValidator(validator)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    protected String json(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }
}
