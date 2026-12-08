package io.github.portaldalaran.kalimdor.framework.dp.config;

import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.DataPermissionInterceptor;
import io.github.portaldalaran.kalimdor.framework.dp.core.aop.DataPermissionAnnotationAdvisor;
import io.github.portaldalaran.kalimdor.framework.dp.core.db.DataPermissionRuleHandler;
import io.github.portaldalaran.kalimdor.framework.dp.core.rule.DataPermissionRule;
import io.github.portaldalaran.kalimdor.framework.dp.core.rule.DataPermissionRuleFactory;
import io.github.portaldalaran.kalimdor.framework.dp.core.rule.DataPermissionRuleFactoryImpl;
import io.github.portaldalaran.kalimdor.framework.orm.mybatis.utils.MyBatisUtils;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Role;

import java.util.List;

/**
 * 数据权限的自动配置类
 *
 * @author aohee@163.com
 */
@AutoConfiguration
public class DataPermissionAutoConfiguration {

    @Bean
    public DataPermissionRuleFactory dataPermissionRuleFactory(List<DataPermissionRule> rules) {
        return new DataPermissionRuleFactoryImpl(rules);
    }

    @Bean
    public DataPermissionRuleHandler dataPermissionRuleHandler(MybatisPlusInterceptor interceptor,
                                                               DataPermissionRuleFactory ruleFactory) {
        // 创建 DataPermissionInterceptor 拦截器
        DataPermissionRuleHandler handler = new DataPermissionRuleHandler(ruleFactory);
        DataPermissionInterceptor inner = new DataPermissionInterceptor(handler);
        // 添加到 interceptor 中
        // 需要加在首个，主要是为了在分页插件前面。这个是 MyBatis Plus 的规定
        MyBatisUtils.addInterceptor(interceptor, inner, 0);
        return handler;
    }

    @Bean
    @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
    public static DataPermissionAnnotationAdvisor dataPermissionAnnotationAdvisor() {
        return new DataPermissionAnnotationAdvisor();
    }

}
