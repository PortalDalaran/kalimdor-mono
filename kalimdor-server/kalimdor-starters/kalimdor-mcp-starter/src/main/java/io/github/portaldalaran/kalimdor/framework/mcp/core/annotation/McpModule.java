package io.github.portaldalaran.kalimdor.framework.mcp.core.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记一个类为 MCP 工具提供方，归属到指定 module。
 * <p>
 * 使用方式：
 * <pre>
 * &#64;McpModule("system")
 * public class DictMcpAction {
 *     &#64;McpMapping(name = "system_dict_type_find", ...)
 *     public Object getDictType(...) { ... }
 * }
 *
 * &#64;McpModule("system")
 * public class NotifyMessageMcpAction {
 *     ...
 * }
 * </pre>
 * <p>
 * <b>关于 Spring Bean 注册</b>：
 * 本注解 <b>不再</b> 元注解 {@code @Component}，以避免 Spring {@code AnnotationBeanNameGenerator}
 * 把 {@link #value()}（module 名）当作 Spring bean name，进而在同一 module 下存在多个 Action 类时
 * 出现 {@code "Annotation-specified bean name 'system' for bean class ... conflicts with existing,
 * non-compatible bean definition of same name and class ..."} 的启动异常。
 * <p>
 * 改由 {@code McpModuleBeanDefinitionRegistrar} 在启动期扫描所有 {@code @McpModule} 类并以
 * 类简名（camelCase，例如 {@code dictMcpAction}、{@code notifyMessageMcpAction}）作为 bean name
 * 注册。同 module 多 Action 类天然不冲突；用户侧仍然可以使用 {@code @Autowired} / {@code @Resource} 注入。
 * <p>
 * 启动期由 {@code McpModuleRegistrar} 扫描，按 {@link #value()} 分组注册到对应 endpoint
 * （{@code /mcp-api/{value}}）。
 *
 * @author kalimdor
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface McpModule {

    /**
     * Module 名称，必须匹配正则 {@code ^[a-z][a-z0-9_]{0,31}$}，
     * 且作为该类下所有 {@link McpMapping#name()} 的前缀（{@code module_xxx_yyy}）。
     * <p>
     * <b>注意</b>：此值 <b>不会</b> 被用作 Spring bean name，仅用于 MCP 协议层的 module 分组。
     * 允许多个类共享同一个 module（例如 {@code system} 下并存 {@code DictMcpAction} + {@code NotifyMessageMcpAction}）。
     */
    String value();
}
