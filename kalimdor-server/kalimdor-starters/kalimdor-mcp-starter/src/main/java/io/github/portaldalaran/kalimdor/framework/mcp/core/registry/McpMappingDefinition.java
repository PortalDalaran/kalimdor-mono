package io.github.portaldalaran.kalimdor.framework.mcp.core.registry;

import com.fasterxml.jackson.databind.node.ObjectNode;
import io.github.portaldalaran.kalimdor.framework.mcp.core.annotation.McpMapping;
import io.github.portaldalaran.kalimdor.framework.mcp.core.annotation.RiskLevel;
import lombok.Builder;
import lombok.Data;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.List;

/**
 * MCP 映射定义（{@code @McpMapping} 方法的元数据，启动期由 {@link McpModuleRegistrar} 反射构建）。
 * <p>
 * 一条 {@link McpMappingDefinition} 对应 MCP 协议层暴露的一个 tool；命名上选用 Mapping 突出
 * 它是 Spring binding 层 ({@code @McpMapping}) 的描述对象，与协议层 {@code tools/list} 的 "tool"
 * 概念分别落地。
 *
 * @author kalimdor
 */
@Data
@Builder
public class McpMappingDefinition {

    /**
     * Module 名（来自 {@code @McpModule.value()}）。
     */
    private String module;

    /**
     * 工具名（来自 {@code @McpMapping.name()}），同时也是 MCP 协议层 tool name。
     */
    private String name;

    /**
     * 描述（来自 {@code @McpMapping.description()}）。
     */
    private String description;

    /**
     * 风险等级。
     */
    private RiskLevel risk;

    /**
     * OAuth2 scope。
     */
    private String scope;

    /**
     * 菜单权限码。为空表示 MCP 层不额外校验。
     */
    private String[] permissions;

    /**
     * 工具超时秒数（已经融合 {@link McpMapping#timeoutSeconds()} 与 {@link RiskLevel} 默认值）。
     */
    private int timeoutSeconds;

    /**
     * 是否跨租户。
     */
    private boolean superTenant;

    /**
     * 工具方法。
     */
    private Method method;

    /**
     * 工具方法所属 Bean（执行时反射调用此 Bean.method）。
     */
    private Object bean;

    /**
     * Bean 的目标类名（{@code AopUtils.getTargetClass(bean).getSimpleName()}）。
     * <p>
     * 启动期反射时一次性填入，便于在错误信息、可观测性日志、运维诊断接口中按 Bean 维度分组，
     * 避免每次都重新解包 AOP 代理。
     */
    private String beanClassName;

    /**
     * 工具方法名（{@code method.getName()}）。冗余存储便于日志/错误信息引用，不需要再反射。
     */
    private String methodName;

    /**
     * 形参元数据。
     */
    private List<ParamMeta> params;

    /**
     * JSON Schema（inputSchema），由 {@link #params} 推导。
     */
    private ObjectNode inputSchema;

    @Data
    @Builder
    public static class ParamMeta {
        /**
         * 形参名（reflection 拿到的 name，需要编译器 -parameters 选项；否则回退为 arg0/arg1）
         */
        private String name;
        private Class<?> type;
        private Parameter parameter;
        /**
         * {@code @McpParam.description()}，可空
         */
        private String description;
        /**
         * {@code @McpParam.required()}，默认 true
         */
        private boolean required;
    }
}
