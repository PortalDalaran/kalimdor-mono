package io.github.portaldalaran.kalimdor.framework.oss.core.client;

/**
 * 文件客户端
 *
 * @author aohee@163.com
 */
public interface OSSClient {

    /**
     * 获得客户端编号
     *
     * @return 客户端编号
     */
    Long getId();

    /**
     * 上传文件
     *
     * @param content 文件流
     * @param path    相对路径
     * @return 完整路径，即 HTTP 访问地址
     * @throws Exception 上传文件时，抛出 Exception 异常
     */
    String upload(byte[] content, String path, String type) throws Exception;

    /**
     * 删除文件
     *
     * @param path 相对路径
     * @throws Exception 删除文件时，抛出 Exception 异常
     */
    void delete(String path) throws Exception;

    /**
     * 获得文件的内容
     *
     * @param path 相对路径
     * @return 文件的内容
     */
    byte[] getContent(String path) throws Exception;

    /**
     * 判断对象是否存在（默认拉取内容探测；S3 可覆写为 HeadObject）
     *
     * @param path 相对路径
     * @return true 存在
     */
    default boolean exists(String path) {
        try {
            byte[] content = getContent(path);
            return content != null && content.length > 0;
        } catch (Exception ex) {
            return false;
        }
    }

    // ========== 文件签名，目前仅 S3 支持 ==========

    /**
     * 获得文件预签名地址，用于上传
     *
     * @param path 相对路径
     * @return 文件预签名地址
     */
    default String presignPutUrl(String path) {
        throw new UnsupportedOperationException("不支持的操作");
    }

    /**
     * 生成文件预签名地址，用于读取
     *
     * @param url               完整的文件访问地址或对象 path
     * @param expirationSeconds 访问有效期，单位秒
     * @return 文件预签名地址
     */
    default String presignGetUrl(String url, Integer expirationSeconds) {
        throw new UnsupportedOperationException("不支持的操作");
    }

    /**
     * 获得稳定访问地址（无签名 query），用于入库与表单绑定
     *
     * @param path 相对路径
     * @return 稳定 URL
     */
    default String getStableUrl(String path) {
        throw new UnsupportedOperationException("不支持的操作");
    }

    /**
     * 从 URL 中解析对象 path（剥 domain 与 query）
     *
     * @param url 稳定或带签 URL
     * @return 对象 path
     */
    default String parsePath(String url) {
        return url;
    }

    /**
     * 是否允许匿名 GET 代理（Local/FTP/SFTP 为 true；S3 私有桶为 false）
     *
     * @return true 允许走 /infra/file/{configId}/get/**
     */
    default boolean allowAnonymousGet() {
        return true;
    }

}
