package io.github.portaldalaran.kalimdor.infra.service.file;

import io.github.portaldalaran.kalimdor.framework.commons.file.FileTypeUtils;
import io.github.portaldalaran.kalimdor.framework.commons.http.HttpContextUtils;
import io.github.portaldalaran.kalimdor.framework.oss.core.client.OSSClient;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import net.coobird.thumbnailator.resizers.configurations.Rendering;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Iterator;

/**
 * 图片缩略图 Service 实现类（Thumbnailator）
 *
 * @author aohee@163.com
 */
@Service
@Slf4j
public class ImageThumbServiceImpl implements ImageThumbService {

    /**
     * 原图字节上限：超过则跳过生成，避免匿名懒生成打满堆内存
     */
    private static final int MAX_SOURCE_BYTES = 15 * 1024 * 1024;

    /**
     * 解码保护上限：宽或高超过该值视为异常图，跳过生成（在 read 像素前用 ImageReader 探测）
     */
    private static final int MAX_DECODE_PIXELS = 8000;

    /**
     * 输出 MIME
     */
    private static final String THUMB_MIME = "image/jpeg";

    @Resource
    private FileConfigService fileConfigService;

    @Override
    public String createThumb(Long configId, String path, byte[] content, String type, ThumbSize size) {
        try {
            if (configId == null || StringUtils.isBlank(path) || content == null || content.length == 0) {
                return null;
            }
            if (StringUtils.isNotBlank(type) && !FileTypeUtils.isImage(type)) {
                return null;
            }
            if (!ThumbPathUtils.isImagePath(path)) {
                return null;
            }
            String thumbPath = ThumbPathUtils.derive(path, size);
            if (StringUtils.isBlank(thumbPath)) {
                return null;
            }

            byte[] thumbContent = generateThumbBytes(content, size);
            if (thumbContent == null) {
                return null;
            }

            OSSClient client = fileConfigService.getFileClient(configId);
            if (client == null) {
                return null;
            }
            String url = client.upload(thumbContent, thumbPath, THUMB_MIME);
            return HttpContextUtils.removeUrlQuery(url);
        } catch (Exception ex) {
            log.warn("[createThumb][path({}) size({}) 生成缩略图失败]", path, size, ex);
            return null;
        }
    }

    /**
     * 一次解码后按全部档位生成，失败静默不阻断上传
     *
     * @param configId 文件配置编号
     * @param path     主图对象 path
     * @param content  主图内容
     * @param type     MIME 类型
     */
    @Override
    public void createAllThumbs(Long configId, String path, byte[] content, String type) {
        try {
            if (configId == null || StringUtils.isBlank(path) || content == null || content.length == 0) {
                return;
            }
            if (StringUtils.isNotBlank(type) && !FileTypeUtils.isImage(type)) {
                return;
            }
            if (!ThumbPathUtils.isImagePath(path)) {
                return;
            }
            OSSClient client = fileConfigService.getFileClient(configId);
            if (client == null) {
                return;
            }
            BufferedImage source = decodeBounded(content);
            if (source == null) {
                return;
            }
            for (ThumbSize size : ThumbSize.values()) {
                try {
                    String thumbPath = ThumbPathUtils.derive(path, size);
                    if (StringUtils.isBlank(thumbPath)) {
                        continue;
                    }
                    byte[] thumbContent = encodeFromSource(source, size);
                    if (thumbContent == null) {
                        continue;
                    }
                    client.upload(thumbContent, thumbPath, THUMB_MIME);
                } catch (Exception ex) {
                    log.warn("[createAllThumbs][path({}) size({}) 生成失败]", path, size, ex);
                }
            }
        } catch (Exception ex) {
            log.warn("[createAllThumbs][path({}) 生成缩略图失败]", path, ex);
        }
    }

    /**
     * 获取缩略图内容；不存在则拉原图生成并写回。
     * <p>
     * 非图片 / 超限 / 解码失败返回 null（由调用方决定是否回退原图，避免把原图标成 immutable 缓存）。
     */
    @Override
    public byte[] getOrCreateThumbBytes(Long configId, String path, ThumbSize size) throws Exception {
        if (configId == null || StringUtils.isBlank(path) || size == null) {
            return null;
        }
        if (!ThumbPathUtils.isImagePath(path)) {
            return null;
        }
        OSSClient client = fileConfigService.getFileClient(configId);
        if (client == null) {
            return null;
        }
        String thumbPath = ThumbPathUtils.derive(path, size);
        if (StringUtils.isBlank(thumbPath)) {
            return null;
        }

        // 1. 命中缓存
        byte[] cached = getContentQuietly(client, thumbPath);
        if (cached != null && cached.length > 0) {
            return cached;
        }

        // 2. 拉原图并生成
        byte[] main = getContentQuietly(client, path);
        if (main == null || main.length == 0) {
            return null;
        }
        if (main.length > MAX_SOURCE_BYTES) {
            log.info("[getOrCreateThumbBytes][path({}) size({}) 超过体积上限，跳过]", path, main.length);
            return null;
        }
        byte[] thumbContent = generateThumbBytes(main, size);
        if (thumbContent == null) {
            return null;
        }

        // 3. 写回 OSS（失败不影响本次返回）
        try {
            client.upload(thumbContent, thumbPath, THUMB_MIME);
        } catch (Exception ex) {
            log.warn("[getOrCreateThumbBytes][path({}) 缩略图写回失败]", path, ex);
        }
        return thumbContent;
    }

    /**
     * 生成缩略图字节流：等比缩放（宽高均不超过目标宽，不放大）+ 透明铺白 + JPEG 压缩
     *
     * @return null 表示不适用（损坏图 / 超大图 / 格式不支持 / 体积超限）
     */
    private byte[] generateThumbBytes(byte[] content, ThumbSize size) {
        if (content == null || content.length == 0 || content.length > MAX_SOURCE_BYTES) {
            return null;
        }
        try {
            BufferedImage source = decodeBounded(content);
            if (source == null) {
                return null;
            }

            return encodeFromSource(source, size);
        } catch (Exception ex) {
            log.warn("[generateThumbBytes][生成失败，跳过]", ex);
            return null;
        }
    }

    /**
     * 等比缩放到档位上限（不放大）后铺白底、按档位质量输出 JPEG
     */
    private byte[] encodeFromSource(BufferedImage source, ThumbSize size) throws Exception {
        double scale = Math.min(
                (double) size.getWidth() / source.getWidth(),
                (double) size.getWidth() / source.getHeight());
        scale = Math.min(scale, 1.0);
        int targetW = Math.max(1, (int) Math.round(source.getWidth() * scale));
        int targetH = Math.max(1, (int) Math.round(source.getHeight() * scale));

        BufferedImage scaled = Thumbnails.of(source)
                .size(targetW, targetH)
                .keepAspectRatio(true)
                .rendering(Rendering.QUALITY)
                .asBufferedImage();

        BufferedImage flattened = new BufferedImage(scaled.getWidth(), scaled.getHeight(),
                BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = flattened.createGraphics();
        try {
            graphics.setColor(Color.WHITE);
            graphics.fillRect(0, 0, flattened.getWidth(), flattened.getHeight());
            graphics.drawImage(scaled, 0, 0, null);
        } finally {
            graphics.dispose();
        }

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        Thumbnails.of(flattened)
                .scale(1.0)
                .outputQuality(size.getQuality())
                .outputFormat("jpg")
                .toOutputStream(bos);
        return bos.toByteArray();
    }

    /**
     * 先用 ImageReader 探测宽高；失败再回退 ImageIO.read（兼容部分微信导出 JPEG）。
     */
    private BufferedImage decodeBounded(byte[] content) {
        BufferedImage fromReader = decodeWithReader(content);
        if (fromReader != null) {
            return fromReader;
        }
        try {
            BufferedImage source = ImageIO.read(new ByteArrayInputStream(content));
            if (source == null) {
                return null;
            }
            if (source.getWidth() > MAX_DECODE_PIXELS || source.getHeight() > MAX_DECODE_PIXELS) {
                log.info("[decodeBounded][{}x{} 超过解码上限，跳过]", source.getWidth(), source.getHeight());
                return null;
            }
            return source;
        } catch (Exception ex) {
            log.warn("[decodeBounded][ImageIO 回退解码失败]", ex);
            return null;
        }
    }

    private BufferedImage decodeWithReader(byte[] content) {
        try (ImageInputStream iis = ImageIO.createImageInputStream(new ByteArrayInputStream(content))) {
            if (iis == null) {
                return null;
            }
            Iterator<ImageReader> readers = ImageIO.getImageReaders(iis);
            if (!readers.hasNext()) {
                return null;
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(iis, true, true);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width <= 0 || height <= 0
                        || width > MAX_DECODE_PIXELS || height > MAX_DECODE_PIXELS) {
                    log.info("[decodeWithReader][{}x{} 超过解码上限或不合法，跳过]", width, height);
                    return null;
                }
                return reader.read(0);
            } finally {
                reader.dispose();
            }
        } catch (Exception ex) {
            log.debug("[decodeWithReader][探测失败，将回退 ImageIO]", ex);
            return null;
        }
    }

    private byte[] getContentQuietly(OSSClient client, String path) {
        try {
            return client.getContent(path);
        } catch (Exception ex) {
            return null;
        }
    }

}
