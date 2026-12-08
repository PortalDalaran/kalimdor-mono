package io.github.portaldalaran.kalimdor.framework.core.validation;

import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.ConstraintValidatorContext.ConstraintViolationBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Method;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link IntEnumValidator} 三个分支：null / 枚举值内 / 枚举值外。
 */
@ExtendWith(MockitoExtension.class)
class IntEnumValidatorTest {

    @InjectMocks
    private IntEnumValidator validator;

    @Mock
    private ConstraintValidatorContext context;

    @Mock
    private ConstraintViolationBuilder violationBuilder;

    @BeforeEach
    void setUp() throws Exception {
        Method m = IntEnumValidatorTest.class.getDeclaredMethod("annotatedMethod");
        IntEnum ann = m.getAnnotation(IntEnum.class);
        validator.initialize(ann);
    }

    @IntEnum(value = CommonStatusEnum.class, message = "must in {value}")
    private static void annotatedMethod() {}

    @Test
    @DisplayName("null → 通过")
    void null_passes() {
        assertThat(validator.isValid(null, context)).isTrue();
        verify(context, never()).disableDefaultConstraintViolation();
    }

    @Test
    @DisplayName("枚举值内 → 通过")
    void inEnum_passes() {
        assertThat(validator.isValid(CommonStatusEnum.ENABLE.getCode(), context)).isTrue();
        assertThat(validator.isValid(CommonStatusEnum.DISABLE.getCode(), context)).isTrue();
    }

    @Test
    @DisplayName("枚举值外 → 失败，且调用 context.disable + buildTemplate")
    void outOfEnum_fails() {
        // 这个场景才需要 mock 链，用 lenient 避免 stubbing 警告
        lenient().when(context.getDefaultConstraintMessageTemplate()).thenReturn("must in {value}");
        lenient().when(context.buildConstraintViolationWithTemplate(org.mockito.ArgumentMatchers.anyString())).thenReturn(violationBuilder);
        lenient().when(violationBuilder.addConstraintViolation()).thenReturn(context);

        assertThat(validator.isValid(999, context)).isFalse();
        verify(context).disableDefaultConstraintViolation();
        // 模板 {value} 会被替换成 CommonStatusEnum 的 code 列表：[0, 1]
        verify(context).buildConstraintViolationWithTemplate(org.mockito.ArgumentMatchers.contains("[0, 1]"));
    }
}
