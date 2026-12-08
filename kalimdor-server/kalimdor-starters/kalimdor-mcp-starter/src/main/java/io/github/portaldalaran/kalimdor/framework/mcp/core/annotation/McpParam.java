package io.github.portaldalaran.kalimdor.framework.mcp.core.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 描述 MCP 工具方法的参数（用于生成 inputSchema 给 LLM）。
 * <p>
 * 未标注此注解的参数也能正常工作，但 LLM 无法获得参数说明。
 *
 * @author kalimdor
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface McpParam {

    /**
     * 参数描述。
     */
    String description();

    /**
     * 是否必填。默认 true。
     */
    boolean required() default true;
}
