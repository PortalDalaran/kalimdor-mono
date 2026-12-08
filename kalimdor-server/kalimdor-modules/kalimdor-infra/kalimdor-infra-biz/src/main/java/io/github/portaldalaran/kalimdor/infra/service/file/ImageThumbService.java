package io.github.portaldalaran.kalimdor.infra.service.file;

/**
 * 图片缩略图 Service
 * <p>
 * 设计约束：
 * 1. 失败静默降级——任何异常（损坏图、超大图、解码失败）均不阻断主流程；
 * 2. 缩略图统一输出 JPEG（400 档 q0.82 / 1080 档 q0.85），透明 PNG 铺白底；
 * 3. 小图不放大：按原尺寸重编码 JPEG；生成失败返回 null，调用方不得假定缩略图对象一定存在。
 *
 * @author aohee@163.com
 */
public interface ImageThumbService {

    /**
     * 生成缩略图并上传 OSS
     *
     * @param configId 文件配置编号
     * @param path     主图对象 path
     * @param content  主图内容
     * @param type     MIME 类型
     * @param size     档位
     * @return 缩略图稳定 URL；不适用（非图片/解码失败）或失败返回 null
     */
    String createThumb(Long configId, String path, byte[] content, String type, ThumbSize size);

    /**
     * 一次解码，按全部档位生成并上传（上传主路径用，避免重复解码原图）
     *
     * @param configId 文件配置编号
     * @param path     主图对象 path
     * @param content  主图内容
     * @param type     MIME 类型
     */
    void createAllThumbs(Long configId, String path, byte[] content, String type);

    /**
     * 获取缩略图内容；不存在则拉原图生成并写回 OSS（懒生成，覆盖存量数据）
     * <p>
     * 用于文件代理端点 ?thumb=400|1080：首次请求生成，后续直接命中。
     * 非图片 / 体积超限 / 解码失败返回 null（调用方回退原图时勿标 immutable 长缓存）。
     *
     * @param configId 文件配置编号
     * @param path     主图对象 path
     * @param size     档位
     * @return 缩略图内容；不适用或失败返回 null
     */
    byte[] getOrCreateThumbBytes(Long configId, String path, ThumbSize size) throws Exception;

}
