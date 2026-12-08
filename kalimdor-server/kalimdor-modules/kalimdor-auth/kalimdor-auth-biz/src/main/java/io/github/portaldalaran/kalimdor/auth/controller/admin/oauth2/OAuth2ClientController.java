package io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2;

import io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.client.OAuth2ClientPageReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.client.OAuth2ClientRespVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.client.OAuth2ClientSaveReqVO;
import io.github.portaldalaran.kalimdor.auth.convert.oauth2.OAuth2ClientConvert;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.oauth2.OAuth2ClientDO;
import io.github.portaldalaran.kalimdor.auth.service.oauth2.OAuth2ClientService;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;

/**
 * 管理后台 - OAuth2 客户端
 */
@RestController
@RequestMapping("/auth/oauth2-client")
@Validated
public class OAuth2ClientController {

    @Resource
    private OAuth2ClientService oAuth2ClientService;

    /**
     * 创建OAuth2客户端
     */
    @PostMapping("/create")
    @PreAuthorize("@ss.hasPermission('auth:oauth2-client:create')")
    public CommonResult<Long> createOAuth2Client(@Valid @RequestBody OAuth2ClientSaveReqVO createReqVO) {
        return success(oAuth2ClientService.createOAuth2Client(createReqVO));
    }

    /**
     * 更新OAuth2客户端
     */
    @PutMapping("/update")
    @PreAuthorize("@ss.hasPermission('auth:oauth2-client:update')")
    public CommonResult<Boolean> updateOAuth2Client(@Valid @RequestBody OAuth2ClientSaveReqVO updateReqVO) {
        oAuth2ClientService.updateOAuth2Client(updateReqVO);
        return success(true);
    }

    /**
     * 删除OAuth2客户端
     *
     * @param id 编号
     * @apiNote 必填
     */
    @DeleteMapping("/delete")
    @PreAuthorize("@ss.hasPermission('auth:oauth2-client:delete')")
    public CommonResult<Boolean> deleteOAuth2Client(@RequestParam("id") Long id) {
        oAuth2ClientService.deleteOAuth2Client(id);
        return success(true);
    }

    /**
     * 获得OAuth2客户端
     *
     * @param id 编号
     * @apiNote 必填
     */
    @GetMapping("/get")
    @PreAuthorize("@ss.hasPermission('auth:oauth2-client:query')")
    public CommonResult<OAuth2ClientRespVO> getOAuth2Client(@RequestParam("id") Long id) {
        OAuth2ClientDO client = oAuth2ClientService.getOAuth2Client(id);
        OAuth2ClientRespVO respVO = OAuth2ClientConvert.INSTANCE.convertResp(client);
        return success(respVO);
    }

    /**
     * 获得OAuth2客户端分页
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('auth:oauth2-client:query')")
    public CommonResult<PageResult<OAuth2ClientRespVO>> getOAuth2ClientPage(@Valid OAuth2ClientPageReqVO pageVO) {
        PageResult<OAuth2ClientDO> pageResult = oAuth2ClientService.getOAuth2ClientPage(pageVO);
        PageResult<OAuth2ClientRespVO> result = OAuth2ClientConvert.INSTANCE.convertPage(pageResult);
        return success(result);
    }

}