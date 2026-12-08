package io.github.portaldalaran.kalimdor.framework.core.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;
import lombok.Getter;

import java.util.Arrays;

/**
 * 性别Enum
 *
 * @author aohee@163.com
 * @apiNote 性别Enum
 * @date 2021/3/23 15:33
 */
@Getter
public enum DeletedEnum implements BaseEnum<Integer, String> {
    /**
     *
     */
    DELETED(1, "删除"),
    NONE(0, "正常");

    @EnumValue
    private final Integer code;
    private final String desc;

    DeletedEnum(final Integer code, final String desc) {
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
        return Arrays.stream(values()).mapToInt(DeletedEnum::code).boxed().toArray(Integer[]::new);
    }

}
