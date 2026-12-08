package io.github.portaldalaran.kalimdor.system.controller.admin.mail;

import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.mail.vo.log.MailLogPageReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.mail.vo.log.MailLogRespVO;
import io.github.portaldalaran.kalimdor.system.convert.mail.MailLogConvert;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.mail.MailLogDO;
import io.github.portaldalaran.kalimdor.system.service.mail.MailLogService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;

/**
 * 管理后台 - 邮件日志
 */
@RestController
@RequestMapping("/system/mail-log")
public class MailLogController {

    @Resource
    private MailLogService mailLogService;

    /**
     * 获得邮箱日志分页
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('system:mail-log:query')")
    public CommonResult<PageResult<MailLogRespVO>> getMailLogPage(@Valid MailLogPageReqVO pageVO) {
        PageResult<MailLogDO> pageResult = mailLogService.getMailLogPage(pageVO);
        PageResult<MailLogRespVO> result = MailLogConvert.INSTANCE.convertPage(pageResult);
        return success(result);
    }

    /**
     * 获得邮箱日志
     *
     * @apiNote 必填：编号
     */
    @GetMapping("/get")
    @PreAuthorize("@ss.hasPermission('system:mail-log:query')")
    public CommonResult<MailLogRespVO> getMailTemplate(@RequestParam("id") Long id) {
        MailLogDO log = mailLogService.getMailLog(id);
        MailLogRespVO result = MailLogConvert.INSTANCE.convertResp(log);
        return success(result);
    }
}
