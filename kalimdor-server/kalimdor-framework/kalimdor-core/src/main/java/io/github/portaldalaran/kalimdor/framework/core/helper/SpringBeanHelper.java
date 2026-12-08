package io.github.portaldalaran.kalimdor.framework.core.helper;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.lang.annotation.Annotation;
import java.util.Map;
import java.util.Objects;

/**
 * Spring Bean 工具类
 *
 * @author aohee@163.com
 */
@Slf4j
@Component
@SuppressWarnings("unchecked")
public class SpringBeanHelper implements ApplicationContextAware {

    private static ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        SpringBeanHelper.applicationContext = applicationContext;
    }

    /**
     * 手动注入 ApplicationContext
     */
    public static void setContext(ApplicationContext applicationContext) {
        SpringBeanHelper.applicationContext = applicationContext;
    }

    /**
     * 获取ApplicationContext
     */
    public static ApplicationContext getApplicationContext() {
        assertContextInjected();
        return applicationContext;
    }

    /**
     * 根据名称获取Bean
     */
    public static Object getBean(String name) {
        assertContextInjected();
        try {
            return applicationContext.getBean(name);
        } catch (BeansException e) {
            log.error("获取Bean失败: {}", name, e);
            throw new RuntimeException("获取Bean失败: " + name, e);
        }
    }

    /**
     * 根据类型获取Bean
     */
    public static <T> T getBean(Class<T> clazz) {
        assertContextInjected();
        try {
            return applicationContext.getBean(clazz);
        } catch (BeansException e) {
            log.error("获取Bean失败: {}", clazz.getName(), e);
            throw new RuntimeException("获取Bean失败: " + clazz.getName(), e);
        }
    }

    /**
     * 根据名称和类型获取Bean
     */
    public static <T> T getBean(String name, Class<T> clazz) {
        assertContextInjected();
        try {
            return applicationContext.getBean(name, clazz);
        } catch (BeansException e) {
            log.error("获取Bean失败: {} {}", name, clazz.getName(), e);
            throw new RuntimeException("获取Bean失败: " + name, e);
        }
    }

    /**
     * 获取某个类型的所有Bean
     */
    public static <T> Map<String, T> getBeansOfType(Class<T> type) {
        assertContextInjected();
        return applicationContext.getBeansOfType(type);
    }

    /**
     * 获取带有指定注解的所有Bean
     */
    public static Map<String, Object> getBeansWithAnnotation(Class<? extends Annotation> annotationType) {
        assertContextInjected();
        return applicationContext.getBeansWithAnnotation(annotationType);
    }

    /**
     * 判断是否包含某个Bean
     */
    public static boolean containsBean(String name) {
        assertContextInjected();
        return applicationContext.containsBean(name);
    }

    /**
     * 判断Bean是否为单例
     */
    public static boolean isSingleton(String name) {
        assertContextInjected();
        return applicationContext.isSingleton(name);
    }

    /**
     * 获取Bean的类型
     */
    public static Class<?> getType(String name) {
        assertContextInjected();
        return applicationContext.getType(name);
    }

    /**
     * 注册Bean到容器
     *
     * @param name  Bean名称
     * @param clazz Bean类型
     * @param args  构造方法参数
     * @return 注册的Bean实例
     */
    public static <T> T registerBean(String name, Class<T> clazz, Object... args) {
        assertContextInjected();
        Assert.hasText(name, "Bean名称不能为空");
        Assert.notNull(clazz, "Bean类型不能为空");

        ConfigurableApplicationContext configurableContext = (ConfigurableApplicationContext) applicationContext;

        if (configurableContext.containsBean(name)) {
            Object bean = configurableContext.getBean(name);
            if (clazz.isInstance(bean)) {
                return (T) bean;
            }
            throw new RuntimeException("Bean名称已存在且类型不匹配: " + name);
        }

        BeanDefinitionBuilder beanDefinitionBuilder = BeanDefinitionBuilder.genericBeanDefinition(clazz);
        for (Object arg : args) {
            beanDefinitionBuilder.addConstructorArgValue(arg);
        }
        BeanDefinition beanDefinition = beanDefinitionBuilder.getRawBeanDefinition();

        BeanDefinitionRegistry registry = (BeanDefinitionRegistry) configurableContext.getBeanFactory();
        registry.registerBeanDefinition(name, beanDefinition);

        return configurableContext.getBean(name, clazz);
    }

    /**
     * 检查ApplicationContext是否注入
     */
    private static void assertContextInjected() {
        Assert.notNull(applicationContext, "ApplicationContext未注入，请在启动类中使用@Import(SpringBeanHelper.class)注册");
    }

    /**
     * 获取当前的环境配置
     */
    public static String[] getActiveProfiles() {
        if (null == applicationContext) {
            return null;
        }
        return applicationContext.getEnvironment().getActiveProfiles();
    }

    /**
     * 获取当前激活的Profile
     */
    public static String getActiveProfile() {
        final String[] activeProfiles = getActiveProfiles();
        return Objects.nonNull(activeProfiles) && activeProfiles.length > 0 ? activeProfiles[0] : null;
    }

    /**
     * 是否为生产环境
     *
     * @return 是否生产环境
     */
    public static boolean isProd() {
        String activeProfile = getActiveProfile();
        return Objects.equals("prod", activeProfile);
    }
}
