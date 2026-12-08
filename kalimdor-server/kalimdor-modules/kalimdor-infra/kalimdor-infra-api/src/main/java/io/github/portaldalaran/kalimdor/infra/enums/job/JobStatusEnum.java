package io.github.portaldalaran.kalimdor.infra.enums.job;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.google.common.collect.Sets;
import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;
import lombok.Getter;
import org.quartz.impl.jdbcjobstore.Constants;

import java.util.Arrays;
import java.util.Collections;
import java.util.Set;

/**
 * 任务状态的枚举
 *
 * @author aohee@163.com
 */
@Getter
public enum JobStatusEnum implements BaseEnum<Integer, Set<String>> {

    /**
     * 初始化中
     */
    INIT(0, Collections.emptySet()),
    /**
     * 开启
     */
    NORMAL(1, Sets.newHashSet(Constants.STATE_WAITING, Constants.STATE_ACQUIRED, Constants.STATE_BLOCKED)),
    /**
     * 暂停
     */
    STOP(2, Sets.newHashSet(Constants.STATE_PAUSED, Constants.STATE_PAUSED_BLOCKED));

    @EnumValue
    private final Integer code;
    /**
     * 对应的 Quartz 触发器的状态集合
     */
    private final Set<String> desc;

    JobStatusEnum(final Integer code, final Set<String> desc) {
        this.code = code;
        this.desc = desc;
    }

    @Override
    public Integer code() {
        return this.code;
    }

    @Override
    public Set<String> desc() {
        return this.desc;
    }

    @Override
    public String getName() {
        return name();
    }

    @Override
    public Integer[] array() {
        return Arrays.stream(values()).mapToInt(JobStatusEnum::code).boxed().toArray(Integer[]::new);
    }

}
