package io.github.portaldalaran.kalimdor.infra.service.file;


import com.google.common.annotations.VisibleForTesting;
import io.github.portaldalaran.kalimdor.framework.commons.date.DateUtils;
import io.github.portaldalaran.kalimdor.framework.commons.file.FileTypeUtils;
import io.github.portaldalaran.kalimdor.framework.commons.file.FileUtils;
import io.github.portaldalaran.kalimdor.framework.commons.http.HttpContextUtils;
import io.github.portaldalaran.kalimdor.framework.commons.text.StringConstants;
import io.github.portaldalaran.kalimdor.framework.commons.utils.BeanUtils;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.crypt.utils.SHACoder;
import io.github.portaldalaran.kalimdor.framework.oss.core.client.OSSClient;
import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file.FileCreateReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file.FilePageReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file.FilePresignedUrlRespVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file.FileAccessRespVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file.FileUploadRespVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.file.FileDO;
import io.github.portaldalaran.kalimdor.infra.dal.mysql.file.FileMapper;
import jakarta.annotation.Resource;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static io.github.portaldalaran.kalimdor.framework.core.utils.ServiceExceptionUtils.exception;
import static io.github.portaldalaran.kalimdor.infra.constants.ErrorCodeConstants.FILE_ANONYMOUS_GET_DENIED;
import static io.github.portaldalaran.kalimdor.infra.constants.ErrorCodeConstants.FILE_NOT_EXISTS;


/**
 * 文件 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Slf4j
public class FileServiceImpl implements FileService {

    /**
     * 上传文件的前缀，是否包含日期（yyyyMMdd）
     * <p>
     * 目的：按照日期，进行分目录
     */
    static boolean PATH_PREFIX_DATE_ENABLE = true;
    /**
     * 上传文件的后缀，是否包含时间戳
     * <p>
     * 目的：保证文件的唯一性，避免覆盖
     * 定制：可按需调整成 UUID、或者其他方式
     */
    static boolean PATH_SUFFIX_TIMESTAMP_ENABLE = true;

    @Resource
    private FileConfigService fileConfigService;

    @Resource
    private FileMapper fileMapper;

    @Resource
    private FileAccessService fileAccessService;

    @Resource
    private ImageThumbService imageThumbService;

    @Override
    public PageResult<FileDO> getFilePage(FilePageReqVO pageReqVO) {
        return fileMapper.selectPage(pageReqVO);
    }

    @Override
    @SneakyThrows
    public String createFile(byte[] content, String name, String directory, String type) {
        FileDO fileDO = createFileOfResultDO(content, name, directory, type);
        return fileDO.getUrl();
    }


    @Override
    @SneakyThrows
    public FileDO createFileOfResultDO(byte[] content, String name, String directory, String type) {
        // 1.1 处理 type 为空的情况
        if (StringUtils.isBlank(type)) {
            type = FileTypeUtils.getMineType(content, name);
        }
        // 1.2 处理 name 为空的情况
        if (StringUtils.isBlank(name)) {
            name = SHACoder.getSha256(content);
        }
        if (StringUtils.isBlank(FileUtils.extName(name))) {
            // 如果 name 没有后缀 type，则补充后缀
            String extension = FileTypeUtils.getExtension(type);
            if (StringUtils.isNotBlank(extension)) {
                name = name + extension;
            }
        }

        // 2.1 生成上传的 path，需要保证唯一
        String path = generateUploadPath(name, directory);
        // 2.2 上传到文件存储器
        OSSClient client = fileConfigService.getMasterFileClient();
        Assert.notNull(client, "客户端(master) 不能为空");
        String url = HttpContextUtils.removeUrlQuery(client.upload(content, path, type));

        // 2.3 图片自动生成 400/1080 两档缩略图（失败静默降级，不阻断上传主流程）
        if (FileTypeUtils.isImage(type)) {
            imageThumbService.createAllThumbs(client.getId(), path, content, type);
        }

        FileDO fileDO = new FileDO().setConfigId(client.getId())
                .setName(name).setPath(path).setUrl(url)
                .setType(type).setSize(content.length);

        // 3. 保存到数据库
        fileMapper.insert(fileDO);
        return fileDO;
    }

    @Override
    public FileUploadRespVO createFileOfUploadResp(byte[] content, String name, String directory, String type) {
        FileDO fileDO = createFileOfResultDO(content, name, directory, type);
        FileAccessRespVO access = fileAccessService.issue(fileDO.getConfigId(), fileDO.getPath(), fileDO.getUrl());
        FileUploadRespVO respVO = new FileUploadRespVO();
        respVO.setId(fileDO.getId());
        respVO.setConfigId(fileDO.getConfigId());
        respVO.setPath(fileDO.getPath());
        respVO.setName(fileDO.getName());
        respVO.setType(fileDO.getType());
        respVO.setSize(fileDO.getSize());
        if (access != null) {
            respVO.setUrl(access.getUrl());
            respVO.setAccessUrl(access.getAccessUrl());
            respVO.setThumbUrl(access.getThumbUrl());
            respVO.setThumbAccessUrl(access.getThumbAccessUrl());
            respVO.setPreviewUrl(access.getPreviewUrl());
            respVO.setPreviewAccessUrl(access.getPreviewAccessUrl());
            respVO.setAccessTicket(access.getAccessTicket());
            respVO.setExpireAt(access.getExpireAt());
        } else {
            respVO.setUrl(fileDO.getUrl());
            respVO.setAccessUrl(fileDO.getUrl());
        }
        return respVO;
    }

    @VisibleForTesting
    String generateUploadPath(String name, String directory) {
        // 1. 生成前缀、后缀
        String prefix = null;
        if (PATH_PREFIX_DATE_ENABLE) {
            prefix = LocalDateTime.now().format(DateTimeFormatter.ofPattern(DateUtils.FORMAT_PURE_YEAR_MONTH_DAY));
        }
        String suffix = null;
        if (PATH_SUFFIX_TIMESTAMP_ENABLE) {
            suffix = String.valueOf(System.currentTimeMillis());
        }

        // 2.1 先拼接 suffix 后缀
        if (StringUtils.isNotBlank(suffix)) {
            String ext = FileUtils.extName(name);
            if (StringUtils.isNotBlank(ext)) {
                name = FileUtils.mainName(name) + StringConstants.UNDERLINE + suffix + StringConstants.DOT + ext;
            } else {
                name = name + StringConstants.UNDERLINE + suffix;
            }
        }
        // 2.2 再拼接 prefix 前缀
        if (StringUtils.isNotBlank(prefix)) {
            name = prefix + StringConstants.SLASH + name;
        }
        // 2.3 最后拼接 directory 目录
        if (StringUtils.isNotBlank(directory)) {
            name = directory + StringConstants.SLASH + name;
        }
        return name;
    }

    @Override
    @SneakyThrows
    public FilePresignedUrlRespVO presignPutUrl(String name, String directory) {
        String path = generateUploadPath(name, directory);
        OSSClient fileClient = fileConfigService.getMasterFileClient();
        String uploadUrl = fileClient.presignPutUrl(path);
        String stableUrl = fileClient.getStableUrl(path);
        FileAccessRespVO access = fileAccessService.issue(fileClient.getId(), path, stableUrl);
        FilePresignedUrlRespVO respVO = new FilePresignedUrlRespVO()
                .setConfigId(fileClient.getId())
                .setPath(path)
                .setUploadUrl(uploadUrl)
                .setUrl(stableUrl);
        if (access != null) {
            respVO.setAccessUrl(access.getAccessUrl())
                    .setAccessTicket(access.getAccessTicket())
                    .setExpireAt(access.getExpireAt());
        }
        return respVO;
    }

    @Override
    public String presignGetUrl(String url, Integer expirationSeconds) {
        FileAccessRespVO access = fileAccessService.fill(url);
        return access != null ? access.getAccessUrl() : null;
    }

    @Override
    public Long createFile(FileCreateReqVO createReqVO) {
        // 目的：移除私有桶情况下，URL 的签名参数
        createReqVO.setUrl(HttpContextUtils.removeUrlQuery(createReqVO.getUrl()));
        FileDO file = BeanUtils.toBean(createReqVO, FileDO.class);
        fileMapper.insert(file);
        // CLIENT 预签名直传不经过后端：图片在记账时补生成缩略图（best-effort，失败留给代理端点懒生成兜底）
        if (FileTypeUtils.isImage(file.getType())) {
            createThumbBestEffort(file.getConfigId(), file.getPath(), file.getType());
        }
        return file.getId();
    }

    @Override
    public void deleteFile(Long id) throws Exception {
        // 校验存在
        FileDO file = validateFileExists(id);

        // 从文件存储器中删除
        OSSClient client = fileConfigService.getFileClient(file.getConfigId());
        Assert.notNull(client, MessageFormat.format("客户端{0} 不能为空", file.getConfigId()));
        client.delete(file.getPath());
        deleteThumbQuietly(client, file.getPath());

        // 删除记录
        fileMapper.deleteById(id);
    }

    @Override
    @SneakyThrows
    public void deleteFileList(List<Long> ids) {
        // 删除文件
        List<FileDO> files = fileMapper.selectByIds(ids);
        for (FileDO file : files) {
            // 获取客户端
            OSSClient client = fileConfigService.getFileClient(file.getConfigId());
            Assert.notNull(client, MessageFormat.format("客户端{0} 不能为空", file.getConfigId()));
            // 删除文件
            client.delete(file.getPath());
            deleteThumbQuietly(client, file.getPath());
        }

        // 删除记录
        fileMapper.deleteByIds(ids);
    }

    /**
     * CLIENT 直传记账后补生成缩略图：拉回原图内容生成，失败静默（懒生成兜底）
     */
    private void createThumbBestEffort(Long configId, String path, String type) {
        try {
            OSSClient client = fileConfigService.getFileClient(configId);
            if (client == null || StringUtils.isBlank(path)) {
                return;
            }
            byte[] content = client.getContent(path);
            imageThumbService.createAllThumbs(configId, path, content, type);
        } catch (Exception ex) {
            log.warn("[createThumbBestEffort][path({}) 补生成缩略图失败，留待懒生成兜底]", path, ex);
        }
    }

    /**
     * 删除主图时联动删除缩略图（不存在/失败忽略）
     */
    private void deleteThumbQuietly(OSSClient client, String mainPath) {
        try {
            for (ThumbSize size : ThumbSize.values()) {
                String thumbPath = ThumbPathUtils.derive(mainPath, size);
                if (StringUtils.isNotBlank(thumbPath)) {
                    client.delete(thumbPath);
                }
            }
        } catch (Exception ex) {
            log.warn("[deleteThumbQuietly][mainPath({}) 删除缩略图失败]", mainPath, ex);
        }
    }

    private FileDO validateFileExists(Long id) {
        FileDO fileDO = fileMapper.selectById(id);
        if (fileDO == null) {
            throw exception(FILE_NOT_EXISTS);
        }
        return fileDO;
    }

    @Override
    public byte[] getFileContent(Long configId, String path) throws Exception {
        OSSClient client = fileConfigService.getFileClient(configId);
        Assert.notNull(client, MessageFormat.format("客户端{0} 不能为空", configId));
        return client.getContent(path);
    }

    @Override
    public void validateAnonymousGetAllowed(Long configId) {
        OSSClient client = fileConfigService.getFileClient(configId);
        Assert.notNull(client, MessageFormat.format("客户端{0} 不能为空", configId));
        if (!client.allowAnonymousGet()) {
            throw exception(FILE_ANONYMOUS_GET_DENIED);
        }
    }

}
