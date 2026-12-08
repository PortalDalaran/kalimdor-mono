package io.github.portaldalaran.kalimdor.system.controller.admin.dept.vo.post;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理后台-岗位分页RequestVO
 *
 * @author aohee@163.com
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PostPageReqVO extends PageParam {

    /**
     * 岗位编码
     *
     * @apiNote 模糊匹配
     */
    private String code;

    /**
     * 岗位名称
     *
     * @apiNote 模糊匹配
     */
    private String name;

    /**
     * 展示状态
     *
     * @apiNote 参见CommonStatusEnum枚举类
     */
    private Integer status;
}
