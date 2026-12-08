package io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 管理后台 - 文件预签名地址 Response VO
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class FilePresignedUrlRespVO {

    /**
     * 文件配置编号
     */
    private Long configId;

    /**
     * 文件上传URL
     */
    private String uploadUrl;

    /**
     * 稳定访问 URL（无签名 query，入库用）
     */
    private String url;

    /**
     * 临时读地址（私有桶预签名 GET）
     */
    private String accessUrl;

    /**
     * HMAC 刷新票
     */
    private String accessTicket;

    /**
     * accessUrl 过期时间（epoch 毫秒）
     */
    private Long expireAt;

    /**
     * 文件路径
     */
    private String path;

}
