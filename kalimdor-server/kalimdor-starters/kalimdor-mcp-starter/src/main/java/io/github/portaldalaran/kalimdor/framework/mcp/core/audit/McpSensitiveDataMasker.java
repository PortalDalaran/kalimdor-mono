package io.github.portaldalaran.kalimdor.framework.mcp.core.audit;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 审计前对参数 JSON 进行字段名脱敏。
 *
 * @author kalimdor
 */
public class McpSensitiveDataMasker {

    private static final String MASK = "***";

    private final ObjectMapper objectMapper;
    private final Set<String> maskFieldsLower;

    public McpSensitiveDataMasker(ObjectMapper objectMapper, List<String> maskFields) {
        this.objectMapper = objectMapper;
        this.maskFieldsLower = new HashSet<>();
        if (maskFields != null) {
            for (String s : maskFields) {
                if (s != null && !s.isEmpty()) {
                    maskFieldsLower.add(s.toLowerCase());
                }
            }
        }
    }

    /**
     * 脱敏并返回 JSON 字符串（深拷贝，原对象不修改）。
     */
    public String mask(JsonNode arguments) {
        if (arguments == null || arguments.isNull()) {
            return null;
        }
        JsonNode copy = arguments.deepCopy();
        maskInPlace(copy);
        try {
            return objectMapper.writeValueAsString(copy);
        } catch (Exception e) {
            return "<mask-failed>";
        }
    }

    private void maskInPlace(JsonNode node) {
        if (node == null) {
            return;
        }
        if (node.isObject()) {
            ObjectNode obj = (ObjectNode) node;
            Iterator<Map.Entry<String, JsonNode>> it = obj.fields();
            while (it.hasNext()) {
                Map.Entry<String, JsonNode> e = it.next();
                if (maskFieldsLower.contains(e.getKey().toLowerCase())) {
                    obj.put(e.getKey(), MASK);
                } else {
                    maskInPlace(e.getValue());
                }
            }
        } else if (node.isArray()) {
            for (JsonNode child : node) {
                maskInPlace(child);
            }
        }
    }
}
