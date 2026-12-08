package io.github.portaldalaran.kalimdor.framework.commons.json.databind;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * LocalDateTime 反序列化：兼容 JSON 数字（毫秒时间戳）与常见日期时间字符串。
 * <p>
 * 字符串支持 {@link DateTimeFormatter#ISO_LOCAL_DATE_TIME}（含 {@code T}）以及 {@code yyyy-MM-dd HH:mm:ss}。
 *
 * @author 老五
 */
public class TimestampLocalDateTimeDeserializer extends JsonDeserializer<LocalDateTime> {

    public static final TimestampLocalDateTimeDeserializer INSTANCE = new TimestampLocalDateTimeDeserializer();

    private static final DateTimeFormatter SPACE_SEPARATED =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public LocalDateTime deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        JsonToken token = p.currentToken();
        if (token == JsonToken.VALUE_NULL) {
            return null;
        }
        if (token == JsonToken.VALUE_STRING) {
            String text = p.getText().trim();
            if (text.isEmpty()) {
                return null;
            }
            return parseFromString(p, text);
        }
        if (token == JsonToken.VALUE_NUMBER_INT || token == JsonToken.VALUE_NUMBER_FLOAT) {
            return LocalDateTime.ofInstant(Instant.ofEpochMilli(p.getLongValue()), ZoneId.systemDefault());
        }
        return (LocalDateTime) ctxt.handleUnexpectedToken(LocalDateTime.class, p);
    }

    private static LocalDateTime parseFromString(JsonParser p, String text) throws InvalidFormatException {
        try {
            return LocalDateTime.parse(text, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        } catch (DateTimeParseException ignored) {
            // fall through
        }
        try {
            return LocalDateTime.parse(text, SPACE_SEPARATED);
        } catch (DateTimeParseException ignored) {
            // fall through
        }
        throw InvalidFormatException.from(
                p,
                "无法解析为 LocalDateTime，请传毫秒时间戳数字，或使用 ISO-8601（如 2026-05-17T10:25:07）或 yyyy-MM-dd HH:mm:ss",
                text,
                LocalDateTime.class);
    }
}
