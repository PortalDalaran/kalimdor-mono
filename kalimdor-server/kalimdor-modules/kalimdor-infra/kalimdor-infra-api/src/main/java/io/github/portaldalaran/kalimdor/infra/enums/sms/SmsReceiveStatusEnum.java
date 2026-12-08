package io.github.portaldalaran.kalimdor.infra.enums.sms;

import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 短信接收状态枚举
 *
 * @author aohee@163.com
 */
@Getter
@AllArgsConstructor
public enum SmsReceiveStatusEnum implements BaseEnum<Integer, String> {

    /**
     * 初始化
     */
    INIT(0, "初始化"),

    /**
     * 接收成功
     */
    SUCCESS(10, "接收成功"),

    /**
     * 接收失败
     */
    FAILURE(20, "接收失败"),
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
                .mapToInt(SmsReceiveStatusEnum::code)
                .boxed()
                .toArray(Integer[]::new);
    }

    public static SmsReceiveStatusEnum valueOf(Integer value) {
        return Arrays.stream(values())
                .filter(e -> e.code().equals(value))
                .findFirst()
                .orElse(null);
    }
}
