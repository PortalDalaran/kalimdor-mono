package io.github.portaldalaran.kalimdor.framework.core.validation;


import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Integer类型的枚举验证
 *
 * @author aohee@163.com
 */
@Target({
        ElementType.METHOD,
        ElementType.FIELD,
        ElementType.ANNOTATION_TYPE,
        ElementType.CONSTRUCTOR,
        ElementType.PARAMETER,
        ElementType.TYPE_USE
})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Constraint(
        validatedBy = {IntEnumValidator.class, IntEnumCollectionValidator.class}
)
public @interface IntEnum {

    /**
     * @return 实现 EnumValuable 接口的
     */
    Class<? extends BaseEnum<Integer, ?>> value();

    String message() default "必须在指定范围 {value}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

}
