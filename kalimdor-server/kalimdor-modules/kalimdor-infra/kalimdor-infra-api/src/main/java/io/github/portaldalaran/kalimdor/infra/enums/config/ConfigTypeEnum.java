package io.github.portaldalaran.kalimdor.infra.enums.config;

import com.baomidou.mybatisplus.annotation.EnumValue;
import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;
import lombok.Getter;

import java.util.Arrays;

/**
 * 配置类型枚举
 * infra_config_paging_type
 * @author aohee@163.com
 */
@Getter
public enum ConfigTypeEnum implements BaseEnum<Integer, String> {

    /**
     * 系统配置
     */
    SYSTEM(1, "系统配置"),
    /**
     * 自定义配置
     */
    CUSTOM(2, "自定义配置");

    @EnumValue
    private final Integer code;
    private final String desc;

    ConfigTypeEnum(final Integer code, final String desc) {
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
        return Arrays.stream(values()).mapToInt(ConfigTypeEnum::code).boxed().toArray(Integer[]::new);
    }

    public static ConfigTypeEnum valueOf(Integer value) {
        return Arrays.stream(values()).filter(e -> e.code().equals(value)).findFirst().orElse(null);
    }
}
