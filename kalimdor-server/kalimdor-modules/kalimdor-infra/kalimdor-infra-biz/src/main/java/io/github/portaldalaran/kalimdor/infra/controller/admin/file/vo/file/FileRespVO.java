package io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理后台 - 文件 Response VO,不返回 content 字段，太大
 */
@Data
public class FileRespVO {
    /**
     * 文件编号
     */
    private Long id;

    /**
     * 配置编号
     */
    private Long configId;
    /**
     * 文件路径
     */
    private String path;
    /**
     * 原文件名
     */
    private String name;
    /**
     * 文件 URL（稳定地址，无 query）
     */
    private String url;

    /**
     * 临时读地址，列表展示用，禁止写回
     */
    private String accessUrl;

    /**
     * 缩略图稳定地址（仅图片文件返回）
     */
    private String thumbUrl;

    /**
     * 缩略图临时读地址，列表展示用
     */
    private String thumbAccessUrl;

    /**
     * HMAC 刷新票
     */
    private String accessTicket;

    /**
     * accessUrl 过期时间（epoch 毫秒）
     */
    private Long expireAt;

    /**
     * 文件 MIME 类型
     */
    private String type;

    /**
     * 文件大小
     */
    private Integer size;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

}
