package io.github.portaldalaran.kalimdor.framework.mcp.core.registry;

import io.github.portaldalaran.kalimdor.framework.mcp.core.annotation.McpModule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.boot.autoconfigure.AutoConfigurationPackages;
import org.springframework.context.EnvironmentAware;
import org.springframework.context.ResourceLoaderAware;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ResourceLoader;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.util.ClassUtils;
import org.springframework.util.StringUtils;

import java.beans.Introspector;
import java.util.*;

/**
 * 启动期扫描所有 {@code @McpModule} 类并以 camelCase 类简名注册为 Spring Bean。
 * <p>
 * <b>背景</b>：早期版本中 {@code @McpModule} 元注解了 {@code @Component}，Spring 的
 * {@code AnnotationBeanNameGenerator} 会把 {@code @McpModule.value()}（module 名）当作 Spring bean name。
 * 当同一 module 下出现多个 Action 类（例如 {@code system} 下并存 {@code DictMcpAction} +
 * {@code NotifyMessageMcpAction}）时，两个 Bean 都想叫 {@code "system"}，启动期抛
 * {@code "Annotation-specified bean name 'system' ... conflicts with existing ..."}。
 * <p>
 * 解决方案：{@code @McpModule} 不再做 stereotype，由本类接管 Bean 注册：
 * <ul>
 *   <li>使用 {@link ClassPathScanningCandidateComponentProvider} 扫描配置的 base packages
 *       下所有标注 {@code @McpModule} 的类</li>
 *   <li>以 {@code Introspector.decapitalize(类简名)} 作为 bean name（如 {@code dictMcpAction}），
 *       同 module 多 Action 类天然不撞名</li>
 *   <li>已存在同名 Bean 时跳过（兼容用户手动 {@code @Component} 声明的场景）</li>
 * </ul>
 * <p>
 * <b>base package 解析顺序</b>（取第一个非空结果）：
 * <ol>
 *   <li>{@code kalimdor.mcp.scan-base-packages}：用户显式配置的扫描根包（逗号或 list）</li>
 *   <li>{@code kalimdor.info.base-package}：项目级约定（kalimdor 在
 *       {@code application.yaml} 中默认写入 {@code io.github.portaldalaran.kalimdor}）</li>
 *   <li>{@link AutoConfigurationPackages}：兜底使用 {@code @SpringBootApplication} 所在包</li>
 * </ol>
 * <p>
 * 注册时机：{@link BeanDefinitionRegistryPostProcessor#postProcessBeanDefinitionRegistry} ——
 * 早于 {@code @Configuration} 实例化，保证后续 {@code McpModuleRegistrar} 能通过
 * {@code getBeansWithAnnotation(McpModule.class)} 拿到所有 Action 类。
 *
 * @author kalimdor
 */
@Slf4j
public class McpModuleBeanDefinitionRegistrar
        implements BeanDefinitionRegistryPostProcessor, ResourceLoaderAware, EnvironmentAware {

    private static final String PROP_SCAN_PACKAGES = "kalimdor.mcp.scan-base-packages";
    private static final String PROP_INFO_BASE_PACKAGE = "kalimdor.info.base-package";

    private ResourceLoader resourceLoader;
    private Environment environment;

    @Override
    public void setResourceLoader(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }

    @Override
    public void postProcessBeanDefinitionRegistry(BeanDefinitionRegistry registry) throws BeansException {
        List<String> basePackages = resolveBasePackages(registry);
        if (basePackages.isEmpty()) {
            log.warn("[McpModuleBeanDefinitionRegistrar] no base package resolvable, skip @McpModule scanning. "
                    + "Please set 'kalimdor.mcp.scan-base-packages' or 'kalimdor.info.base-package'.");
            return;
        }

        ClassPathScanningCandidateComponentProvider provider =
                new ClassPathScanningCandidateComponentProvider(false);
        provider.setResourceLoader(resourceLoader);
        provider.addIncludeFilter(new AnnotationTypeFilter(McpModule.class));

        int registered = 0;
        int skippedDuplicate = 0;
        for (String basePackage : basePackages) {
            for (BeanDefinition bd : provider.findCandidateComponents(basePackage)) {
                String className = bd.getBeanClassName();
                if (className == null) {
                    continue;
                }
                String beanName = Introspector.decapitalize(ClassUtils.getShortName(className));

                if (registry.containsBeanDefinition(beanName)) {
                    // 兼容用户手动 @Component / 其他形式已注册的同名 Bean，不覆盖
                    BeanDefinition existing = registry.getBeanDefinition(beanName);
                    if (className.equals(existing.getBeanClassName())) {
                        log.debug("[McpModuleBeanDefinitionRegistrar] bean '{}' already registered for {}, skip",
                                beanName, className);
                    } else {
                        log.warn("[McpModuleBeanDefinitionRegistrar] bean name '{}' already taken by {}, "
                                        + "cannot register @McpModule class {}; consider renaming one of them",
                                beanName, existing.getBeanClassName(), className);
                    }
                    skippedDuplicate++;
                    continue;
                }

                registry.registerBeanDefinition(beanName, bd);
                registered++;
                log.debug("[McpModuleBeanDefinitionRegistrar] registered @McpModule bean '{}' = {}",
                        beanName, className);
            }
        }
        log.info("[McpModuleBeanDefinitionRegistrar] scanned basePackages={}, registered={}, skipped={}",
                basePackages, registered, skippedDuplicate);
    }

    /**
     * 解析扫描根包，按优先级：用户显式配置 > 项目级约定 > Spring Boot AutoConfigurationPackages。
     */
    private List<String> resolveBasePackages(BeanDefinitionRegistry registry) {
        Set<String> packages = new LinkedHashSet<>();

        // 1. kalimdor.mcp.scan-base-packages（逗号分隔或 list 风格）
        if (environment != null) {
            String configured = environment.getProperty(PROP_SCAN_PACKAGES);
            if (StringUtils.hasText(configured)) {
                Arrays.stream(StringUtils.commaDelimitedListToStringArray(configured))
                        .map(String::trim)
                        .filter(StringUtils::hasText)
                        .forEach(packages::add);
            }
        }
        if (!packages.isEmpty()) {
            return new ArrayList<>(packages);
        }

        // 2. kalimdor.info.base-package（项目级约定，整个项目共享）
        if (environment != null) {
            String infoBase = environment.getProperty(PROP_INFO_BASE_PACKAGE);
            if (StringUtils.hasText(infoBase)) {
                packages.add(infoBase.trim());
            }
        }
        if (!packages.isEmpty()) {
            return new ArrayList<>(packages);
        }

        // 3. AutoConfigurationPackages 兜底（注意：仅含 @SpringBootApplication 所在包，
        //    若 @McpModule 类不在该包子树下会扫不到）
        try {
            List<String> autoConfigPackages = AutoConfigurationPackages.get((BeanFactory) registry);
            packages.addAll(autoConfigPackages);
        } catch (IllegalStateException ex) {
            log.debug("[McpModuleBeanDefinitionRegistrar] AutoConfigurationPackages unavailable: {}",
                    ex.getMessage());
        }

        return new ArrayList<>(packages);
    }

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        // 无需处理
    }
}
