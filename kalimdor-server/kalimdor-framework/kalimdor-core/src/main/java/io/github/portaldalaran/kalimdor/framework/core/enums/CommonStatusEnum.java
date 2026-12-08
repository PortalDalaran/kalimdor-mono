package io.github.portaldalaran.kalimdor.framework.core.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;
import lombok.Getter;

import java.util.Arrays;

/**
 * 通用状态枚举
 *
 * @author aohee@163.com
 */
@Getter
public enum CommonStatusEnum implements BaseEnum<Integer, String> {
    /**
     *
     */
    ENABLE(0, "开启"),
    DISABLE(1, "关闭");

    @EnumValue
    private final Integer code;
    private final String desc;

    CommonStatusEnum(final Integer code, final String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static boolean isDisable(Integer status) {
        return DISABLE.getCode().equals(status);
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
        return Arrays.stream(values()).mapToInt(CommonStatusEnum::code).boxed().toArray(Integer[]::new);
    }

    public static CommonStatusEnum valueOf(Integer value) {
        return Arrays.stream(values()).filter(e -> e.code().equals(value)).findFirst().orElse(DISABLE);
    }
}
