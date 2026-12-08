package io.github.portaldalaran.kalimdor.framework.dp.core.rule;

import io.github.portaldalaran.kalimdor.framework.dp.core.annotation.DataPermission;
import io.github.portaldalaran.kalimdor.framework.dp.core.aop.DataPermissionContextHolder;
import net.sf.jsqlparser.expression.Alias;
import net.sf.jsqlparser.expression.Expression;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@link DataPermissionRuleFactoryImpl} 六个分支的窄测。
 */
class DataPermissionRuleFactoryImplTest {

    private static class RuleA implements DataPermissionRule {
        @Override public Set<String> getTableNames() { return Set.of("a"); }
        @Override public Expression getExpression(String t, Alias a) { return null; }
    }

    private static class RuleB implements DataPermissionRule {
        @Override public Set<String> getTableNames() { return Set.of("b"); }
        @Override public Expression getExpression(String t, Alias a) { return null; }
    }

    private RuleA ruleA;
    private RuleB ruleB;
    private DataPermissionRuleFactoryImpl factory;

    @BeforeEach
    void setUp() {
        ruleA = new RuleA();
        ruleB = new RuleB();
        factory = new DataPermissionRuleFactoryImpl(Arrays.asList(ruleA, ruleB));
        DataPermissionContextHolder.clear();
    }

    @AfterEach
    void tearDown() {
        DataPermissionContextHolder.clear();
    }

    @Test
    @DisplayName("空 rules → 返回空列表")
    void emptyRules_returnsEmpty() {
        DataPermissionRuleFactoryImpl empty = new DataPermissionRuleFactoryImpl(Collections.emptyList());
        assertThat(empty.getDataPermissionRule("any")).isEmpty();
    }

    @Test
    @DisplayName("未配置 @DataPermission → 默认开启所有规则")
    void noAnnotation_returnsAll() {
        assertThat(factory.getDataPermissionRule("mapped")).containsExactly(ruleA, ruleB);
    }

    @Test
    @DisplayName("已配置 enable=false → 返回空列表")
    void disabled_returnsEmpty() {
        DataPermissionContextHolder.add(dataPermission(false, new Class[0], new Class[0]));
        assertThat(factory.getDataPermissionRule("mapped")).isEmpty();
    }

    @Test
    @DisplayName("includeRules 非空 → 只保留 RuleA")
    void includeRules_filters() {
        DataPermissionContextHolder.add(dataPermission(true, new Class[]{RuleA.class}, new Class[0]));

        List<DataPermissionRule> result = factory.getDataPermissionRule("mapped");
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isInstanceOf(RuleA.class);
    }

    @Test
    @DisplayName("excludeRules 非空 → 排除 RuleA，留 RuleB")
    void excludeRules_filtersOut() {
        DataPermissionContextHolder.add(dataPermission(true, new Class[0], new Class[]{RuleA.class}));

        List<DataPermissionRule> result = factory.getDataPermissionRule("mapped");
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isInstanceOf(RuleB.class);
    }

    @Test
    @DisplayName("enable=true 且 include/exclude 都空 → 返回所有规则")
    void enabledAllPresent_returnsAll() {
        DataPermissionContextHolder.add(dataPermission(true, new Class[0], new Class[0]));
        assertThat(factory.getDataPermissionRule("mapped")).hasSize(2);
    }

    /** 动态代理构造 {@link DataPermission} 注解实例。 */
    private static DataPermission dataPermission(boolean enable,
                                                 Class<? extends DataPermissionRule>[] includeRules,
                                                 Class<? extends DataPermissionRule>[] excludeRules) {
        Map<String, Object> values = new HashMap<>();
        values.put("enable", enable);
        values.put("includeRules", includeRules);
        values.put("excludeRules", excludeRules);
        return (DataPermission) Proxy.newProxyInstance(
                DataPermission.class.getClassLoader(),
                new Class<?>[]{DataPermission.class},
                new AnnotationHandler(DataPermission.class, values)
        );
    }

    private static class AnnotationHandler implements InvocationHandler {
        private final Class<? extends Annotation> annotationType;
        private final Map<String, Object> values;

        AnnotationHandler(Class<? extends Annotation> annotationType, Map<String, Object> values) {
            this.annotationType = annotationType;
            this.values = values;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            if ("annotationType".equals(name)) return annotationType;
            if ("toString".equals(name)) return "@" + annotationType.getSimpleName();
            if ("hashCode".equals(name)) return System.identityHashCode(proxy);
            if ("equals".equals(name)) return proxy == args[0];
            return values.getOrDefault(name, method.getDefaultValue());
        }
    }
}
