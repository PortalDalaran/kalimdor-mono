package io.github.portaldalaran.kalimdor.system.controller.admin.dept.vo.post;

import cn.idev.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * 管理后台-岗位信息的精简ResponseVO
 *
 * @author aohee@163.com
 */
@Data
public class PostSimpleRespVO {

    /**
     * 岗位序号
     *
     * @apiNote 必填
     */
    @ExcelProperty("岗位序号")
    private Long id;

    /**
     * 岗位名称
     *
     * @apiNote 必填
     */
    @ExcelProperty("岗位名称")
    private String name;
}
