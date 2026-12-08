package io.github.portaldalaran.kalimdor.framework.core.utils;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import io.github.portaldalaran.kalimdor.framework.commons.json.databind.LocalDateTimeDeserializer;
import io.github.portaldalaran.kalimdor.framework.commons.json.databind.LocalDateTimeSerializer;
import io.github.portaldalaran.kalimdor.framework.commons.json.databind.NumberSerializer;
import io.github.portaldalaran.kalimdor.framework.core.databind.EnumJsonDeserializer;
import io.github.portaldalaran.kalimdor.framework.core.databind.EnumJsonSerializer;
import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Jackson 工具类
 *
 * @author aohee@163.com
 */
public class JacksonUtils {

    private static ObjectMapper objectMapper = new ObjectMapper();

    static {
        // 对象的所有字段全部列入，还是其他的选项，可以忽略null等
        objectMapper.setSerializationInclusion(JsonInclude.Include.ALWAYS);
        // 设置Date类型的序列化及反序列化格式
        objectMapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));

        // 忽略空Bean转json的错误
        objectMapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        // 忽略未知属性，防止json字符串中存在，java对象中不存在对应属性的情况出现错误
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        // 注册一个时间序列化及反序列化的处理模块，用于解决jdk8中localDateTime等的序列化问题
        objectMapper.registerModule(new JavaTimeModule());

        // 接口不能反序列化，需要把@JsonDeserialize(using = EnumJsonDeserializer.class) 配置到接口中
        SimpleModule baseEnumModule = new SimpleModule();
        baseEnumModule.addSerializer(Long.class, NumberSerializer.INSTANCE)
                .addSerializer(Long.TYPE, NumberSerializer.INSTANCE)
                .addSerializer(LocalDateTime.class, LocalDateTimeSerializer.INSTANCE)
                .addDeserializer(LocalDateTime.class, LocalDateTimeDeserializer.INSTANCE)
                .addSerializer(LocalDate.class, new LocalDateSerializer(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
                .addDeserializer(LocalDate.class, new LocalDateDeserializer(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
                .addSerializer(BaseEnum.class, new EnumJsonSerializer())
                .addDeserializer(BaseEnum.class, new EnumJsonDeserializer<>());
        objectMapper.registerModule(baseEnumModule);
    }

    /**
     * 根据对象返回json串
     *
     * @param object
     * @return String
     */
    public static String toJson(Object object) throws JsonProcessingException {
        return objectMapper.writeValueAsString(object);
    }

    public static <T> T parse(String jsonString, Class<T> clazz) throws JsonProcessingException {
        return objectMapper.readValue(jsonString, clazz);
    }

    public static <T> T parse(String jsonString, TypeReference<T> type) throws JsonProcessingException {
        return objectMapper.readValue(jsonString, type);
    }

    public static <T> T parse(String jsonString, Class collectionClass, Class elementClass) throws JsonProcessingException {
        return objectMapper.readValue(jsonString, objectMapper.getTypeFactory().constructCollectionType(collectionClass, elementClass));
    }

    public static JsonNode parse(String jsonString) throws JsonProcessingException {
        return objectMapper.readTree(jsonString);
    }

}
