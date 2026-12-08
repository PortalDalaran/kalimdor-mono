package io.github.portaldalaran.kalimdor.framework.commons.utils;


import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Set;
import java.util.regex.Pattern;

/**
 * 校验工具类
 *
 * @author aohee@163.com
 */
public class ValidationUtils {

    /**
     * 懒加载默认 {@link Validator}（线程安全）。避免每次 {@link #validate(Object, Class[])} 都新建
     * {@link jakarta.validation.ValidatorFactory}。
     * <p>
     * 运行时需要 classpath 上存在 Bean Validation <strong>实现</strong>（如 {@code hibernate-validator}），
     * 仅有 {@code jakarta.validation-api} 会在首次校验时抛出 “找不到 Provider” 类异常。
     */
    private static class DefaultValidatorHolder {
        private static final Validator INSTANCE =
                Validation.buildDefaultValidatorFactory().getValidator();
    }

    public static boolean isMobile(String mobile) {
        Pattern pattern = Pattern.compile(RegexUtils.MOBILE);
        return StringUtils.hasText(mobile)
                && pattern.matcher(mobile).matches();
    }

    /**
     * 使用默认工厂校验。依赖环境中已注册的 BV 实现（Spring Boot Web 场景通常已满足）。
     *
     * @see DefaultValidatorHolder
     */
    public static void validate(Object object, Class<?>... groups) {
        validate(DefaultValidatorHolder.INSTANCE, object, groups);
    }

    public static <T> void validate(Validator validator, T object, Class<?>... groups) {
        Set<ConstraintViolation<T>> constraintViolations = validator.validate(object, groups);
        if (!CollectionUtils.isEmpty(constraintViolations)) {
            throw new ConstraintViolationException(constraintViolations);
        }
    }

}
