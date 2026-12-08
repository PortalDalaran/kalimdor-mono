package io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file;

import lombok.Data;

/**
 * 文件读访问 Response VO（稳定 url + 临时 accessUrl + 刷新票）
 *
 * @author aohee@163.com
 */
@Data
public class FileAccessRespVO {

    /**
     * 稳定地址，无 query，入库与表单绑定只用此字段
     */
    private String url;

    /**
     * 临时读地址（私有桶为预签名 GET），仅展示禁止写回
     */
    private String accessUrl;

    /**
     * 缩略图稳定地址（路径约定推导：主图主体名 + _t400 + .jpg；仅图片文件返回）
     */
    private String thumbUrl;

    /**
     * 缩略图临时读地址（私有桶为预签名 GET），列表展示优先使用
     */
    private String thumbAccessUrl;

    /**
     * 1080 预览档稳定地址（路径约定：主图主体名 + _t1080 + .jpg）
     */
    private String previewUrl;

    /**
     * 1080 预览档临时读地址（小程序大图优先）
     */
    private String previewAccessUrl;

    /**
     * HMAC 刷新票
     */
    private String accessTicket;

    /**
     * accessUrl 过期时间（epoch 毫秒）
     */
    private Long expireAt;

    /**
     * 刷新请求中的原票（仅 refresh-access 回填）
     */
    private String ticket;

}
