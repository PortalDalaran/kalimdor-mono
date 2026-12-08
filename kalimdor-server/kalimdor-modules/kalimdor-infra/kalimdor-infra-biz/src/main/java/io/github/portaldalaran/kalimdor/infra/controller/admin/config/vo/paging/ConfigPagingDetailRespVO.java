package io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.paging;

import lombok.Data;
import lombok.ToString;

/**
 *
 * 分页查询配置DetailResponseVO
 *
 * @author aohee@163.com
 *
 */
@Data
@ToString(callSuper = true)
public class ConfigPagingDetailRespVO {


    /**
     * ID
     *
     */
    private Long id;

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
    private String modelName;

    /**
     * 实体编码
     *
     */
    private String modelCode;

    /**
     * 类型
     *
     * @mock 0=none,1=init,2=custom
     */
    private Integer type;

    /**
     * 配置JSON
     *
     */
    private String configData;
}
