package io.github.portaldalaran.kalimdor.framework.core.databind;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import io.github.portaldalaran.kalimdor.framework.commons.json.JsonUtils;
import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;

import java.io.IOException;
import java.util.Objects;

/**
 * Enum序列化
 *
 * @author aohee@163.com
 */
public class EnumJsonSerializer<K, V> extends JsonSerializer<BaseEnum<K, V>> {
    @Override
    public void serialize(BaseEnum<K, V> baseEnum, JsonGenerator jsonGenerator, SerializerProvider serializerProvider) throws IOException {
        if (!Objects.isNull(baseEnum)) {
            jsonGenerator.writeObject(JsonUtils.toJsonString(baseEnum));
        }
    }
}
