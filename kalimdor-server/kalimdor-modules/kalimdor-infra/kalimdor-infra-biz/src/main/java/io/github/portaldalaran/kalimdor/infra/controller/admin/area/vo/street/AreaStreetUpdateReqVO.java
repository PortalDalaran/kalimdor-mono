package io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.street;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;


/**
 *
 * 街道社区更新RequestVO
 *
 * @author aohee@163.com
 *
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class AreaStreetUpdateReqVO extends AreaStreetBaseVO {

    /**
     * ID
     *
     */
    @NotNull(message = "ID不能为空")
    private Long id;
}