package io.github.portaldalaran.kalimdor.infra.api.file;

import io.github.portaldalaran.kalimdor.infra.api.file.dto.FileAccessRespDTO;
import jakarta.validation.constraints.NotEmpty;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 文件 API 接口
 *
 * @author 芋道源码
 */
public interface FileApi {

    /**
     * 保存文件，并返回文件的访问路径
     *
     * @param content 文件内容
     * @return 文件路径
     */
    default String createFile(byte[] content) {
        return createFile(content, null, null, null);
    }

    /**
     * 保存文件，并返回文件的访问路径
     *
     * @param content 文件内容
     * @param name    文件名称，允许空
     * @return 文件路径
     */
    default String createFile(byte[] content, String name) {
        return createFile(content, name, null, null);
    }

    /**
     * 保存文件，并返回文件的访问路径
     *
     * @param content   文件内容
     * @param name      文件名称，允许空
     * @param directory 目录，允许空
     * @param type      文件的 MIME 类型，允许空
     * @return 文件路径
     */
    String createFile(@NotEmpty(message = "文件内容不能为空") byte[] content,
                      String name, String directory, String type);

    /**
     * 生成文件预签名地址，用于读取
     *
     * @param url               完整的文件访问地址
     * @param expirationSeconds 访问有效期，单位秒
     * @return 文件预签名地址
     */
    String presignGetUrl(@NotEmpty(message = "URL 不能为空") String url,
                         Integer expirationSeconds);

    /**
     * 为稳定 url 补齐临时读地址与刷新票（仅已鉴权业务接口调用）
     *
     * @param url 业务字段中的稳定 url
     * @return 读访问信息
     */
    FileAccessRespDTO fillAccess(String url);

    /**
     * 批量补齐读访问信息
     *
     * @param urls 稳定 url 列表
     * @return 与入参顺序对应
     */
    List<FileAccessRespDTO> fillAccessList(Collection<String> urls);

    /**
     * 稳定 url 转为可展示临时地址；失败则回退原值
     *
     * @param url 业务字段中的稳定 url
     * @return 临时读地址或原 url
     */
    String toAccessUrl(String url);

    /**
     * 批量将稳定 url 转为可展示临时地址（保持顺序）
     *
     * @param urls 稳定 url 列表
     * @return 与入参等长；空入参返回空列表
     */
    List<String> toAccessUrls(Collection<String> urls);

    /**
     * 稳定 url → 临时读地址映射（去重签发）；失败项映射为原值
     *
     * @param urls 稳定 url
     * @return key 为入参原串
     */
    Map<String, String> toAccessUrlMap(Collection<String> urls);

    /**
     * 将富文本 HTML 中 img/video/source 的 src 批量换成临时读地址（小程序/C 端展示用）
     *
     * @param html 入库的稳定 HTML
     * @return 可直接渲染的 HTML；入参空则原样返回
     */
    String rewriteHtmlAccess(String html);

}
