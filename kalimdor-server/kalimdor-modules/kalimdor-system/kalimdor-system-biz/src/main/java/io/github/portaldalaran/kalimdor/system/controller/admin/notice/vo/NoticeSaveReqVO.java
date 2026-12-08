package io.github.portaldalaran.kalimdor.system.controller.admin.notice.vo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理后台-通知公告创建/修改RequestVO
 *
 * @author aohee@163.com
 */
@Data
public class NoticeSaveReqVO {

    /**
     * 岗位公告编号
     */
    private Long id;

    /**
     * 公告标题
     *
     * @apiNote 必填
     */
    @NotBlank(message = "公告标题不能为空")
    @Size(max = 50, message = "公告标题不能超过50个字符")
    private String title;

    /**
     * 公告类型
     *
     * @apiNote 必填
     */
    @NotNull(message = "公告类型不能为空")
    private Integer type;

    /**
     * 公告内容
     *
     * @apiNote 必填
     */
    private String content;

    /**
     * 状态
     *
     * @apiNote 必填, 参见CommonStatusEnum枚举类
     */
    private Integer status;
}
