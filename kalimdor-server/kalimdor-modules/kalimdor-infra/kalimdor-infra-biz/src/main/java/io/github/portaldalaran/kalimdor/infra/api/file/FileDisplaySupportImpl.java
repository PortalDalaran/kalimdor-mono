package io.github.portaldalaran.kalimdor.infra.api.file;

import io.github.portaldalaran.kalimdor.infra.api.file.dto.FileAccessRespDTO;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * 读模型文件现签实现：去重后委托 {@link FileApi} 签发。
 *
 * @author aohee@163.com
 */
@Component
public class FileDisplaySupportImpl implements FileDisplaySupport {

    @Resource
    private FileApi fileApi;

    /**
     * 稳定 url → 临时读地址
     *
     * @param url 稳定 url
     * @return 可展示地址
     */
    @Override
    public String url(String url) {
        return fileApi.toAccessUrl(url);
    }

    /**
     * 批量稳定 url → 临时读地址
     *
     * @param urls 稳定 url
     * @return 与入参等长
     */
    @Override
    public List<String> urls(Collection<String> urls) {
        return fileApi.toAccessUrls(urls);
    }

    /**
     * 富文本媒体 src 换成临时读地址
     *
     * @param html 入库 HTML
     * @return 可渲染 HTML
     */
    @Override
    public String html(String html) {
        return fileApi.rewriteHtmlAccess(html);
    }

    /**
     * 就地改写单 url 字段（先收集去重再签发）
     *
     * @param beans  VO 列表
     * @param fields 字段
     * @param <T>    VO 类型
     */
    @Override
    public <T> void rewriteUrls(Collection<T> beans, List<FileStringField<T>> fields) {
        if (isEmpty(beans) || isEmpty(fields)) {
            return;
        }
        List<String> collected = new ArrayList<>();
        for (T bean : beans) {
            if (bean == null) {
                continue;
            }
            for (FileStringField<T> field : fields) {
                String value = field.getter().apply(bean);
                if (StringUtils.isNotBlank(value)) {
                    collected.add(value);
                }
            }
        }
        Map<String, String> accessMap = fileApi.toAccessUrlMap(collected);
        for (T bean : beans) {
            if (bean == null) {
                continue;
            }
            for (FileStringField<T> field : fields) {
                String value = field.getter().apply(bean);
                if (StringUtils.isBlank(value)) {
                    continue;
                }
                String accessUrl = accessMap.get(value);
                if (accessUrl != null) {
                    field.setter().accept(bean, accessUrl);
                }
            }
        }
    }

    /**
     * 原图签发 accessUrl；缩略图签发 400 或 1080 档（库空则按原图懒生成）
     *
     * @param beans    VO 列表
     * @param original 原图字段
     * @param thumb    缩略图字段
     * @param large    true 时优先 1080 预览档
     * @param <T>      VO 类型
     */
    @Override
    public <T> void rewriteImageUrls(Collection<T> beans, FileStringField<T> original, FileStringField<T> thumb,
                                     boolean large) {
        if (isEmpty(beans) || original == null || thumb == null) {
            return;
        }
        List<String> collected = new ArrayList<>();
        LinkedHashSet<String> unique = new LinkedHashSet<>();
        for (T bean : beans) {
            if (bean == null) {
                continue;
            }
            String media = original.getter().apply(bean);
            if (StringUtils.isNotBlank(media)) {
                unique.add(media);
            }
            String thumbUrl = thumb.getter().apply(bean);
            if (StringUtils.isNotBlank(thumbUrl)) {
                unique.add(thumbUrl);
            }
        }
        collected.addAll(unique);
        List<FileAccessRespDTO> filled = fileApi.fillAccessList(collected);
        Map<String, FileAccessRespDTO> accessByRaw = new HashMap<>();
        for (int i = 0; i < collected.size() && i < filled.size(); i++) {
            FileAccessRespDTO dto = filled.get(i);
            if (dto != null) {
                accessByRaw.put(collected.get(i), dto);
            }
        }
        for (T bean : beans) {
            if (bean == null) {
                continue;
            }
            String media = original.getter().apply(bean);
            FileAccessRespDTO mediaAccess = StringUtils.isNotBlank(media) ? accessByRaw.get(media) : null;
            if (mediaAccess != null && StringUtils.isNotBlank(mediaAccess.getAccessUrl())) {
                original.setter().accept(bean, mediaAccess.getAccessUrl());
            }
            String thumbAccess = pickThumbAccess(mediaAccess, large);
            if (StringUtils.isBlank(thumbAccess)) {
                String storedThumb = thumb.getter().apply(bean);
                FileAccessRespDTO thumbDto = StringUtils.isNotBlank(storedThumb) ? accessByRaw.get(storedThumb) : null;
                if (thumbDto != null && StringUtils.isNotBlank(thumbDto.getAccessUrl())) {
                    thumbAccess = thumbDto.getAccessUrl();
                }
            }
            if (StringUtils.isNotBlank(thumbAccess)) {
                thumb.setter().accept(bean, thumbAccess);
            }
        }
    }

    /**
     * 就地改写 HTML 字段
     *
     * @param beans  VO 列表
     * @param fields HTML 字段
     * @param <T>    VO 类型
     */
    @Override
    public <T> void rewriteHtmls(Collection<T> beans, List<FileStringField<T>> fields) {
        if (isEmpty(beans) || isEmpty(fields)) {
            return;
        }
        for (T bean : beans) {
            if (bean == null) {
                continue;
            }
            for (FileStringField<T> field : fields) {
                String html = field.getter().apply(bean);
                if (StringUtils.isBlank(html)) {
                    continue;
                }
                field.setter().accept(bean, fileApi.rewriteHtmlAccess(html));
            }
        }
    }

    /**
     * 就地改写 url 列表字段（先收集去重再签发）
     *
     * @param beans  VO 列表
     * @param fields 列表字段
     * @param large  true 时每项换成 1080 预览档
     * @param <T>    VO 类型
     */
    @Override
    public <T> void rewriteUrlLists(Collection<T> beans, List<FileListField<T>> fields, boolean large) {
        if (isEmpty(beans) || isEmpty(fields)) {
            return;
        }
        List<String> collected = new ArrayList<>();
        for (T bean : beans) {
            if (bean == null) {
                continue;
            }
            for (FileListField<T> field : fields) {
                List<String> values = field.getter().apply(bean);
                if (values == null) {
                    continue;
                }
                for (String value : values) {
                    if (StringUtils.isNotBlank(value)) {
                        collected.add(value);
                    }
                }
            }
        }
        List<FileAccessRespDTO> filled = fileApi.fillAccessList(collected);
        Map<String, FileAccessRespDTO> accessByRaw = new HashMap<>();
        for (int i = 0; i < collected.size() && i < filled.size(); i++) {
            FileAccessRespDTO dto = filled.get(i);
            if (dto != null) {
                accessByRaw.put(collected.get(i), dto);
            }
        }
        for (T bean : beans) {
            if (bean == null) {
                continue;
            }
            for (FileListField<T> field : fields) {
                List<String> values = field.getter().apply(bean);
                if (values == null || values.isEmpty()) {
                    continue;
                }
                List<String> signed = new ArrayList<>(values.size());
                for (String value : values) {
                    if (StringUtils.isBlank(value)) {
                        signed.add(value);
                        continue;
                    }
                    FileAccessRespDTO dto = accessByRaw.get(value);
                    String display = pickListAccess(dto, large);
                    signed.add(StringUtils.isNotBlank(display) ? display : value);
                }
                field.setter().accept(bean, signed);
            }
        }
    }

    /**
     * 列表项展示地址：{@code large=true} 优先 1080，缺档回退 400，再回退原图 accessUrl
     */
    private static String pickListAccess(FileAccessRespDTO dto, boolean large) {
        if (dto == null) {
            return null;
        }
        if (large) {
            String thumb = pickThumbAccess(dto, true);
            if (StringUtils.isNotBlank(thumb)) {
                return thumb;
            }
        }
        return dto.getAccessUrl();
    }

    /**
     * 从稳定字段复制临时读地址，不覆盖源字段
     *
     * @param bean         VO
     * @param sourceGetter 稳定 url
     * @param targetSetter 临时读地址
     * @param <T>          VO 类型
     */
    @Override
    public <T> void copyUrl(T bean, Function<T, String> sourceGetter, BiConsumer<T, String> targetSetter) {
        if (bean == null) {
            return;
        }
        String url = sourceGetter.apply(bean);
        if (StringUtils.isBlank(url)) {
            return;
        }
        targetSetter.accept(bean, fileApi.toAccessUrl(url));
    }

    /**
     * 大图优先 previewAccessUrl，缺档回退 400px thumbAccessUrl
     */
    private static String pickThumbAccess(FileAccessRespDTO mediaAccess, boolean large) {
        if (mediaAccess == null) {
            return null;
        }
        if (large && StringUtils.isNotBlank(mediaAccess.getPreviewAccessUrl())) {
            return mediaAccess.getPreviewAccessUrl();
        }
        return mediaAccess.getThumbAccessUrl();
    }

    private static boolean isEmpty(Collection<?> collection) {
        return collection == null || collection.isEmpty();
    }
}
