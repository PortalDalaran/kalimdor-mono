package io.github.portaldalaran.kalimdor.framework.web.desensitize.core.base.serializer;


import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import io.github.portaldalaran.kalimdor.framework.commons.cache.SingletonManager;
import io.github.portaldalaran.kalimdor.framework.commons.clazz.ReflectionUtils;
import io.github.portaldalaran.kalimdor.framework.web.desensitize.core.base.annotation.Desensitize;
import io.github.portaldalaran.kalimdor.framework.web.desensitize.core.base.handler.DesensitizationHandler;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Field;

/**
 * 脱敏序列化器
 * <p>
 * 实现 JSON 返回数据时，使用 {@link DesensitizationHandler} 对声明脱敏注解的字段，进行脱敏处理。
 *
 * @author aohee@163.com
 */
@SuppressWarnings("rawtypes")
public class StringDesensitizeSerializer extends StdSerializer<String> implements ContextualSerializer {

    @Getter
    @Setter
    private DesensitizationHandler desensitizationHandler;

    /**
     * 字段上的具体脱敏注解（如 {@code @MobileDesensitize}），而非元注解 {@link Desensitize}。
     * <p>
     * 处理器需要读取具体注解上的 prefixKeep/suffixKeep 等属性，因此不能传入合成的 {@link Desensitize} 代理。
     */
    @Getter
    @Setter
    private Annotation desensitizeAnnotation;

    protected StringDesensitizeSerializer() {
        super(String.class);
    }

    @Override
    public JsonSerializer<?> createContextual(SerializerProvider serializerProvider, BeanProperty beanProperty) {
        Desensitize annotation = beanProperty.getAnnotation(Desensitize.class);
        if (annotation == null) {
            return this;
        }
        // 创建一个 StringDesensitizeSerializer 对象，使用 Desensitize 对应的处理器
        StringDesensitizeSerializer serializer = new StringDesensitizeSerializer();
        serializer.setDesensitizationHandler(SingletonManager.get(annotation.handler()));
        serializer.setDesensitizeAnnotation(findConcreteDesensitizeAnnotation(beanProperty));
        return serializer;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializerProvider) throws IOException {
        if (StringUtils.isBlank(value)) {
            gen.writeNull();
            return;
        }
        Annotation annotation = this.desensitizeAnnotation;
        // 兼容未走 createContextual 的场景：从当前字段再解析一次具体注解
        if (annotation == null) {
            Field field = getField(gen);
            annotation = findConcreteDesensitizeAnnotation(field);
        }
        if (annotation != null && this.desensitizationHandler != null) {
            value = this.desensitizationHandler.desensitize(value, annotation);
        }
        gen.writeString(value);
    }

    /**
     * 从 BeanProperty 上查找带有 {@link Desensitize} 元注解的具体脱敏注解。
     */
    private static Annotation findConcreteDesensitizeAnnotation(BeanProperty beanProperty) {
        if (beanProperty == null || beanProperty.getMember() == null) {
            return null;
        }
        AnnotatedElement annotated = beanProperty.getMember().getAnnotated();
        return findConcreteDesensitizeAnnotation(annotated);
    }

    /**
     * 从字段/方法上查找带有 {@link Desensitize} 元注解的具体脱敏注解（如 MobileDesensitize）。
     * <p>
     * 注意：不能使用 {@code AnnotationUtils.getAnnotation(..., Desensitize.class)}，
     * 它会返回合成的 {@link Desensitize} 代理，无法强转为具体注解类型。
     */
    private static Annotation findConcreteDesensitizeAnnotation(AnnotatedElement element) {
        if (element == null) {
            return null;
        }
        for (Annotation annotation : element.getDeclaredAnnotations()) {
            if (annotation.annotationType().isAnnotationPresent(Desensitize.class)) {
                return annotation;
            }
        }
        return null;
    }

    /**
     * 获取字段
     *
     * @param generator JsonGenerator
     * @return 字段
     */
    private Field getField(JsonGenerator generator) {
        String currentName = generator.getOutputContext().getCurrentName();
        Object currentValue = generator.currentValue();
        return ReflectionUtils.getAccessibleField(currentValue, currentName);
    }

}
