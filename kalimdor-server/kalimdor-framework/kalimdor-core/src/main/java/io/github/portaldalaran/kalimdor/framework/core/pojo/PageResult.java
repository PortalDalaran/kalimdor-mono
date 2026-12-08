package io.github.portaldalaran.kalimdor.framework.core.pojo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 分页结果集
 *
 * @author aohee@163.com
 */
@Data
public final class PageResult<T> implements Serializable {
    @Serial
    private static final long serialVersionUID = 1430633339880116031L;

    /**
     * 数据
     */
    private List<T> list;

    /**
     * 总量
     */
    private Long total;

    public PageResult() {
    }

    public PageResult(List<T> list, Long total) {
        this.list = list;
        this.total = total;
    }

    public PageResult(Long total) {
        this.list = new ArrayList<>();
        this.total = total;
    }

    public static <T> PageResult<T> empty() {
        return new PageResult<>(0L);
    }

    public static <T> PageResult<T> empty(Long total) {
        return new PageResult<>(total);
    }

}
