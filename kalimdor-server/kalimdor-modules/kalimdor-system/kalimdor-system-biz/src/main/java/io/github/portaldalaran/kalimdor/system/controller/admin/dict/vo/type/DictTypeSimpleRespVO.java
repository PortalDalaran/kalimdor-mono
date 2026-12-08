package io.github.portaldalaran.kalimdor.system.controller.admin.dict.vo.type;

import lombok.Data;

/**
 * 管理后台-字典类型精简信息ResponseVO
 *
 * @author aohee@163.com
 */
@Data
public class DictTypeSimpleRespVO {

    /**
     * 字典类型编号
     *
     * @apiNote 必填
     */
    private Long id;

    /**
     * 字典类型名称
     *
     * @apiNote 必填
     */
    private String name;

    /**
     * 字典类型
     *
     * @apiNote 必填
     */
    private String type;
}
