package io.github.portaldalaran.kalimdor.framework.core.annotation;

import io.github.portaldalaran.kalimdor.framework.core.enums.MethodEnum;
import jakarta.validation.constraints.NotNull;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 访问日志注解
 *
 * @author 芋道源码
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface AccessLog {

    /**
     * 是否记录访问日志
     */
    boolean enable() default true;

    /**
     * 是否记录请求参数
     * <p>
     * 默认记录，主要考虑请求数据一般不大。可手动设置为 false 进行关闭
     */
    boolean requestEnable() default true;

    /**
     * 是否记录响应结果
     * 默认不记录，主要考虑响应数据可能比较大。可手动设置为 true 进行打开
     */
    boolean responseEnable() default false;

    /**
     * 敏感参数数组
     * 添加后，请求参数、响应结果不会记录该参数
     */
    String[] sanitizeKeys() default {};

    /**
     * 操作模块
     */
    String operateModule() default "";

    /**
     * 操作名，若不填则默认为operateType的名称
     */
    String operateName() default "";

    /**
     * 操作分类
     * 实际并不是数组，因为枚举不能设置 null 作为默认值
     */
    @NotNull
    MethodEnum[] operateType() default {};

}
