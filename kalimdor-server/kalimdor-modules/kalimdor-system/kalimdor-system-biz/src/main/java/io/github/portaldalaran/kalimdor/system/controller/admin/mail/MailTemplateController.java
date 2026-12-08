package io.github.portaldalaran.kalimdor.system.controller.admin.mail;

import io.github.portaldalaran.kalimdor.framework.core.helper.AuthenticationHolder;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.mail.vo.template.*;
import io.github.portaldalaran.kalimdor.system.convert.mail.MailTemplateConvert;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.mail.MailTemplateDO;
import io.github.portaldalaran.kalimdor.system.service.mail.MailSendService;
import io.github.portaldalaran.kalimdor.system.service.mail.MailTemplateService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;

/**
 * 管理后台 - 邮件模版
 */
@RestController
@RequestMapping("/system/mail-template")
public class MailTemplateController {

    @Resource
    private MailTemplateService mailTempleService;
    @Resource
    private MailSendService mailSendService;

    /**
     * 创建邮件模版
     */
    @PostMapping("/create")
    @PreAuthorize("@ss.hasPermission('system:mail-template:create')")
    public CommonResult<Long> createMailTemplate(@Valid @RequestBody MailTemplateSaveReqVO createReqVO) {
        return success(mailTempleService.createMailTemplate(createReqVO));
    }

    /**
     * 修改邮件模版
     */
    @PutMapping("/update")
    @PreAuthorize("@ss.hasPermission('system:mail-template:update')")
    public CommonResult<Boolean> updateMailTemplate(@Valid @RequestBody MailTemplateSaveReqVO updateReqVO) {
        mailTempleService.updateMailTemplate(updateReqVO);
        return success(true);
    }

    /**
     * 删除邮件模版
     *
     * @apiNote 必填：编号
     */
    @DeleteMapping("/delete")
    @PreAuthorize("@ss.hasPermission('system:mail-template:delete')")
    public CommonResult<Boolean> deleteMailTemplate(@RequestParam("id") Long id) {
        mailTempleService.deleteMailTemplate(id);
        return success(true);
    }

    /**
     * 获得邮件模版
     *
     * @apiNote 必填：编号
     */
    @GetMapping("/get")
    @PreAuthorize("@ss.hasPermission('system:mail-template:query')")
    public CommonResult<MailTemplateRespVO> getMailTemplate(@RequestParam("id") Long id) {
        MailTemplateDO template = mailTempleService.getMailTemplate(id);
        MailTemplateRespVO respVO = MailTemplateConvert.INSTANCE.convertResp(template);
        return success(respVO);
    }

    /**
     * 获得邮件模版分页
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('system:mail-template:query')")
    public CommonResult<PageResult<MailTemplateRespVO>> getMailTemplatePage(@Valid MailTemplatePageReqVO pageReqVO) {
        PageResult<MailTemplateDO> pageResult = mailTempleService.getMailTemplatePage(pageReqVO);
        PageResult<MailTemplateRespVO> result = MailTemplateConvert.INSTANCE.convertPage(pageResult);
        return success(result);
    }

    /**
     * 获得邮件模版精简列表
     */
    @GetMapping({"/list-all-simple", "simple-list"})
    @PreAuthorize("@ss.hasAnyPermissions('system:mail-template:query','common:query')")
    public CommonResult<List<MailTemplateSimpleRespVO>> getSimpleTemplateList() {
        List<MailTemplateDO> list = mailTempleService.getMailTemplateList();
        List<MailTemplateSimpleRespVO> result = MailTemplateConvert.INSTANCE.convertListSimpleResp(list);
        return success(result);
    }

    /**
     * 发送短信
     */
    @PostMapping("/send-mail")
    @PreAuthorize("@ss.hasPermission('system:mail-template:send-mail')")
    public CommonResult<Long> sendMail(@Valid @RequestBody MailTemplateSendReqVO sendReqVO) {
        return success(mailSendService.sendSingleMailToAdmin(AuthenticationHolder.getLoginUserId(),
                sendReqVO.getToMails(), sendReqVO.getCcMails(), sendReqVO.getBccMails(),
                sendReqVO.getTemplateCode(), sendReqVO.getTemplateParams()));
    }
}
