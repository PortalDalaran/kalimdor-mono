package io.github.portaldalaran.kalimdor.infra.controller.miniapp;

import io.github.portaldalaran.kalimdor.framework.commons.file.FileUtils;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.web.encrypt.core.annotation.ApiEncryptIgnore;
import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file.FileAccessRespVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file.FileCreateReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file.FileFillAccessReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file.FilePresignedUrlRespVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file.FileRefreshAccessReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file.FileUploadRespVO;
import io.github.portaldalaran.kalimdor.infra.controller.miniapp.vo.MiniappFileUploadReqVO;
import io.github.portaldalaran.kalimdor.infra.service.file.FileAccessService;
import io.github.portaldalaran.kalimdor.infra.service.file.FileService;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;

/**
 * 小程序 - 文件存储 Controller
 *
 * @author aohee@163.com
 */
@RestController
@RequestMapping("/infra/file")
@Validated
@Slf4j
public class MiniappFileController {

    @Resource
    private FileService fileService;

    @Resource
    private FileAccessService fileAccessService;

    /**
     * 上传文件
     *
     * @param uploadReqVO 上传文件请求参数
     * @return 稳定 url + 临时 accessUrl + 刷新票
     */
    @ApiEncryptIgnore // multipart 无法走 JSON 加解密
    @PostMapping("/upload")
    @PermitAll
    public CommonResult<FileUploadRespVO> uploadFile(MiniappFileUploadReqVO uploadReqVO) throws Exception {
        MultipartFile file = uploadReqVO.getFile();
        byte[] content = FileUtils.readBytes(file.getInputStream());
        return success(fileService.createFileOfUploadResp(content, file.getOriginalFilename(),
                uploadReqVO.getDirectory(), file.getContentType()));
    }

    /**
     * 获取文件预签名地址（上传）
     *
     * @param name      文件名称
     * @param directory 文件目录
     * @return 文件预签名地址
     */
    @GetMapping("/presigned-url")
    public CommonResult<FilePresignedUrlRespVO> getFilePresignedUrl(
            @RequestParam("name") String name,
            @RequestParam(value = "directory", required = false) String directory) {
        return success(fileService.presignPutUrl(name, directory));
    }

    /**
     * 按 HMAC 票刷新读签名（须登录）
     *
     * @param reqVO 刷新票列表
     * @return 换签结果
     */
    @PostMapping("/refresh-access")
    public CommonResult<List<FileAccessRespVO>> refreshAccess(
            @Valid @RequestBody FileRefreshAccessReqVO reqVO) {
        return success(fileAccessService.refresh(reqVO.getTickets()));
    }

    /**
     * 按稳定 url 批量现签（须登录；公开列表/详情请走业务接口现签）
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
     * 创建文件
     *
     * @param createReqVO 创建文件请求参数
     * @return 文件编号
     */
    @PostMapping("/create")
    @PermitAll
    public CommonResult<Long> createFile(@Valid @RequestBody FileCreateReqVO createReqVO) {
        return success(fileService.createFile(createReqVO));
    }

}
