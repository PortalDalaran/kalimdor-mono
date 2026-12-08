package io.github.portaldalaran.kalimdor.infra.service.file;

import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file.FileAccessRespVO;

import java.util.Collection;
import java.util.List;

/**
 * 文件读访问签发：业务接口补签、HMAC 票刷新。禁止对外裸 path mint。
 *
 * @author aohee@163.com
 */
public interface FileAccessService {

    /**
     * 为稳定 url 签发临时读地址与刷新票（已鉴权业务接口调用）
     *
     * @param sourceUrl 业务字段中的 url（可能带历史签名 query）
     * @return 读访问信息；入参为空时返回 null
     */
    FileAccessRespVO fill(String sourceUrl);

    /**
     * 批量签发，避免 N+1
     *
     * @param sourceUrls 稳定 url 列表
     * @return 与入参顺序对应，空元素对应 null
     */
    List<FileAccessRespVO> fillAll(Collection<String> sourceUrls);

    /**
     * 仅对 infra_file 已登记对象现签（HTTP fill-access，禁止裸 path 开票）
     *
     * @param sourceUrl 源地址
     * @return 读访问信息；未登记则 null
     */
    FileAccessRespVO fillRegistered(String sourceUrl);

    /**
     * 批量对已登记对象现签，跳过未登记项
     *
     * @param sourceUrls 源地址列表
     * @return 仅含成功项
     */
    List<FileAccessRespVO> fillRegisteredAll(Collection<String> sourceUrls);

    /**
     * 按 HMAC 票刷新读签名。非法票静默跳过，不回显对象是否存在。
     *
     * @param tickets 刷新票
     * @return 仍有效并成功换签的列表
     */
    List<FileAccessRespVO> refresh(List<String> tickets);

    /**
     * 已知 configId + path 时签发（上传、直传预签名成功后）
     *
     * @param configId  存储配置编号
     * @param path      对象 path
     * @param stableUrl 稳定 url
     * @return 读访问信息
     */
    FileAccessRespVO issue(Long configId, String path, String stableUrl);

}
