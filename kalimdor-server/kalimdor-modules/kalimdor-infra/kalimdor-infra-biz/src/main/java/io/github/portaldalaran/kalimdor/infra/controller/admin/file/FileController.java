package io.github.portaldalaran.kalimdor.infra.controller.admin.file;

import io.github.portaldalaran.kalimdor.framework.commons.file.FileUtils;
import io.github.portaldalaran.kalimdor.framework.commons.text.CharSequenceUtils;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.core.utils.PageResultUtils;
import io.github.portaldalaran.kalimdor.framework.tenant.core.aop.TenantIgnore;
import io.github.portaldalaran.kalimdor.framework.web.encrypt.core.annotation.ApiEncryptIgnore;
import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file.*;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.file.FileDO;
import io.github.portaldalaran.kalimdor.infra.service.file.FileAccessService;
import io.github.portaldalaran.kalimdor.infra.service.file.FileService;
import io.github.portaldalaran.kalimdor.infra.service.file.ImageThumbService;
import io.github.portaldalaran.kalimdor.infra.service.file.ThumbPathUtils;
import io.github.portaldalaran.kalimdor.infra.service.file.ThumbSize;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static io.github.portaldalaran.kalimdor.framework.commons.file.FileTypeUtils.writeAttachment;
import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;

/**
 * 管理后台 - 文件 Controller
 *
 * @author aohee@163.com
 */
@RestController
@RequestMapping("/infra/file")
@Validated
@Slf4j
public class FileController {

    @Resource
    private FileService fileService;

    @Resource
    private FileAccessService fileAccessService;

    @Resource
    private ImageThumbService imageThumbService;

    /**
     * 上传文件
     *
     * @param uploadReqVO 文件上传请求参数
     * @return 稳定 url + 临时 accessUrl + 刷新票
     */
    @ApiEncryptIgnore // multipart 无法走 JSON 加解密；打包开启 ApiEncrypt 后必须跳过
    @PostMapping("/upload")
    public CommonResult<FileUploadRespVO> uploadFile(@Valid FileUploadReqVO uploadReqVO) throws Exception {
        MultipartFile file = uploadReqVO.getFile();
        byte[] content = FileUtils.readBytes(file.getInputStream());
        return success(fileService.createFileOfUploadResp(content, file.getOriginalFilename(),
                uploadReqVO.getDirectory(), file.getContentType()));
    }

    /**
     * 获取文件预签名地址（上传 PUT）
     *
     * @param name      文件名称
     * @param directory 文件目录
     * @return 预签名 PUT 与读访问信息
     */
    @GetMapping("/presigned-url")
    public CommonResult<FilePresignedUrlRespVO> getFilePresignedUrl(
            @RequestParam("name") String name,
            @RequestParam(value = "directory", required = false) String directory) {
        return success(fileService.presignPutUrl(name, directory));
    }

    /**
     * 按 HMAC 票刷新读签名，禁止裸 path
     *
     * @param reqVO 刷新票列表
     * @return 换签结果（非法票静默跳过）
     */
    @PostMapping("/refresh-access")
    public CommonResult<List<FileAccessRespVO>> refreshAccess(
            @Valid @RequestBody FileRefreshAccessReqVO reqVO) {
        return success(fileAccessService.refresh(reqVO.getTickets()));
    }

    /**
     * 按稳定 url 批量现签（富文本冷加载）；仅 infra_file 已登记对象
     *
     * @param reqVO 稳定 url 列表
     * @return 现签结果（未登记静默跳过）
     */
    @PostMapping("/fill-access")
    public CommonResult<List<FileAccessRespVO>> fillAccess(
            @Valid @RequestBody FileFillAccessReqVO reqVO) {
        return success(fileAccessService.fillRegisteredAll(reqVO.getUrls()));
    }

    /**
     * 创建文件（客户端直传后记账）
     *
     * @param createReqVO 文件创建请求参数
     * @return 文件编号
     */
    @PostMapping("/create")
    public CommonResult<Long> createFile(@Valid @RequestBody FileCreateReqVO createReqVO) {
        return success(fileService.createFile(createReqVO));
    }

    /**
     * 删除文件
     *
     * @param id 文件编号
     * @return 是否删除成功
     */
    @DeleteMapping("/delete")
    @PreAuthorize("@ss.hasPermission('infra:file:delete')")
    public CommonResult<Boolean> deleteFile(@RequestParam("id") Long id) throws Exception {
        fileService.deleteFile(id);
        return success(true);
    }

    /**
     * 批量删除文件
     *
     * @param ids 文件编号列表
     * @return 是否删除成功
     */
    @DeleteMapping("/delete-list")
    @PreAuthorize("@ss.hasPermission('infra:file:delete')")
    public CommonResult<Boolean> deleteFileList(@RequestParam("ids") List<Long> ids) throws Exception {
        fileService.deleteFileList(ids);
        return success(true);
    }

    /**
     * 下载文件（仅 Local/FTP/SFTP 或公开桶；S3 私有禁止匿名代理）
     * <p>
     * 图片支持 ?thumb=400 / 1080：返回对应档位缩略图；首次请求懒生成并写回 OSS，后续直接命中（不可变长缓存）。
     *
     * @param configId 配置编号
     * @param thumb    缩略图档位宽度（400 或 1080）
     */
    @GetMapping("/{configId}/get/**")
    @PermitAll
    @TenantIgnore
    public void getFileContent(HttpServletRequest request,
                               HttpServletResponse response,
                               @PathVariable("configId") Long configId,
                               @RequestParam(value = "thumb", required = false) Integer thumb) throws Exception {
        fileService.validateAnonymousGetAllowed(configId);
        String path = CharSequenceUtils.subAfter(request.getRequestURI(), "/get/", false);
        if (StringUtils.isBlank(path)) {
            throw new IllegalArgumentException("结尾的 path 路径必须传递");
        }
        path = URLDecoder.decode(path, StandardCharsets.UTF_8);

        ThumbSize thumbSize = ThumbSize.fromWidth(thumb);
        boolean asThumb = thumbSize != null && ThumbPathUtils.isImagePath(path);
        byte[] content;
        boolean thumbHit = false;
        if (asThumb) {
            content = imageThumbService.getOrCreateThumbBytes(configId, path, thumbSize);
            if (content != null) {
                thumbHit = true;
            } else {
                // 非图片已在 asThumb 排除；生成失败时回退原图，且不加 immutable
                content = fileService.getFileContent(configId, path);
            }
        } else {
            content = fileService.getFileContent(configId, path);
        }
        if (content == null) {
            log.warn("[getFileContent][configId({}) path({}) 文件不存在]", configId, path);
            response.setStatus(HttpStatus.NOT_FOUND.value());
            return;
        }
        if (thumbHit) {
            // 仅真实缩略图内容不可变，允许长缓存
            response.setHeader("Cache-Control", "public, max-age=31536000, immutable");
        }
        writeAttachment(response, path, content);
    }

    /**
     * 获得文件分页（url 保持稳定地址，accessUrl 用于展示）
     *
     * @param pageVO 文件分页查询请求参数
     * @return 文件分页结果
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('infra:file:query')")
    public CommonResult<PageResult<FileRespVO>> getFilePage(@Valid FilePageReqVO pageVO) {
        PageResult<FileDO> pageResult = fileService.getFilePage(pageVO);
        PageResult<FileRespVO> voPage = PageResultUtils.toBean(pageResult, FileRespVO.class);
        for (FileRespVO vo : voPage.getList()) {
            FileAccessRespVO access = fileAccessService.fill(vo.getUrl());
            if (access == null) {
                continue;
            }
            vo.setAccessUrl(access.getAccessUrl());
            vo.setThumbUrl(access.getThumbUrl());
            vo.setThumbAccessUrl(access.getThumbAccessUrl());
            vo.setAccessTicket(access.getAccessTicket());
            vo.setExpireAt(access.getExpireAt());
        }
        return success(voPage);
    }

}
