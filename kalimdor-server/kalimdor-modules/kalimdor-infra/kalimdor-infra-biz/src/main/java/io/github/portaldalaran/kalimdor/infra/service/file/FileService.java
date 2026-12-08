package io.github.portaldalaran.kalimdor.infra.service.file;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file.FileCreateReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file.FilePageReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file.FilePresignedUrlRespVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file.FileUploadRespVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.file.FileDO;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * 文件 Service 接口
 *
 * @author 芋道源码
 */
public interface FileService {

    /**
     * 获得文件分页
     *
     * @param pageReqVO 分页查询
     * @return 文件分页
     */
    PageResult<FileDO> getFilePage(FilePageReqVO pageReqVO);

    /**
     * 保存文件，并返回稳定访问路径（无签名 query）
     *
     * @param content   文件内容
     * @param name      文件名称，允许空
     * @param directory 目录，允许空
     * @param type      文件的 MIME 类型，允许空
     * @return 稳定文件 URL
     */
    String createFile(@NotEmpty(message = "文件内容不能为空") byte[] content,
                      String name, String directory, String type);

    /**
     * 保存文件，并返回上传响应（含 accessUrl / 刷新票）
     *
     * @param content   文件内容
     * @param name      文件名称，允许空
     * @param directory 目录，允许空
     * @param type      文件的 MIME 类型，允许空
     * @return 上传响应
     */
    FileUploadRespVO createFileOfUploadResp(@NotEmpty(message = "文件内容不能为空") byte[] content,
                                            String name, String directory, String type);

    /**
     * 保存文件，并返回文件对象
     *
     * @param content   文件内容
     * @param name      文件名称，允许空
     * @param directory 目录，允许空
     * @param type      文件的 MIME 类型，允许空
     * @return 文件路径
     */
    FileDO createFileOfResultDO(@NotEmpty(message = "文件内容不能为空") byte[] content,
                                String name, String directory, String type);

    /**
     * 生成文件预签名地址信息，用于上传
     *
     * @param name      文件名
     * @param directory 目录
     * @return 预签名地址信息
     */
    FilePresignedUrlRespVO presignPutUrl(@NotEmpty(message = "文件名不能为空") String name,
                                         String directory);

    /**
     * 生成文件预签名地址信息，用于读取
     *
     * @param url               完整的文件访问地址
     * @param expirationSeconds 访问有效期，单位秒
     * @return 文件预签名地址
     */
    String presignGetUrl(String url, Integer expirationSeconds);

    /**
     * 创建文件
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createFile(FileCreateReqVO createReqVO);

    /**
     * 删除文件
     *
     * @param id 编号
     */
    void deleteFile(Long id) throws Exception;

    /**
     * 批量删除文件
     *
     * @param ids 编号列表
     */
    void deleteFileList(List<Long> ids) throws Exception;

    /**
     * 校验配置是否允许匿名 GET 代理（S3 私有桶禁止）
     *
     * @param configId 配置编号
     */
    void validateAnonymousGetAllowed(Long configId);

    /**
     * 获得文件内容
     *
     * @param configId 配置编号
     * @param path     文件路径
     * @return 文件内容
     */
    byte[] getFileContent(Long configId, String path) throws Exception;

}
