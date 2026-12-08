package io.github.portaldalaran.kalimdor.framework.job.core.enums;

import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * Quartz Job Data 的 key 枚举
 *
 * @author aohee@163.com
 */
@Getter
@AllArgsConstructor
public enum JobDataKeyEnum implements BaseEnum<String, String> {

    /**
     * 任务编号
     */
    JOB_ID("JOB_ID", "任务编号"),

    /**
     * 任务处理器名称
     */
    JOB_HANDLER_NAME("JOB_HANDLER_NAME", "任务处理器名称"),

    /**
     * 任务处理器参数
     */
    JOB_HANDLER_PARAM("JOB_HANDLER_PARAM", "任务处理器参数"),

    /**
     * 最大重试次数
     */
    JOB_RETRY_COUNT("JOB_RETRY_COUNT", "最大重试次数"),

    /**
     * 每次重试间隔
     */
    JOB_RETRY_INTERVAL("JOB_RETRY_INTERVAL", "每次重试间隔"),
    ;

    /**
     * 类型编码
     */
    private final String code;

    /**
     * 类型描述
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
                .map(JobDataKeyEnum::code)
                .toArray(String[]::new);
    }

}
