package io.github.portaldalaran.kalimdor.framework.sms.core.enums;

import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 短信渠道枚举
 *
 * @author aohee@163.com
 */
@Getter
@AllArgsConstructor
public enum SmsChannelEnum implements BaseEnum<String, String> {

    /**
     * 调试(钉钉)
     */
    DEBUG_DING_TALK("DEBUG_DING_TALK", "调试(钉钉)"),

    /**
     * 阿里云
     */
    ALIYUN("ALIYUN", "阿里云"),

    /**
     * 腾讯云
     */
    TENCENT("TENCENT", "腾讯云"),

    /**
     * 华为云
     */
    HUAWEI("HUAWEI", "华为云"),

    /**
     * 七牛云
     */
    QINIU("QINIU", "七牛云"),

    /**
     * 京东云
     */
    JINGDONG("JINGDONG", "京东云"),
    ;

    /**
     * 编码
     */
    private final String code;

    /**
     * 描述
     */
    private final String desc;

    @Override
    public String code() {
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
    public String[] array() {
        return Arrays.stream(values())
                .map(SmsChannelEnum::code)
                .toArray(String[]::new);
    }

}

