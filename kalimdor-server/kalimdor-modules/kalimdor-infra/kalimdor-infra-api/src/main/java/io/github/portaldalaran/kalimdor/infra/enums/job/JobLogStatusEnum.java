package io.github.portaldalaran.kalimdor.infra.enums.job;

import com.baomidou.mybatisplus.annotation.EnumValue;
import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;
import lombok.Getter;

import java.util.Arrays;

/**
 * 任务日志的状态枚举
 *
 * @author aohee@163.com
 */
@Getter
public enum JobLogStatusEnum implements BaseEnum<Integer, String> {

    RUNNING(0, "运行中"),
    SUCCESS(1, "成功"),
    FAILURE(2, "失败");


    @EnumValue
    private final Integer code;
    private final String desc;

    JobLogStatusEnum(final Integer code, final String desc) {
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
        return Arrays.stream(values()).mapToInt(JobLogStatusEnum::code).boxed().toArray(Integer[]::new);
    }

    public static JobLogStatusEnum valueOf(Integer value) {
        return Arrays.stream(values()).filter(e -> e.code().equals(value)).findFirst().orElse(null);
    }
}
