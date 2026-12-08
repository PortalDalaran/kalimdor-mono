package io.github.portaldalaran.kalimdor.framework.mcp.core.executor;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.github.portaldalaran.kalimdor.framework.mcp.config.McpProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Cursor MCP 客户端要求 structuredContent 必须为 JSON 对象（record），不能是数组/标量。
 */
class McpStructuredContentCursorCompatTest {

    private McpMappingExecutor executor;
    private Method wrapPlainToolResult;

    @BeforeEach
    void setUp() throws Exception {
        // wrapPlainToolResult 仅使用 objectMapper，其余依赖可为 null
        executor = new McpMappingExecutor(
                null, null, null, null, null,
                new McpProperties(),
                new ObjectMapper(),
                null, null, null
        );
        wrapPlainToolResult = McpMappingExecutor.class
                .getDeclaredMethod("wrapPlainToolResult", Object.class);
        wrapPlainToolResult.setAccessible(true);
    }

    @Test
    void listResult_shouldWrapAsItemsObject() throws Exception {
        ObjectNode wrapper = (ObjectNode) wrapPlainToolResult.invoke(executor,
                List.of(Map.of("id", 1, "name", "kalimdor"), Map.of("id", 6, "name", "hiliving")));

        JsonNode structured = wrapper.get("structuredContent");
        assertTrue(structured.isObject(), "structuredContent must be object, was: " + structured);
        assertTrue(structured.has("items"));
        assertTrue(structured.get("items").isArray());
        assertEquals(2, structured.get("items").size());
        assertEquals("kalimdor", structured.get("items").get(0).get("name").asText());
    }

    @Test
    void arrayResult_shouldWrapAsItemsObject() throws Exception {
        ObjectNode wrapper = (ObjectNode) wrapPlainToolResult.invoke(executor,
                (Object) new String[]{"a", "b"});

        JsonNode structured = wrapper.get("structuredContent");
        assertTrue(structured.isObject());
        assertTrue(structured.get("items").isArray());
        assertEquals(2, structured.get("items").size());
    }

    @Test
    void scalarResult_shouldWrapAsValueObject() throws Exception {
        ObjectNode wrapper = (ObjectNode) wrapPlainToolResult.invoke(executor, "ping");

        JsonNode structured = wrapper.get("structuredContent");
        assertTrue(structured.isObject());
        assertEquals("ping", structured.get("value").asText());
    }

    @Test
    void objectResult_shouldRemainObject() throws Exception {
        ObjectNode wrapper = (ObjectNode) wrapPlainToolResult.invoke(executor,
                Map.of("ok", true));

        JsonNode structured = wrapper.get("structuredContent");
        assertTrue(structured.isObject());
        assertTrue(structured.get("ok").asBoolean());
        assertTrue(!structured.has("items"));
        assertTrue(!structured.has("value"));
    }
}
