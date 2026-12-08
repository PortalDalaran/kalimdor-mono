package io.github.portaldalaran.kalimdor.framework.dp.core.aop;

import io.github.portaldalaran.kalimdor.framework.dp.core.annotation.DataPermission;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@link DataPermissionContextHolder} ThreadLocal + LinkedList 栈行为。
 */
class DataPermissionContextHolderTest {

    @AfterEach
    void tearDown() {
        DataPermissionContextHolder.clear();
    }

    @Test
    @DisplayName("空栈 get → null；add → peek 返回最后一个；remove 恢复；最后一个 remove 清空 ThreadLocal")
    void stackBehaviour() {
        assertThat(DataPermissionContextHolder.get()).isNull();

        DataPermission a = dummy();
        DataPermission b = dummy();
        DataPermissionContextHolder.add(a);
        DataPermissionContextHolder.add(b);

        assertThat(DataPermissionContextHolder.get()).isSameAs(b);
        assertThat(DataPermissionContextHolder.getAll()).hasSize(2);

        DataPermission removed = DataPermissionContextHolder.remove();
        assertThat(removed).isSameAs(b);
        assertThat(DataPermissionContextHolder.get()).isSameAs(a);

        DataPermissionContextHolder.remove();
        assertThat(DataPermissionContextHolder.get()).isNull();
    }

    @Test
    @DisplayName("clear() 后 get()、getAll() 都空")
    void clear_emptiesEverything() {
        DataPermissionContextHolder.add(dummy());
        DataPermissionContextHolder.clear();

        assertThat(DataPermissionContextHolder.get()).isNull();
        List<DataPermission> all = DataPermissionContextHolder.getAll();
        assertThat(all).isNotNull();
        assertThat(all).isEmpty();
    }

    private static DataPermission dummy() {
        Map<String, Object> values = new HashMap<>();
        values.put("enable", true);
        values.put("includeRules", new Class[0]);
        values.put("excludeRules", new Class[0]);
        return (DataPermission) Proxy.newProxyInstance(
                DataPermission.class.getClassLoader(),
                new Class<?>[]{DataPermission.class},
                new AnnotationHandler(DataPermission.class, values)
        );
    }

    private static class AnnotationHandler implements InvocationHandler {
        private final Class<? extends Annotation> type;
        private final Map<String, Object> values;

        AnnotationHandler(Class<? extends Annotation> type, Map<String, Object> values) {
            this.type = type;
            this.values = values;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            if ("annotationType".equals(name)) return type;
            if ("toString".equals(name)) return "@" + type.getSimpleName();
            if ("hashCode".equals(name)) return System.identityHashCode(proxy);
            if ("equals".equals(name)) return proxy == args[0];
            return values.getOrDefault(name, method.getDefaultValue());
        }
    }
}
