package io.github.portaldalaran.kalimdor.framework.core.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;

import java.util.Arrays;

/**
 * 性别Enum
 *
 * @author aohee@163.com
 * @apiNote 性别Enum
 * @date 2021/3/23 15:33
 */
public enum SexEnum implements BaseEnum<Integer, String> {
    /**
     *
     */
    MALE(1, "男"),
    FEMALE(0, "女"),
    UNKNOWN(2, "未知");
    /**
     * 编码
     */
    @EnumValue
    private final Integer code;
    /**
     * 名称
     */
    private final String desc;

    SexEnum(final Integer code, final String desc) {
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
        return Arrays.stream(values()).mapToInt(SexEnum::code).boxed().toArray(Integer[]::new);
    }

}
