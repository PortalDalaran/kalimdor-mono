package io.github.portaldalaran.kalimdor.framework.core.validation;

import com.google.common.base.Joiner;
import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Integer类型的枚举验证
 *
 * @author aohee@163.com
 */
public class IntEnumCollectionValidator implements ConstraintValidator<IntEnum, Collection<Integer>> {

    private List<Integer> values;

    @Override
    public void initialize(IntEnum annotation) {
        BaseEnum<Integer, ?>[] values = annotation.value().getEnumConstants();
        if (values.length == 0) {
            this.values = Collections.emptyList();
        } else {
            this.values = Arrays.stream(values[0].array()).collect(Collectors.toList());
        }
    }

    @Override
    public boolean isValid(Collection<Integer> list, ConstraintValidatorContext context) {
        // 校验通过
        if (list.containsAll(values)) {
            return true;
        }
        // 校验不通过，自定义提示语句（因为，注解上的 value 是枚举类，无法获得枚举类的实际值）
        context.disableDefaultConstraintViolation(); // 禁用默认的 message 的值
        // 重新添加错误提示语句
        context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate()
                .replaceAll("\\{value}", Joiner.on(",").join(list))).addConstraintViolation();
        return false;
    }

}

