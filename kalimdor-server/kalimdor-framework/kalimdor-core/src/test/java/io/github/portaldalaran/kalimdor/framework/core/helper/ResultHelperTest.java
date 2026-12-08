package io.github.portaldalaran.kalimdor.framework.core.helper;

import io.github.portaldalaran.kalimdor.framework.core.enums.MethodEnum;
import io.github.portaldalaran.kalimdor.framework.core.exception.ServiceException;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.i18n.LocaleContextHolder;

import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@link ResultHelper} 分支：CN/CHINESE 与其它 Locale，kalimdor 包内/包外异常。
 * <p>注意：{@link CommonResult#success} 把传入参数放到 {@code data} 字段，不是 {@code msg}。
 */
class ResultHelperTest {

    @AfterEach
    void tearDown() {
        LocaleContextHolder.resetLocaleContext();
    }

    @Test
    @DisplayName("buildSuccessResult 中文：desc + tags[1] + 成功 → 进 data")
    void buildSuccessResult_zh() {
        LocaleContextHolder.setLocale(Locale.CHINA);

        CommonResult<String> result = ResultHelper.buildSuccessResult(new String[]{"EN", "CN"}, MethodEnum.GET);

        // Joiner.on("") 拼接："查看" + "CN" + "成功"
        assertThat(result.getData()).isEqualTo("查看CN成功");
        assertThat(result.isSuccess()).isTrue();
    }

    @Test
    @DisplayName("buildSuccessResult 英文：desc + 空格 + tags[0] + 空格 + 成功")
    void buildSuccessResult_en() {
        LocaleContextHolder.setLocale(Locale.US);

        CommonResult<String> result = ResultHelper.buildSuccessResult(new String[]{"EN", "CN"}, MethodEnum.GET);

        assertThat(result.getData()).isEqualTo("查看 EN 成功");
    }

    @Test
    @DisplayName("buildExceptionMessage CN + 本包异常：desc+失败 追加 message")
    void buildExceptionMessage_cn_kalimdorPackage() {
        LocaleContextHolder.setLocale(Locale.CHINA);
        Exception kalimdorEx = new ServiceException(1000, "boom");

        String msg = ResultHelper.buildExceptionMessage(kalimdorEx, new String[]{"EN", "CN"}, MethodEnum.SAVE);

        // Joiner.on("")："," + "保存" + "CN" + "失败" + "," + "boom"
        assertThat(msg).isEqualTo(",保存CN失败,boom");
    }

    @Test
    @DisplayName("buildExceptionMessage 英文 + 非 kalimdor 包异常：不追 message")
    void buildExceptionMessage_en_nonKalimdor() {
        LocaleContextHolder.setLocale(Locale.ENGLISH);
        Exception e = new RuntimeException("ignored");

        String msg = ResultHelper.buildExceptionMessage(e, new String[]{"EN", "CN"}, MethodEnum.GET);

        assertThat(msg).isEqualTo("查看 EN error");
        assertThat(msg).doesNotContain("ignored");
    }
}
