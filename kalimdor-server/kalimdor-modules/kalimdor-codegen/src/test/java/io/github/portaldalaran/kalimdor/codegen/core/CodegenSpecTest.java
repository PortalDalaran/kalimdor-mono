package io.github.portaldalaran.kalimdor.codegen.core;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link CodegenSpec} 入参校验和派生名。不合约定必须抛异常，不能生出半对的代码。
 *
 * @author aohee@163.com
 */
class CodegenSpecTest {

    @Test
    @DisplayName("派生权限前缀、URL 和大小写变体")
    void derivedNames() {
        CodegenSpec spec = demo();

        assertEquals("demoItem", spec.entityCamel());
        assertEquals("DEMO_ITEM", spec.entityUpperSnake());
        assertEquals("demo:item", spec.permissionPrefix());
        assertEquals("/demo/item", spec.urlPath());
    }

    @Test
    @DisplayName("module 不是小写标识符时拒绝")
    void rejectModule() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new CodegenSpec("Demo", "DemoItem", "demo_item", "item", "演示内容", "1_002_001"));
        assertTrue(ex.getMessage().contains("module"));
    }

    @Test
    @DisplayName("entity 不是 PascalCase 时拒绝")
    void rejectEntity() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new CodegenSpec("demo", "demoItem", "demo_item", "item", "演示内容", "1_002_001"));
        assertTrue(ex.getMessage().contains("entity"));
    }

    @Test
    @DisplayName("table 不是 lower_snake_case 时拒绝")
    void rejectTable() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new CodegenSpec("demo", "DemoItem", "DemoItem", "item", "演示内容", "1_002_001"));
        assertTrue(ex.getMessage().contains("table"));
    }

    @Test
    @DisplayName("resource 含大写时拒绝")
    void rejectResource() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new CodegenSpec("demo", "DemoItem", "demo_item", "Item", "演示内容", "1_002_001"));
        assertTrue(ex.getMessage().contains("resource"));
    }

    @Test
    @DisplayName("displayName 为空白时拒绝")
    void rejectBlankDisplayName() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new CodegenSpec("demo", "DemoItem", "demo_item", "item", "  ", "1_002_001"));
        assertTrue(ex.getMessage().contains("displayName"));
    }

    @Test
    @DisplayName("errorCodeGroup 不是 1_002_001 这种三段时拒绝")
    void rejectErrorCodeGroup() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new CodegenSpec("demo", "DemoItem", "demo_item", "item", "演示内容", "1002001"));
        assertTrue(ex.getMessage().contains("errorCodeGroup"));
    }

    static CodegenSpec demo() {
        return new CodegenSpec("demo", "DemoItem", "demo_item", "item", "演示内容", "1_002_001");
    }
}
