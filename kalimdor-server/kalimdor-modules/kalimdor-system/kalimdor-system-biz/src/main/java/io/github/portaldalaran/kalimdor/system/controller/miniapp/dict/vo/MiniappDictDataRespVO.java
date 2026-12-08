package io.github.portaldalaran.kalimdor.system.controller.miniapp.dict.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 小程序 - 字典数据信息 Response VO
 *
 * @author aohee@163.com
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MiniappDictDataRespVO {

    /**
     * 字典数据编号
     *
     * @apiNote 必填
     */
    private Long id;

    /**
     * 字典标签
     *
     * @apiNote 必填
     */
    private String label;

    /**
     * 字典值
     *
     * @apiNote 必填
     */
    private String value;

    /**
     * 字典类型
     *
     * @apiNote 必填
     */
    private String dictType;

    /**
     * 颜色类型
     *
     * @apiNote 必填
     */
    private String colorType;
}
