package io.github.portaldalaran.kalimdor.framework.commons.utils;

import io.github.portaldalaran.kalimdor.framework.commons.collection.CollectionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.PropertyUtils;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.function.Consumer;

/**
 * Bean 工具类
 * <p>
 * 1. 使用 Apache Commons BeanUtils 作为实现类
 * 2. 针对复杂的对象转换，建议使用 MapStruct
 *
 * @author aohee@163.com
 */
@Slf4j
public class BeanUtils {

    /**
     * 将对象转换为指定类型
     */
    public static <T> T toBean(Object source, Class<T> targetClass) {
        if (source == null) {
            return null;
        }
        try {
            T target = targetClass.getDeclaredConstructor().newInstance();
            BeanUtils.copyProperties(target, source);
            return target;
        } catch (Exception e) {
            log.error("Bean转换失败", e);
            throw new RuntimeException("Bean转换失败", e);
        }
    }

    /**
     * 将对象转换为指定类型，并对转换后的对象进行处理
     */
    public static <T> T toBean(Object source, Class<T> targetClass, Consumer<T> peek) {
        T target = toBean(source, targetClass);
        if (target != null && peek != null) {
            peek.accept(target);
        }
        return target;
    }

    /**
     * 将列表转换为指定类型的列表
     */
    public static <S, T> List<T> toBean(List<S> source, Class<T> targetType) {
        if (source == null) {
            return null;
        }
        return CollectionUtils.convertList(source, s -> toBean(s, targetType));
    }

    /**
     * 将列表转换为指定类型的列表，并对每个转换后的对象进行处理
     */
    public static <S, T> List<T> toBean(List<S> source, Class<T> targetType, Consumer<T> peek) {
        List<T> list = toBean(source, targetType);
        if (list != null && peek != null) {
            list.forEach(peek);
        }
        return list;
    }


    /**
     * 复制属性
     */
    public static void copyProperties(Object target, Object source) {
        if (source == null || target == null) {
            return;
        }
        try {
            org.apache.commons.beanutils.BeanUtils.copyProperties(target, source);
        } catch (IllegalAccessException | InvocationTargetException e) {
            log.error("属性复制失败", e);
        }
        copyFields(target, source);
    }

    private static void copyFields(Object target, Object source) {
        Class<?> sourceClass = source.getClass();
        while (sourceClass != null && sourceClass != Object.class) {
            Field[] fields = sourceClass.getDeclaredFields();
            for (Field field : fields) {
                if (field.isSynthetic()) {
                    continue;
                }
                int modifiers = field.getModifiers();
                if (Modifier.isStatic(modifiers)) {
                    continue;
                }
                try {
                    Field targetField = findField(target.getClass(), field.getName());
                    if (targetField == null) {
                        continue;
                    }
                    if (Modifier.isStatic(targetField.getModifiers()) || Modifier.isFinal(targetField.getModifiers())) {
                        continue;
                    }
                    if (!targetField.getType().isAssignableFrom(field.getType())) {
                        continue;
                    }
                    field.setAccessible(true);
                    Object value = field.get(source);
                    targetField.setAccessible(true);
                    targetField.set(target, value);
                } catch (IllegalAccessException ignored) {
                }
            }
            sourceClass = sourceClass.getSuperclass();
        }
    }

    private static Field findField(Class<?> clazz, String name) {
        Class<?> targetClass = clazz;
        while (targetClass != null && targetClass != Object.class) {
            try {
                return targetClass.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
            }
            targetClass = targetClass.getSuperclass();
        }
        return null;
    }

    /**
     * 复制属性（指定属性）
     */
    public static void copyProperties(Object target, Object source, String... properties) {
        if (source == null || target == null || properties == null) {
            return;
        }
        try {
            for (String property : properties) {
                Object value = PropertyUtils.getProperty(source, property);
                PropertyUtils.setProperty(target, property, value);
            }
        } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            log.error("属性复制失败", e);
            throw new RuntimeException("属性复制失败", e);
        }
    }
}
