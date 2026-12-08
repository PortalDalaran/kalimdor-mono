package io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.parameter;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;


/**
 *
 * 参数配置更新RequestVO
 *
 * @author admin
 *
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ConfigParameterUpdateReqVO extends ConfigParameterBaseVO {

    /**
     * 参数主键
     *
     */
    @NotNull(message = "参数主键不能为空")
    private Long id;
}