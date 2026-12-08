package io.github.portaldalaran.kalimdor.framework.mcp.core.validation;

import io.github.portaldalaran.kalimdor.framework.core.exception.ServiceException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.Length;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static io.github.portaldalaran.kalimdor.framework.core.constant.ErrorCodeGlobalConstants.BAD_REQUEST;

/**
 * 按请求对象上的校验注解检查 MCP 入参，并给出和页面表单一致的必填说明。
 *
 * @author aohee@163.com
 */
public final class McpArgumentValidator {

    private McpArgumentValidator() {
    }

    /**
     * 校验一个已经反序列化的表单。空对象和缺字段都拒绝。
     *
     * @param validator Bean Validation
     * @param bean      工具入参
     */
    public static void validate(Validator validator, Object bean) {
        if (bean == null) {
            throw new ServiceException(BAD_REQUEST.getCode(), "参数不能为空");
        }
        Set<ConstraintViolation<Object>> violations = validator.validate(bean);
        if (violations.isEmpty()) {
            return;
        }
        String message = violations.stream()
                .map(McpArgumentValidator::messageOf)
                .distinct()
                .collect(Collectors.joining("；"));
        throw new ServiceException(BAD_REQUEST.getCode(), message);
    }

    /**
     * 类及其父类上标了非空注解的字段。
     *
     * @param type 入参类型
     * @return 必填字段
     */
    public static List<Field> requiredFields(Class<?> type) {
        List<Field> fields = new ArrayList<>();
        Class<?> current = type;
        while (current != null && current != Object.class) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) {
                    continue;
                }
                if (isRequired(field)) {
                    fields.add(field);
                }
            }
            current = current.getSuperclass();
        }
        return fields;
    }

    /**
     * 字段是否为页面意义上的必填。
     *
     * @param field 字段
     * @return 是否必填
     */
    public static boolean isRequired(Field field) {
        return field.getAnnotation(NotNull.class) != null
                || field.getAnnotation(NotEmpty.class) != null
                || field.getAnnotation(NotBlank.class) != null;
    }

    /**
     * 必填字段的提示。注解没写文案时返回空。
     *
     * @param field 字段
     * @return 提示文案
     */
    public static String requiredMessage(Field field) {
        NotNull notNull = field.getAnnotation(NotNull.class);
        if (notNull != null && readable(notNull.message())) {
            return notNull.message();
        }
        NotEmpty notEmpty = field.getAnnotation(NotEmpty.class);
        if (notEmpty != null && readable(notEmpty.message())) {
            return notEmpty.message();
        }
        NotBlank notBlank = field.getAnnotation(NotBlank.class);
        if (notBlank != null && readable(notBlank.message())) {
            return notBlank.message();
        }
        return null;
    }

    /**
     * 字段的中文名。从必填文案里去掉「不能为空」；没有中文文案时返回空。
     *
     * @param field 字段
     * @return 中文名
     */
    public static String fieldLabel(Field field) {
        String message = requiredMessage(field);
        if (message == null) {
            return null;
        }
        String suffix = "不能为空";
        if (message.endsWith(suffix) && message.length() > suffix.length()) {
            return message.substring(0, message.length() - suffix.length());
        }
        return message;
    }

    /**
     * 字符串字段的最大长度。没有 {@link Length} / {@link Size}，或未设置上限时返回空。
     *
     * @param field 字段
     * @return 最大字符数
     */
    public static Integer maxLength(Field field) {
        if (field.getType() != String.class) {
            return null;
        }
        Length length = field.getAnnotation(Length.class);
        if (length != null && length.max() < Integer.MAX_VALUE) {
            return length.max();
        }
        Size size = field.getAnnotation(Size.class);
        if (size != null && size.max() < Integer.MAX_VALUE) {
            return size.max();
        }
        return null;
    }

    /**
     * 字符串字段的最小长度。未设置或为 0 时返回空。
     *
     * @param field 字段
     * @return 最小字符数
     */
    public static Integer minLength(Field field) {
        if (field.getType() != String.class) {
            return null;
        }
        Length length = field.getAnnotation(Length.class);
        if (length != null && length.min() > 0) {
            return length.min();
        }
        Size size = field.getAnnotation(Size.class);
        if (size != null && size.min() > 0) {
            return size.min();
        }
        return null;
    }

    private static String messageOf(ConstraintViolation<Object> violation) {
        String message = violation.getMessage();
        if (readable(message)) {
            return message;
        }
        String path = violation.getPropertyPath() == null ? "" : violation.getPropertyPath().toString();
        return path.isEmpty() ? "参数不正确" : path + "不能为空";
    }

    private static boolean readable(String message) {
        return message != null && !message.isBlank() && !message.startsWith("{");
    }
}
