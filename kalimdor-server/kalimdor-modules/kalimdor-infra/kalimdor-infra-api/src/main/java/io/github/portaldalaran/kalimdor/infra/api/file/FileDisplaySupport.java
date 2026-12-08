package io.github.portaldalaran.kalimdor.infra.api.file;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * 读模型文件现签：按字段形态（单 url / url 列表 / HTML）就地换成临时读地址。
 * <p>
 * 列表场景会先收集去重再签发，避免按实体复制 Helper。写模型请用 {@link #copyUrl}，不要覆盖稳定字段。
 *
 * @author aohee@163.com
 */
public interface FileDisplaySupport {

    /**
     * 稳定 url → 临时读地址；失败回退原值
     *
     * @param url 稳定 url
     * @return 可展示地址
     */
    String url(String url);

    /**
     * 批量稳定 url → 临时读地址（保持顺序）
     *
     * @param urls 稳定 url
     * @return 与入参等长
     */
    List<String> urls(Collection<String> urls);

    /**
     * 富文本中的媒体 src 换成临时读地址
     *
     * @param html 入库 HTML
     * @return 可渲染 HTML
     */
    String html(String html);

    /**
     * 就地改写集合上的单 url 字段（去重后一次签发）
     *
     * @param beans  VO 列表
     * @param fields 字段
     * @param <T>    VO 类型
     */
    <T> void rewriteUrls(Collection<T> beans, List<FileStringField<T>> fields);

    /**
     * 图片原图 + 缩略图成对现签：原图字段写 accessUrl，缩略图字段写 thumbAccessUrl（400px）。
     * <p>
     * thumb 库值为空时按原图懒生成后回填，避免列表只能拿到原图签名。
     *
     * @param beans    VO 列表
     * @param original 原图字段（如 mediaUrl）
     * @param thumb    缩略图字段（如 thumbUrl）
     * @param <T>      VO 类型
     */
    default <T> void rewriteImageUrls(Collection<T> beans, FileStringField<T> original, FileStringField<T> thumb) {
        rewriteImageUrls(beans, original, thumb, false);
    }

    /**
     * 图片原图 + 缩略图成对现签。
     * <p>
     * {@code large=false}：thumb 字段签发 400px；{@code large=true}：签发 1080 预览档（缺档回退 400）。
     *
     * @param beans    VO 列表
     * @param original 原图字段（如 mediaUrl）
     * @param thumb    缩略图字段（如 thumbUrl）
     * @param large    是否使用 1080 预览档
     * @param <T>      VO 类型
     */
    <T> void rewriteImageUrls(Collection<T> beans, FileStringField<T> original, FileStringField<T> thumb, boolean large);

    /**
     * 就地改写集合上的单 url 字段
     *
     * @param beans  VO 列表
     * @param fields 字段
     * @param <T>    VO 类型
     */
    @SuppressWarnings("unchecked")
    default <T> void rewriteUrls(Collection<T> beans, FileStringField<T>... fields) {
        rewriteUrls(beans, fields == null ? List.of() : List.of(fields));
    }

    /**
     * 单个 VO 的原图 + 缩略图成对现签
     *
     * @param bean     VO
     * @param original 原图字段
     * @param thumb    缩略图字段
     * @param <T>      VO 类型
     */
    default <T> void rewriteImageUrls(T bean, FileStringField<T> original, FileStringField<T> thumb) {
        rewriteImageUrls(bean, original, thumb, false);
    }

    /**
     * 单个 VO 的原图 + 缩略图成对现签
     *
     * @param bean     VO
     * @param original 原图字段
     * @param thumb    缩略图字段
     * @param large    是否使用 1080 预览档
     * @param <T>      VO 类型
     */
    default <T> void rewriteImageUrls(T bean, FileStringField<T> original, FileStringField<T> thumb, boolean large) {
        if (bean == null) {
            return;
        }
        rewriteImageUrls(Collections.singletonList(bean), original, thumb, large);
    }

    /**
     * 就地改写集合上的 HTML 字段
     *
     * @param beans  VO 列表
     * @param fields HTML 字段
     * @param <T>    VO 类型
     */
    <T> void rewriteHtmls(Collection<T> beans, List<FileStringField<T>> fields);

    /**
     * 就地改写集合上的 HTML 字段
     *
     * @param beans  VO 列表
     * @param fields HTML 字段
     * @param <T>    VO 类型
     */
    @SuppressWarnings("unchecked")
    default <T> void rewriteHtmls(Collection<T> beans, FileStringField<T>... fields) {
        rewriteHtmls(beans, fields == null ? List.of() : List.of(fields));
    }

    /**
     * 就地改写集合上的 url 列表字段（原图临时读地址）
     *
     * @param beans  VO 列表
     * @param fields 列表字段
     * @param <T>    VO 类型
     */
    default <T> void rewriteUrlLists(Collection<T> beans, List<FileListField<T>> fields) {
        rewriteUrlLists(beans, fields, false);
    }

    /**
     * 就地改写集合上的 url 列表字段。
     * <p>
     * {@code large=true}：每项换成 1080 预览档（缺档回退 400 / 原图），供小程序幻灯/封面展示。
     *
     * @param beans  VO 列表
     * @param fields 列表字段
     * @param large  是否使用 1080 预览档
     * @param <T>    VO 类型
     */
    <T> void rewriteUrlLists(Collection<T> beans, List<FileListField<T>> fields, boolean large);

    /**
     * 就地改写集合上的 url 列表字段
     *
     * @param beans  VO 列表
     * @param fields 列表字段
     * @param <T>    VO 类型
     */
    @SuppressWarnings("unchecked")
    default <T> void rewriteUrlLists(Collection<T> beans, FileListField<T>... fields) {
        rewriteUrlLists(beans, fields == null ? List.of() : List.of(fields), false);
    }

    /**
     * 就地改写集合上的 url 列表字段
     *
     * @param beans  VO 列表
     * @param large  是否使用 1080 预览档
     * @param fields 列表字段
     * @param <T>    VO 类型
     */
    @SuppressWarnings("unchecked")
    default <T> void rewriteUrlLists(Collection<T> beans, boolean large, FileListField<T>... fields) {
        rewriteUrlLists(beans, fields == null ? List.of() : List.of(fields), large);
    }

    /**
     * 从稳定字段复制出临时读地址，不覆盖源字段（如表单 / 头像）
     *
     * @param bean          VO
     * @param sourceGetter  稳定 url
     * @param targetSetter  临时读地址
     * @param <T>           VO 类型
     */
    <T> void copyUrl(T bean, Function<T, String> sourceGetter, BiConsumer<T, String> targetSetter);

    /**
     * 就地改写单个 VO 的 url 字段
     *
     * @param bean   VO
     * @param fields 字段
     * @param <T>    VO 类型
     */
    default <T> void rewriteUrls(T bean, List<FileStringField<T>> fields) {
        if (bean == null) {
            return;
        }
        rewriteUrls(Collections.singletonList(bean), fields);
    }

    /**
     * 就地改写单个 VO 的 url 字段
     *
     * @param bean   VO
     * @param fields 字段
     * @param <T>    VO 类型
     */
    @SuppressWarnings("unchecked")
    default <T> void rewriteUrls(T bean, FileStringField<T>... fields) {
        rewriteUrls(bean, fields == null ? List.of() : List.of(fields));
    }

    /**
     * 就地改写单个 VO 的 HTML 字段
     *
     * @param bean   VO
     * @param fields 字段
     * @param <T>    VO 类型
     */
    default <T> void rewriteHtmls(T bean, List<FileStringField<T>> fields) {
        if (bean == null) {
            return;
        }
        rewriteHtmls(Collections.singletonList(bean), fields);
    }

    /**
     * 就地改写单个 VO 的 HTML 字段
     *
     * @param bean   VO
     * @param fields 字段
     * @param <T>    VO 类型
     */
    @SuppressWarnings("unchecked")
    default <T> void rewriteHtmls(T bean, FileStringField<T>... fields) {
        rewriteHtmls(bean, fields == null ? List.of() : List.of(fields));
    }

    /**
     * 就地改写单个 VO 的 url 列表字段
     *
     * @param bean   VO
     * @param fields 字段
     * @param <T>    VO 类型
     */
    default <T> void rewriteUrlLists(T bean, List<FileListField<T>> fields) {
        if (bean == null) {
            return;
        }
        rewriteUrlLists(Collections.singletonList(bean), fields, false);
    }

    /**
     * 就地改写单个 VO 的 url 列表字段
     *
     * @param bean   VO
     * @param fields 列表字段
     * @param large  是否使用 1080 预览档
     * @param <T>    VO 类型
     */
    default <T> void rewriteUrlLists(T bean, List<FileListField<T>> fields, boolean large) {
        if (bean == null) {
            return;
        }
        rewriteUrlLists(Collections.singletonList(bean), fields, large);
    }

    /**
     * 就地改写单个 VO 的 url 列表字段
     *
     * @param bean   VO
     * @param fields 字段
     * @param <T>    VO 类型
     */
    @SuppressWarnings("unchecked")
    default <T> void rewriteUrlLists(T bean, FileListField<T>... fields) {
        rewriteUrlLists(bean, fields == null ? List.of() : List.of(fields), false);
    }

    /**
     * 就地改写单个 VO 的 url 列表字段
     *
     * @param bean   VO
     * @param large  是否使用 1080 预览档
     * @param fields 列表字段
     * @param <T>    VO 类型
     */
    @SuppressWarnings("unchecked")
    default <T> void rewriteUrlLists(T bean, boolean large, FileListField<T>... fields) {
        rewriteUrlLists(bean, fields == null ? List.of() : List.of(fields), large);
    }
}
