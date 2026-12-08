package io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 文件上传 Response VO（HTTP 层不再返回裸 URL 字符串）
 *
 * @author aohee@163.com
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class FileUploadRespVO extends FileAccessRespVO {

    /**
     * 文件编号
     */
    private Long id;

    /**
     * 文件配置编号
     */
    private Long configId;

    /**
     * 对象 path
     */
    private String path;

    /**
     * 原文件名
     */
    private String name;

    /**
     * MIME 类型
     */
    private String type;

    /**
     * 文件大小（字节）
     */
    private Integer size;

}
