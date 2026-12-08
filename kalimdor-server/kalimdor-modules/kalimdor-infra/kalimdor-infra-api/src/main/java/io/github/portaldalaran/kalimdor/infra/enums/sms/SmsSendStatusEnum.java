package io.github.portaldalaran.kalimdor.infra.enums.sms;

import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 短信发送状态枚举
 *
 * @author aohee@163.com
 */
@Getter
@AllArgsConstructor
public enum SmsSendStatusEnum implements BaseEnum<Integer, String> {

    /**
     * 初始化
     */
    INIT(0, "初始化"),

    /**
     * 发送成功
     */
    SUCCESS(10, "发送成功"),

    /**
     * 发送失败
     */
    FAILURE(20, "发送失败"),

    /**
     * 忽略发送
     */
    IGNORE(30, "忽略发送"),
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
                .mapToInt(SmsSendStatusEnum::code)
                .boxed()
                .toArray(Integer[]::new);
    }

    public static SmsSendStatusEnum valueOf(Integer value) {
        return Arrays.stream(values())
                .filter(e -> e.code().equals(value))
                .findFirst()
                .orElse(null);
    }
}
