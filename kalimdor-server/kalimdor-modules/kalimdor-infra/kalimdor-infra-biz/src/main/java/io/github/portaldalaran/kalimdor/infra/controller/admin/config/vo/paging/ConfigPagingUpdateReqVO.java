package io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.paging;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;


/**
 *
 * 分页查询配置更新RequestVO
 *
 * @author aohee@163.com
 *
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ConfigPagingUpdateReqVO extends ConfigPagingBaseVO {

    /**
     * ID
     *
     */
    @NotNull(message = "ID不能为空")
    private Long id;

    /**
     * 配置JSON
     *
     */
    private String configData;
}