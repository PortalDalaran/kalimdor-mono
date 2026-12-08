package io.github.portaldalaran.kalimdor.framework.core.validation;

import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/**
 * {@link MobileValidator} 两个分支：空串 / 非空校验。
 */
@ExtendWith(MockitoExtension.class)
class MobileValidatorTest {

    @InjectMocks
    private MobileValidator validator;

    @Mock
    private ConstraintValidatorContext context;

    @Test
    @DisplayName("null → 直接通过，不调 ValidationUtils")
    void null_passes() {
        assertThat(validator.isValid(null, context)).isTrue();
    }

    @Test
    @DisplayName("空串 → 直接通过，不调 ValidationUtils")
    void empty_passes() {
        assertThat(validator.isValid("", context)).isTrue();
        verify(context, never()).disableDefaultConstraintViolation();
    }

    @Test
    @DisplayName("合法手机号 → 通过")
    void validMobile_passes() {
        assertThat(validator.isValid("13800138000", context)).isTrue();
    }

    @Test
    @DisplayName("非法手机号 → 失败")
    void invalidMobile_fails() {
        assertThat(validator.isValid("not-a-mobile", context)).isFalse();
    }
}
