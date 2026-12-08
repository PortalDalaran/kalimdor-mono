package io.github.portaldalaran.kalimdor.sample.controller.admin.sample.vo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理后台-示例内容创建/修改 Request VO
 *
 * @author aohee@163.com
 */
@Data
public class SampleItemSaveReqVO {

    /** 编号（更新时必填） */
    private Long id;

    /** 标题 */
    @NotBlank(message = "标题不能为空")
    @Size(max = 100, message = "标题不能超过100个字符")
    private String title;

    /** 摘要 */
    @Size(max = 500, message = "摘要不能超过500个字符")
    private String summary;

    /** 正文 */
    private String content;

    /** 封面图 URL */
    private String coverUrl;

    /** 排序 */
    private Integer sort;

    /** 状态，见 CommonStatusEnum */
    @NotNull(message = "状态不能为空")
    private Integer status;
}
