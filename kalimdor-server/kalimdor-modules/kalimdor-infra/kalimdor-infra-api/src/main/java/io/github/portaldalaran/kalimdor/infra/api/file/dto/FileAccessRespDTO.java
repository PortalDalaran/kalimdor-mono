package io.github.portaldalaran.kalimdor.infra.api.file.dto;

import lombok.Data;

/**
 * 文件读访问信息（稳定 url + 临时 accessUrl + 刷新票）
 *
 * @author aohee@163.com
 */
@Data
public class FileAccessRespDTO {

    /**
     * 稳定地址，无 query，入库与表单绑定只用此字段
     */
    private String url;

    /**
     * 临时读地址（私有桶为预签名 GET），仅展示禁止写回
     */
    private String accessUrl;

    /**
     * 缩略图稳定地址（生成成功才有）
     */
    private String thumbUrl;

    /**
     * 缩略图临时读地址（列表/组件预览优先，400px）
     */
    private String thumbAccessUrl;

    /**
     * 1080 预览档稳定地址（生成成功才有）
     */
    private String previewUrl;

    /**
     * 1080 预览档临时读地址（小程序大图优先）
     */
    private String previewAccessUrl;

    /**
     * HMAC 刷新票，过期后换签，不能当对象标识存库
     */
    private String accessTicket;

    /**
     * accessUrl 过期时间（epoch 毫秒）
     */
    private Long expireAt;

}
