package io.github.portaldalaran.kalimdor.framework.commons.cache;

import lombok.extern.slf4j.Slf4j;
import org.springframework.util.Assert;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * 单例对象管理器
 * 提供单例对象的统一管理，当调用get方法时，如果对象池中存在此对象，返回此对象，否则创建新对象返回
 *
 * @author aohee@163.com
 */
@Slf4j
public class SingletonManager {
    private static final Map<String, Object> INSTANCE_POOL = new ConcurrentHashMap<>();

    private SingletonManager() {
        throw new UnsupportedOperationException("工具类不能实例化");
    }

    /**
     * 获取指定类的单例对象
     *
     * @param clazz 类
     * @param <T>   对象类型
     * @return 单例对象
     */
    public static <T> T get(Class<T> clazz) {
        Assert.notNull(clazz, "类不能为空");
        return get(clazz.getName(), () -> createInstance(clazz));
    }

    /**
     * 获取指定键的单例对象
     *
     * @param key      键
     * @param supplier 对象供应商
     * @param <T>      对象类型
     * @return 单例对象
     */
    @SuppressWarnings("unchecked")
    public static <T> T get(String key, Supplier<T> supplier) {
        Assert.hasText(key, "键不能为空");
        Assert.notNull(supplier, "对象供应商不能为空");

        return (T) INSTANCE_POOL.computeIfAbsent(key, k -> {
            try {
                return supplier.get();
            } catch (Exception e) {
                log.error("创建单例对象失败: {}", k, e);
                throw new RuntimeException("创建单例对象失败: " + k, e);
            }
        });
    }

    /**
     * 注册单例对象
     *
     * @param instance 实例对象
     * @param <T>      对象类型
     */
    public static <T> void register(T instance) {
        Assert.notNull(instance, "实例对象不能为空");
        register(instance.getClass().getName(), instance);
    }

    /**
     * 注册单例对象
     *
     * @param key      键
     * @param instance 实例对象
     * @param <T>      对象类型
     */
    public static <T> void register(String key, T instance) {
        Assert.hasText(key, "键不能为空");
        Assert.notNull(instance, "实例对象不能为空");

        INSTANCE_POOL.put(key, instance);
        log.debug("注册单例对象: {}", key);
    }

    /**
     * 移除单例对象
     *
     * @param clazz 类
     */
    public static void remove(Class<?> clazz) {
        Assert.notNull(clazz, "类不能为空");
        remove(clazz.getName());
    }

    /**
     * 移除单例对象
     *
     * @param key 键
     */
    public static void remove(String key) {
        Assert.hasText(key, "键不能为空");
        INSTANCE_POOL.remove(key);
        log.debug("移除单例对象: {}", key);
    }

    /**
     * 获取所有已注册的类
     *
     * @return 类集合
     */
    public static Set<Class<?>> getRegisteredClasses() {
        return INSTANCE_POOL.values().stream()
                .map(Object::getClass)
                .collect(Collectors.toSet());
    }

    /**
     * 检查是否存在指定类的单例对象
     *
     * @param clazz 类
     * @return 是否存在
     */
    public static boolean contains(Class<?> clazz) {
        Assert.notNull(clazz, "类不能为空");
        return INSTANCE_POOL.containsKey(clazz.getName());
    }

    /**
     * 清空所有单例对象
     */
    public static void clear() {
        INSTANCE_POOL.clear();
        log.debug("清空所有单例对象");
    }

    /**
     * 获取已注册对象数量
     *
     * @return 对象数量
     */
    public static int size() {
        return INSTANCE_POOL.size();
    }

    private static <T> T createInstance(Class<T> clazz) {
        try {
            return clazz.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            log.error("创建实例失败: {}", clazz.getName(), e);
            throw new RuntimeException("创建实例失败: " + clazz.getName(), e);
        }
    }
}