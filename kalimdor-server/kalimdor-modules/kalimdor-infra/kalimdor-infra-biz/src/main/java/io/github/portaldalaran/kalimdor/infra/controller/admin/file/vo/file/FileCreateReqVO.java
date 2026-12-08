package io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理后台 - 文件创建 Request VO
 *
 * @author aohee@163.com
 */
@Data
public class FileCreateReqVO {

    /**
     * 文件配置编号
     */
    @NotNull(message = "文件配置编号不能为空")
    private Long configId;

    /**
     * 文件路径
     */
    @NotNull(message = "文件路径不能为空")
    private String path;

    /**
     * 原文件名
     */
    @NotNull(message = "原文件名不能为空")
    private String name;

    /**
     * 文件 URL
     */
    @NotNull(message = "文件 URL不能为空")
    private String url;

    /**
     * 文件 MIME 类型
     */
    private String type;

    /**
     * 文件大小
     */
    @NotNull(message = "文件大小不能为空")
    private Integer size;

}
