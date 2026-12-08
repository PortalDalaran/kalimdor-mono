package io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.paging;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;


/**
 *
 * 分页查询配置创建RequestVO
 *
 * @author aohee@163.com
 *
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ConfigPagingCreateReqVO extends ConfigPagingBaseVO {

    /**
     * 配置JSON
     *
     */
    private String configData;
}
