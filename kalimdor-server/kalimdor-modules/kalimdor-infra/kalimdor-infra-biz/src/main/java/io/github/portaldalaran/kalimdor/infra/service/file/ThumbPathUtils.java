package io.github.portaldalaran.kalimdor.infra.service.file;

import io.github.portaldalaran.kalimdor.framework.commons.file.FileUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Locale;
import java.util.Set;

/**
 * 缩略图路径推导工具
 * <p>
 * 约定：缩略图与主图<strong>同目录</strong>，主体名 + 档位后缀 + .jpg。
 * 例：{@code 20260824/photo_123.jpg} → {@code 20260824/photo_123_t400.jpg}
 * <p>
 * 任意一端拿到主图 path / url 均可机械推导缩略图地址，无 schema 依赖。
 *
 * @author aohee@163.com
 */
public final class ThumbPathUtils {

    /**
     * 可生成缩略图的图片扩展名（JDK ImageIO 可解码；gif 取首帧静态图；webp 解码失败自动降级）
     */
    private static final Set<String> IMAGE_EXTS = Set.of("jpg", "jpeg", "png", "bmp", "gif");

    private ThumbPathUtils() {
    }

    /**
     * 主图 path → 缩略图 path（保留父目录，只改最后一段文件名）
     *
     * @param mainPath 主图对象 path
     * @param size     档位
     * @return 缩略图 path；非图片或非法 path 返回 null
     */
    public static String derive(String mainPath, ThumbSize size) {
        if (StringUtils.isBlank(mainPath) || size == null) {
            return null;
        }
        String normalized = mainPath.replace('\\', '/');
        int slash = normalized.lastIndexOf('/');
        String dir = slash >= 0 ? normalized.substring(0, slash + 1) : "";
        String file = slash >= 0 ? normalized.substring(slash + 1) : normalized;
        if (StringUtils.isBlank(file) || !isImageFileName(file)) {
            return null;
        }
        String body = FileUtils.mainName(file);
        if (StringUtils.isBlank(body)) {
            return null;
        }
        // 已是该档位缩略图时保持幂等
        if (StringUtils.endsWith(body, size.getSuffix())) {
            return dir + body + ".jpg";
        }
        return dir + body + size.getSuffix() + ".jpg";
    }

    /**
     * 缩略图 path → 主图主体名（不含扩展名；扩展名由调用方持有）
     */
    public static String toMainBody(String thumbPath, ThumbSize size) {
        if (StringUtils.isBlank(thumbPath) || size == null) {
            return null;
        }
        String normalized = thumbPath.replace('\\', '/');
        int slash = normalized.lastIndexOf('/');
        String dir = slash >= 0 ? normalized.substring(0, slash + 1) : "";
        String file = slash >= 0 ? normalized.substring(slash + 1) : normalized;
        String body = FileUtils.mainName(file);
        if (StringUtils.isBlank(body) || !StringUtils.endsWith(body, size.getSuffix())) {
            return null;
        }
        return dir + StringUtils.removeEnd(body, size.getSuffix());
    }

    /**
     * path 是否为可生成缩略图的图片（按扩展名）
     */
    public static boolean isImagePath(String path) {
        if (StringUtils.isBlank(path)) {
            return false;
        }
        String normalized = path.replace('\\', '/');
        int slash = normalized.lastIndexOf('/');
        String file = slash >= 0 ? normalized.substring(slash + 1) : normalized;
        return isImageFileName(file);
    }

    /**
     * path 是否为缩略图（按档位后缀判断，删除联动用）
     */
    public static boolean isThumb(String path) {
        if (StringUtils.isBlank(path)) {
            return false;
        }
        String normalized = path.replace('\\', '/');
        int slash = normalized.lastIndexOf('/');
        String file = slash >= 0 ? normalized.substring(slash + 1) : normalized;
        String mainName = FileUtils.mainName(file);
        if (StringUtils.isBlank(mainName)) {
            return false;
        }
        for (ThumbSize size : ThumbSize.values()) {
            if (StringUtils.endsWith(mainName, size.getSuffix())) {
                return true;
            }
        }
        return false;
    }

    private static boolean isImageFileName(String fileName) {
        String ext = StringUtils.lowerCase(FileUtils.extName(fileName), Locale.ROOT);
        return IMAGE_EXTS.contains(ext);
    }

}
