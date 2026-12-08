package io.github.portaldalaran.kalimdor.framework.sms.core.enums;

import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 短信模板的审核状态枚举
 *
 * @author aohee@163.com
 */
@Getter
@AllArgsConstructor
public enum SmsTemplateAuditStatusEnum implements BaseEnum<Integer, String> {

    /**
     * 审核中
     */
    CHECKING(1, "审核中"),

    /**
     * 审核通过
     */
    SUCCESS(2, "审核通过"),

    /**
     * 审核不通过
     */
    FAIL(3, "审核不通过"),
    ;

    /**
     * 状态编码
     */
    private final Integer code;

    /**
     * 状态描述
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
                .map(SmsTemplateAuditStatusEnum::code)
                .toArray(Integer[]::new);
    }

    public static SmsTemplateAuditStatusEnum valueOf(Integer value) {
        return Arrays.stream(values())
                .filter(e -> e.code().equals(value))
                .findFirst()
                .orElse(null);
    }
}
