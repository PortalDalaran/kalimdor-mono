package io.github.portaldalaran.kalimdor.framework.web.base.config;

import org.hibernate.validator.HibernateValidator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.Validator;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


/**
 * @author wangxiaoli
 * @author aohee@163.com
 */
@Configuration
@EnableWebMvc
public class KalimdorValidatorAutoConfiguration implements WebMvcConfigurer {


    public KalimdorValidatorAutoConfiguration() {
    }

    @Bean
    public LocalValidatorFactoryBean klimdorMvcValidator() {
        LocalValidatorFactoryBean localValidatorFactoryBean = new LocalValidatorFactoryBean();
        localValidatorFactoryBean.setProviderClass(HibernateValidator.class);
        localValidatorFactoryBean.getValidationPropertyMap().put("hibernate.validator.fail_fast", "true");
        return localValidatorFactoryBean;
    }

    @Override
    public Validator getValidator() {
        return klimdorMvcValidator();
    }

}