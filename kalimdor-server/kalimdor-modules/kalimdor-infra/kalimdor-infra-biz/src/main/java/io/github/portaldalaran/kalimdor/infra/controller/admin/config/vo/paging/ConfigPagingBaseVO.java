package io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.paging;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 *
 * 分页查询配置 Base VO
 *
 * @author aohee@163.com
 *
 */
@Data
public class ConfigPagingBaseVO {

    /**
     * 用户ID
     *
     */
    private Long userId;

    /**
     * 用户昵称
     *
     */
    private String userNickname;

    /**
     * 实体名称
     *
     */
    @NotNull(message = "实体名称不能为空")
    private String modelName;

    /**
     * 实体编码
     *
     */
    @NotNull(message = "实体编码不能为空")
    private String modelCode;

    /**
     * 类型
     *
     * @mock 0=none,1=init,2=custom
     */
    @NotNull(message = "类型不能为空")
    private Integer type;
}
