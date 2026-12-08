package io.github.portaldalaran.kalimdor.infra.enums.logger;

import com.baomidou.mybatisplus.annotation.EnumValue;
import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;
import lombok.Getter;

import java.util.Arrays;

/**
 * API 异常数据的处理状态
 *
 * @author 芋道源码
 */
@Getter
public enum ErrorLogProcessStatusEnum implements BaseEnum<Integer, String> {

    INIT(0, "未处理"),
    DONE(1, "已处理"),
    IGNORE(2, "已忽略");

    @EnumValue
    private final Integer code;
    private final String desc;

    ErrorLogProcessStatusEnum(final Integer code, final String desc) {
        this.code = code;
        this.desc = desc;
    }

    @Override
    public Integer code() {
        return this.code;
    }

    @Override
    public String desc() {
        return this.desc;
    }

    @Override
    public String getName() {
        return name();
    }

    @Override
    public Integer[] array() {
        return Arrays.stream(values()).mapToInt(ErrorLogProcessStatusEnum::code).boxed().toArray(Integer[]::new);
    }

    public static ErrorLogProcessStatusEnum valueOf(Integer value) {
        return Arrays.stream(values()).filter(e -> e.code().equals(value)).findFirst().orElse(null);
    }
}
