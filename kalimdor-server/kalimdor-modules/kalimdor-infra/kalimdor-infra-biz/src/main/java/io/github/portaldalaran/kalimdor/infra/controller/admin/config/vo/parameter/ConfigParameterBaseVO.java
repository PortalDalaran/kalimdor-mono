package io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.parameter;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

/**
 *
 * 参数配置 Base VO
 *
 * @author admin
 *
 */
@Data
public class ConfigParameterBaseVO {

    /**
     * 参数分组
     *
     */
    @NotNull(message = "参数分组不能为空")
    @Length(max = 50, message = "参数分组长度不能超过50")
    private String category;

    /**
     * 参数类型
     *
     */
    @NotNull(message = "参数类型不能为空")
    private Integer type;

    /**
     * 参数名称
     *
     */
    @NotNull(message = "参数名称不能为空")
    @Length(max = 100, message = "参数名称长度不能超过100")
    private String name;

    /**
     * 参数键名
     *
     */
    @NotNull(message = "参数键名不能为空")
    @Length(max = 100, message = "参数键名长度不能超过100")
    private String configKey;

    /**
     * 参数键值
     *
     */
    @NotNull(message = "参数键值不能为空")
    @Length(max = 500, message = "参数键值长度不能超过500")
    private String value;

    /**
     * 是否可见
     *
     */
    @NotNull(message = "是否可见不能为空")
    private Boolean visible;

    /**
     * 备注
     *
     */
    private String remark;
}
