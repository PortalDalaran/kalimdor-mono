package io.github.portaldalaran.kalimdor.framework.core.databind;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.deser.ContextualDeserializer;
import io.github.portaldalaran.kalimdor.framework.core.enums.vo.EnumVO;
import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.IOException;
import java.util.Objects;

/**
 * Enum 反序列化
 *
 * @author aohee@163.com
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class EnumJsonDeserializer<K, V> extends JsonDeserializer<BaseEnum<K, V>> implements ContextualDeserializer {
    private Class<?> clazz;

    @Override
    @SuppressWarnings("Unchecked")
    public BaseEnum<K, V> deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException {
        Class<?> enumClass = clazz;
        if (Objects.isNull(enumClass) || !enumClass.isEnum()) {
            return null;
        }
        String code;
        //如果返序列化，对应字段传的值不是code,而是对象，则自己解析一下
        if (jsonParser.getCurrentToken() == JsonToken.START_OBJECT) {
            EnumVO enumVO = deserializationContext.readValue(jsonParser, EnumVO.class);
            code = enumVO.getCode();
        } else {
            code = jsonParser.getText();
        }
        BaseEnum<K, V>[] enumConstants = (BaseEnum<K, V>[]) enumClass.getEnumConstants();
        for (BaseEnum<K, V> e : enumConstants) {
            if (e.code().toString().equals(code)) {
                return e;
            }
        }
        return null;
    }

    @Override
    public JsonDeserializer<BaseEnum<K, V>> createContextual(DeserializationContext deserializationContext, BeanProperty beanProperty) {
        Class<?> rawClass = deserializationContext.getContextualType().getRawClass();
        EnumJsonDeserializer<K, V> ejd = new EnumJsonDeserializer<>();
        ejd.setClazz(rawClass);
        return ejd;
    }
}
