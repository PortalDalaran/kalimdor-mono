package io.github.portaldalaran.kalimdor.system.enums.mail;

import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 邮件的发送状态枚举
 *
 * @author aohee@163.com
 */
@Getter
@AllArgsConstructor
public enum MailSendStatusEnum implements BaseEnum<Integer, String> {

    /**
     * 初始化状态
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
     * 状态码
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
                .mapToInt(MailSendStatusEnum::code)
                .boxed()
                .toArray(Integer[]::new);
    }

    public static MailSendStatusEnum valueOf(Integer value) {
        return Arrays.stream(values())
                .filter(e -> e.code().equals(value))
                .findFirst()
                .orElse(null);
    }
}
