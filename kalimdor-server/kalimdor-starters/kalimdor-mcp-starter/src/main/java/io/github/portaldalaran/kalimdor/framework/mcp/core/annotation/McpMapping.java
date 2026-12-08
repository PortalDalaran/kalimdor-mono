package io.github.portaldalaran.kalimdor.framework.mcp.core.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 将方法映射为 MCP 工具（协议层仍称为 tool）。
 * <p>
 * 校验规则（启动期 fail-fast）：
 * <ol>
 *   <li>{@link #name()} 必须匹配 {@code ^[a-z][a-z0-9_]{0,63}$}</li>
 *   <li>{@link #name()} 必须以 {@link McpModule#value()} 加下划线前缀（如 module=system 时 name 必须以 {@code system_} 开头）</li>
 *   <li>{@link #scope()} 不为空时遵循 {@code mcp:{module}:{resource}:{action}} 规范</li>
 * </ol>
 *
 * @author kalimdor
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface McpMapping {

    /**
     * 工具名（MCP 协议 tool name），全局唯一。
     */
    String name();

    /**
     * 工具描述（喂给 LLM 用，建议中英双语或与团队统一）。
     */
    String description();

    /**
     * 风险等级，决定线程池与限流策略。
     */
    RiskLevel risk() default RiskLevel.SAFE;

    /**
     * 与 {@code @PreAuthorize} 相同的权限码。为空则不在 MCP 层做菜单校验。
     * 多个值表示满足任一即可。
     */
    String[] permission() default {};

    /**
     * OAuth2 scope，例如 {@code mcp:system:user:query}。
     * <p>
     * 客户端 token 必须包含此 scope（或通配 scope）才能调用。空字符串表示无 scope 校验
     * （仅依赖 {@code @PreAuthorize} 等 RBAC 校验）。
     */
    String scope() default "";

    /**
     * 单工具超时（秒）。0 表示跟随 {@link RiskLevel} 对应的默认超时配置。
     */
    int timeoutSeconds() default 0;

    /**
     * 是否允许跨租户操作（绕过 OAuth2Client 绑定的 tenantId）。
     * <p>
     * 默认 false。设为 true 时需要 {@link #scope()} 包含 {@code mcp:*}，否则启动期 fail-fast。
     */
    boolean superTenant() default false;
}
