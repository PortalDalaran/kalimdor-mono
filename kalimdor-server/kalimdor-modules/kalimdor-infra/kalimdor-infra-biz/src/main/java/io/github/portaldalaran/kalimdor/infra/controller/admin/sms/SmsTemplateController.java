package io.github.portaldalaran.kalimdor.infra.controller.admin.sms;

import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.fio.excel.utils.ExcelUtils;
import io.github.portaldalaran.kalimdor.infra.controller.admin.sms.vo.template.SmsTemplatePageReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.sms.vo.template.SmsTemplateRespVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.sms.vo.template.SmsTemplateSaveReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.sms.vo.template.SmsTemplateSendReqVO;
import io.github.portaldalaran.kalimdor.infra.convert.sms.SmsTemplateConvert;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.sms.SmsTemplateDO;
import io.github.portaldalaran.kalimdor.infra.service.sms.SmsSendService;
import io.github.portaldalaran.kalimdor.infra.service.sms.SmsTemplateService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;

/**
 * @author aohee@163.com
 */
@RestController
@RequestMapping("/infra/sms-template")
public class SmsTemplateController {

    @Resource
    private SmsTemplateService smsTemplateService;
    @Resource
    private SmsSendService smsSendService;

    /**
     * 创建短信模板
     */
    @PostMapping("/create")
    @PreAuthorize("@ss.hasPermission('infra:sms-template:create')")
    public CommonResult<Long> createSmsTemplate(@Valid @RequestBody SmsTemplateSaveReqVO createReqVO) {
        return success(smsTemplateService.createSmsTemplate(createReqVO));
    }

    /**
     * 更新短信模板
     */
    @PutMapping("/update")
    @PreAuthorize("@ss.hasPermission('infra:sms-template:update')")
    public CommonResult<Boolean> updateSmsTemplate(@Valid @RequestBody SmsTemplateSaveReqVO updateReqVO) {
        smsTemplateService.updateSmsTemplate(updateReqVO);
        return success(true);
    }

    /**
     * 删除短信模板
     *
     * @param id 编号
     * @apiNote 必填
     */
    @DeleteMapping("/delete")
    @PreAuthorize("@ss.hasPermission('infra:sms-template:delete')")
    public CommonResult<Boolean> deleteSmsTemplate(@RequestParam("id") Long id) {
        smsTemplateService.deleteSmsTemplate(id);
        return success(true);
    }

    /**
     * 批量删除短信模板
     *
     * @param ids 编号数组
     * @return
     */
    @DeleteMapping("/delete-list")
    @PreAuthorize("@ss.hasPermission('infra:sms-template:delete')")
    public CommonResult<Boolean> deleteSmsTemplateList(@RequestParam("ids") List<Long> ids) {
        smsTemplateService.deleteSmsTemplateList(ids);
        return success(true);
    }

    /**
     * 获得短信模板
     *
     * @param id 编号
     * @apiNote 必填
     */
    @GetMapping("/get")
    @PreAuthorize("@ss.hasPermission('infra:sms-template:query')")
    public CommonResult<SmsTemplateRespVO> getSmsTemplate(@RequestParam("id") Long id) {
        SmsTemplateDO template = smsTemplateService.getSmsTemplate(id);
        SmsTemplateRespVO respVO = SmsTemplateConvert.INSTANCE.convertRespVO(template);
        return success(respVO);
    }

    /**
     * 获得短信模板分页
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('infra:sms-template:query')")
    public CommonResult<PageResult<SmsTemplateRespVO>> getSmsTemplatePage(@Valid SmsTemplatePageReqVO pageVO) {
        PageResult<SmsTemplateDO> pageResult = smsTemplateService.getSmsTemplatePage(pageVO);
        PageResult<SmsTemplateRespVO> result = SmsTemplateConvert.INSTANCE.convertPage(pageResult);
        return success(result);
    }

    /**
     * 导出短信模板Excel
     */
    @GetMapping("/export-excel")
    @PreAuthorize("@ss.hasPermission('infra:sms-template:export')")
    public void exportSmsTemplateExcel(@Valid SmsTemplatePageReqVO exportReqVO,
                                       HttpServletResponse response) throws IOException {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<SmsTemplateDO> list = smsTemplateService.getSmsTemplatePage(exportReqVO).getList();
        List<SmsTemplateRespVO> result = SmsTemplateConvert.INSTANCE.convertListRespVO(list);
        // 导出 Excel
        ExcelUtils.write(response, "短信模板.xls", "数据", SmsTemplateRespVO.class, result);
    }

    /**
     * 发送短信
     */
    @PostMapping("/send-sms")
    @PreAuthorize("@ss.hasPermission('infra:sms-template:send-sms')")
    public CommonResult<Long> sendSms(@Valid @RequestBody SmsTemplateSendReqVO sendReqVO) {
        return success(smsSendService.sendSingleSmsToAdmin(sendReqVO.getMobile(), null,
                sendReqVO.getTemplateCode(), sendReqVO.getTemplateParams()));
    }
}
