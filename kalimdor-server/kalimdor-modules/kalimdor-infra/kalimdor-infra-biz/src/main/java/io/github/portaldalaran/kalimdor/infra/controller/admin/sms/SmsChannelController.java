package io.github.portaldalaran.kalimdor.infra.controller.admin.sms;

import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.infra.controller.admin.sms.vo.channel.SmsChannelPageReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.sms.vo.channel.SmsChannelRespVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.sms.vo.channel.SmsChannelSaveReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.sms.vo.channel.SmsChannelSimpleRespVO;
import io.github.portaldalaran.kalimdor.infra.convert.sms.SmsChannelConvert;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.sms.SmsChannelDO;
import io.github.portaldalaran.kalimdor.infra.service.sms.SmsChannelService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.List;

import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;

/**
 * 管理后台 - 短信渠道
 */
@RestController
@RequestMapping("infra/sms-channel")
public class SmsChannelController {

    @Resource
    private SmsChannelService smsChannelService;

    /**
     * 创建短信渠道
     */
    @PostMapping("/create")
    @PreAuthorize("@ss.hasPermission('infra:sms-channel:create')")
    public CommonResult<Long> createSmsChannel(@Valid @RequestBody SmsChannelSaveReqVO createReqVO) {
        return success(smsChannelService.createSmsChannel(createReqVO));
    }

    /**
     * 更新短信渠道
     */
    @PutMapping("/update")
    @PreAuthorize("@ss.hasPermission('infra:sms-channel:update')")
    public CommonResult<Boolean> updateSmsChannel(@Valid @RequestBody SmsChannelSaveReqVO updateReqVO) {
        smsChannelService.updateSmsChannel(updateReqVO);
        return success(true);
    }

    /**
     * 删除短信渠道
     *
     * @param id 编号
     * @apiNote 必填
     */
    @DeleteMapping("/delete")
    @PreAuthorize("@ss.hasPermission('infra:sms-channel:delete')")
    public CommonResult<Boolean> deleteSmsChannel(@RequestParam("id") Long id) {
        smsChannelService.deleteSmsChannel(id);
        return success(true);
    }

    /**
     * 批量删除短信渠道
     *
     * @param ids 编号列表
     * @return
     */
    @DeleteMapping("/delete-list")
    @PreAuthorize("@ss.hasPermission('infra:sms-channel:delete')")
    public CommonResult<Boolean> deleteSmsChannelList(@RequestParam("ids") List<Long> ids) {
        smsChannelService.deleteSmsChannelList(ids);
        return success(true);
    }

    /**
     * 获得短信渠道
     *
     * @param id 编号
     * @apiNote 必填
     */
    @GetMapping("/get")
    @PreAuthorize("@ss.hasPermission('infra:sms-channel:query')")
    public CommonResult<SmsChannelRespVO> getSmsChannel(@RequestParam("id") Long id) {
        SmsChannelDO channel = smsChannelService.getSmsChannel(id);
        SmsChannelRespVO respVO = SmsChannelConvert.INSTANCE.convertRespVO(channel);
        return success(respVO);
    }

    /**
     * 获得短信渠道分页
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('infra:sms-channel:query')")
    public CommonResult<PageResult<SmsChannelRespVO>> getSmsChannelPage(@Valid SmsChannelPageReqVO pageVO) {
        PageResult<SmsChannelDO> pageResult = smsChannelService.getSmsChannelPage(pageVO);
        PageResult<SmsChannelRespVO> result = SmsChannelConvert.INSTANCE.convertPage(pageResult);
        return success(result);
    }

    /**
     * 获得短信渠道精简列表
     *
     * @apiNote 包含被禁用的短信渠道
     */
    @GetMapping({"/list-all-simple", "/simple-list"})
    @PreAuthorize("@ss.hasAnyPermissions('infra:sms-channel:query', 'common:query')")
    public CommonResult<List<SmsChannelSimpleRespVO>> getSimpleSmsChannelList() {
        List<SmsChannelDO> list = smsChannelService.getSmsChannelList();
        list.sort(Comparator.comparing(SmsChannelDO::getId));
        List<SmsChannelSimpleRespVO> result = SmsChannelConvert.INSTANCE.convertListSimpleRespVO(list);
        return success(result);
    }
}
