package io.github.portaldalaran.kalimdor.system.controller.admin.dict.vo.type;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理后台-字典类型创建/修改RequestVO
 *
 * @author aohee@163.com
 */
@Data
public class DictTypeSaveReqVO {

    /**
     * 字典类型编号
     */
    private Long id;

    /**
     * 字典名称
     *
     * @apiNote 必填
     */
    @NotBlank(message = "字典名称不能为空")
    @Size(max = 100, message = "字典类型名称长度不能超过100个字符")
    private String name;

    /**
     * 字典类型
     *
     * @apiNote 必填
     */
    @NotNull(message = "字典类型不能为空")
    @Size(max = 100, message = "字典类型类型长度不能超过 100 个字符")
    private String type;

    /**
     * 状态
     *
     * @apiNote 必填, 参见CommonStatusEnum枚举类
     */
    @NotNull(message = "状态不能为空")
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}
