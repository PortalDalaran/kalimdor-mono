package io.github.portaldalaran.kalimdor.system.enums.notify;

import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 通知模板类型枚举
 *
 * @author aohee@163.com
 */
@Getter
@AllArgsConstructor
public enum NotifyTemplateTypeEnum implements BaseEnum<Integer, String> {

    /**
     * 通知消息
     */
    NOTIFICATION_MESSAGE(1, "通知消息"),

    /**
     * 系统消息
     */
    SYSTEM_MESSAGE(2, "系统消息"),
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
                .mapToInt(NotifyTemplateTypeEnum::code)
                .boxed()
                .toArray(Integer[]::new);
    }

    public static NotifyTemplateTypeEnum valueOf(Integer value) {
        return Arrays.stream(values())
                .filter(e -> e.code().equals(value))
                .findFirst()
                .orElse(null);
    }
}
