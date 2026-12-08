package io.github.portaldalaran.kalimdor.sample.controller.admin.sample.vo;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理后台-示例内容分页 Request VO
 *
 * @author aohee@163.com
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SampleItemPageReqVO extends PageParam {

    /** 标题（模糊） */
    private String title;

    /** 状态 */
    private Integer status;
}
