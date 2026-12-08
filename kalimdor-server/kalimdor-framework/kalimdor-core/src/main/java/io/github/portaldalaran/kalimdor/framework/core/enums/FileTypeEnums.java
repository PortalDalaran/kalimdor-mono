package io.github.portaldalaran.kalimdor.framework.core.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import io.github.portaldalaran.kalimdor.framework.core.pojo.BaseEnum;
import lombok.Getter;

import java.util.Arrays;

/**
 * 上传文件类型
 *
 * @author aohee@163.com\
 */

@Getter
public enum FileTypeEnums implements BaseEnum<Integer, String> {
    /**
     * 图片 image file suffix,ex:jpg,png
     */
    IMAGE(1, "Image"),
    /**
     * 视频 Media file suffix.ex:avi
     */
    MEDIA(2, "Media"),
    /**
     * 文档
     */
    DOCUMENT(3, "Document"),
    /**
     * 音频
     */
    MUSIC(4, "Music");
    @EnumValue
    private Integer code;
    private String desc;

    FileTypeEnums(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    @Override
    public Integer code() {
        return this.code;
    }

    @Override
    public String desc() {
        return this.desc;
    }

    @Override
    public String getName() {
        return name();
    }

    @Override
    public Integer[] array() {
        return Arrays.stream(values()).mapToInt(FileTypeEnums::code).boxed().toArray(Integer[]::new);
    }

}
