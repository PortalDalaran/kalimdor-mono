package io.github.portaldalaran.kalimdor.infra.service.file;

/**
 * 缩略图档位
 * <p>
 * 路径约定：主图 path 去扩展名 + 后缀 + .jpg，与主图同目录
 * 例：20260824/photo_123.jpg -> 20260824/photo_123_t400.jpg
 *
 * @author aohee@163.com
 */
public enum ThumbSize {

    /**
     * 列表卡片档：后台表格 / 相册九宫格 / 资讯小封面
     */
    T400("_t400", 400, 0.82f),

    /**
     * 预览档：小程序列表封面、详情顶栏、Banner 等接近满屏的图
     */
    T1080("_t1080", 1080, 0.85f);

    /**
     * 路径后缀
     */
    private final String suffix;
    /**
     * 目标宽（等比缩放，宽高均不超过该值，不放大）
     */
    private final int width;
    /**
     * JPEG 输出质量（0~1）
     */
    private final float quality;

    ThumbSize(String suffix, int width, float quality) {
        this.suffix = suffix;
        this.width = width;
        this.quality = quality;
    }

    public String getSuffix() {
        return suffix;
    }

    public int getWidth() {
        return width;
    }

    public float getQuality() {
        return quality;
    }

    /**
     * 按宽度解析档位（文件代理 ?thumb=400 / 1080）
     *
     * @param width 目标宽
     * @return 档位；未知宽度返回 null
     */
    public static ThumbSize fromWidth(Integer width) {
        if (width == null) {
            return null;
        }
        for (ThumbSize size : values()) {
            if (size.width == width) {
                return size;
            }
        }
        return null;
    }

}
