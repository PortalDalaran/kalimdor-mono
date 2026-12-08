package io.github.portaldalaran.kalimdor.auth.controller.admin.social;

import io.github.portaldalaran.kalimdor.auth.api.social.SocialClientApi;
import io.github.portaldalaran.kalimdor.auth.api.social.dto.SocialWxaSubscribeMessageSendReqDTO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.social.vo.client.SocialClientPageReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.social.vo.client.SocialClientRespVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.social.vo.client.SocialClientSaveReqVO;
import io.github.portaldalaran.kalimdor.auth.convert.social.SocialClientConvert;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.social.SocialClientDO;
import io.github.portaldalaran.kalimdor.auth.service.social.SocialClientService;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;

/**
 * 管理后台-社交客户端
 *
 * @author aohee@163.com
 */
@RestController
@RequestMapping("/auth/social-client")
@Validated
public class SocialClientController {

    @Resource
    private SocialClientService socialClientService;
    @Resource
    private SocialClientApi socialClientApi;

    /**
     * 创建社交客户端
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    @PostMapping("/create")
    @PreAuthorize("@ss.hasPermission('auth:social-client:create')")
    public CommonResult<Long> createSocialClient(@Valid @RequestBody SocialClientSaveReqVO createReqVO) {
        return success(socialClientService.createSocialClient(createReqVO));
    }

    /**
     * 更新社交客户端
     *
     * @param updateReqVO 更新信息
     * @return 是否成功
     */
    @PutMapping("/update")
    @PreAuthorize("@ss.hasPermission('auth:social-client:update')")
    public CommonResult<Boolean> updateSocialClient(@Valid @RequestBody SocialClientSaveReqVO updateReqVO) {
        socialClientService.updateSocialClient(updateReqVO);
        return success(true);
    }

    /**
     * 删除社交客户端
     *
     * @param id 编号
     * @return 是否成功
     * @apiNote 必填
     */
    @DeleteMapping("/delete")
    @PreAuthorize("@ss.hasPermission('auth:social-client:delete')")
    public CommonResult<Boolean> deleteSocialClient(@RequestParam("id") Long id) {
        socialClientService.deleteSocialClient(id);
        return success(true);
    }

    /**
     * 获得社交客户端
     *
     * @param id 编号
     * @return 社交客户端
     * @apiNote 必填
     */
    @GetMapping("/get")
    @PreAuthorize("@ss.hasPermission('auth:social-client:query')")
    public CommonResult<SocialClientRespVO> getSocialClient(@RequestParam("id") Long id) {
        SocialClientDO client = socialClientService.getSocialClient(id);
        SocialClientRespVO respVO = SocialClientConvert.INSTANCE.convertResp(client);
        return success(respVO);
    }

    /**
     * 获得社交客户端分页
     *
     * @param pageVO 分页查询
     * @return 社交客户端分页
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('auth:social-client:query')")
    public CommonResult<PageResult<SocialClientRespVO>> getSocialClientPage(@Valid SocialClientPageReqVO pageVO) {
        PageResult<SocialClientDO> pageResult = socialClientService.getSocialClientPage(pageVO);
        PageResult<SocialClientRespVO> result = SocialClientConvert.INSTANCE.convertPage(pageResult);
        return success(result);
    }

    /**
     * 发送订阅消息
     *
     * @param reqDTO 发送请求
     */
    @PostMapping("/send-subscribe-message")
    @PreAuthorize("@ss.hasPermission('auth:social-client:query')")
    public void sendSubscribeMessage(@RequestBody SocialWxaSubscribeMessageSendReqDTO reqDTO) {
        socialClientApi.sendWxaSubscribeMessage(reqDTO);
    }
}
