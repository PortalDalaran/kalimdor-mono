package io.github.portaldalaran.kalimdor.system.controller.admin.dict.vo.data;

import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.validation.IntEnum;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理后台-字典类型分页列表RequestVO
 *
 * @author aohee@163.com
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DictDataPageReqVO extends PageParam {

    /**
     * 字典标签
     */
    @Size(max = 100, message = "字典标签长度不能超过100个字符")
    private String label;

    /**
     * 字典类型
     *
     * @apiNote 模糊匹配
     */
    @Size(max = 100, message = "字典类型类型长度不能超过100个字符")
    private String dictType;

    /**
     * 展示状态
     *
     * @apiNote 参见CommonStatusEnum枚举类
     */
    @IntEnum(value = CommonStatusEnum.class, message = "修改状态必须是 {value}")
    private Integer status;
}
