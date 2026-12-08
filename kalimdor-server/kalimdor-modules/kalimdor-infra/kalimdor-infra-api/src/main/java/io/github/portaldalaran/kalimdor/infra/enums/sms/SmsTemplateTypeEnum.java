package io.github.portaldalaran.kalimdor.infra.enums.sms;

import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 短信模板类型枚举
 *
 * @author aohee@163.com
 */
@Getter
@AllArgsConstructor
public enum SmsTemplateTypeEnum implements BaseEnum<Integer, String> {

    /**
     * 验证码
     */
    VERIFICATION_CODE(1, "验证码"),

    /**
     * 通知
     */
    NOTICE(2, "通知"),

    /**
     * 营销
     */
    PROMOTION(3, "营销"),
    ;

    /**
     * 类型编码
     */
    private final Integer code;

    /**
     * 类型描述
     */
    private final String desc;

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
        return Arrays.stream(values())
                .mapToInt(SmsTemplateTypeEnum::code)
                .boxed()
                .toArray(Integer[]::new);
    }

    public static SmsTemplateTypeEnum valueOf(Integer value) {
        return Arrays.stream(values())
                .filter(e -> e.code().equals(value))
                .findFirst()
                .orElse(null);
    }
}
