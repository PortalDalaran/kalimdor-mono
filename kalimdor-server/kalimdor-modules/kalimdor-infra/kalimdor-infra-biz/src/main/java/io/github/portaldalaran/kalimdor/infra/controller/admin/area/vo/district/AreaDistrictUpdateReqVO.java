package io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.district;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;


/**
 *
 * 行政区划更新RequestVO
 *
 * @author aohee@163.com
 *
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class AreaDistrictUpdateReqVO extends AreaDistrictBaseVO {

    /**
     * ID
     *
     */
    @NotNull(message = "ID不能为空")
    private Long id;
}