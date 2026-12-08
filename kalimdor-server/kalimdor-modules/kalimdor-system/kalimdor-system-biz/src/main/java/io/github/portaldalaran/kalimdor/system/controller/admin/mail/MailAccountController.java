package io.github.portaldalaran.kalimdor.system.controller.admin.mail;


import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.mail.vo.account.MailAccountPageReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.mail.vo.account.MailAccountRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.mail.vo.account.MailAccountSaveReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.mail.vo.account.MailAccountSimpleRespVO;
import io.github.portaldalaran.kalimdor.system.convert.mail.MailAccountConvert;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.mail.MailAccountDO;
import io.github.portaldalaran.kalimdor.system.service.mail.MailAccountService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;

/**
 * 管理后台 - 邮箱账号
 */
@RestController
@RequestMapping("/system/mail-account")
public class MailAccountController {

    @Resource
    private MailAccountService mailAccountService;

    /**
     * 创建邮箱账号
     */
    @PostMapping("/create")
    @PreAuthorize("@ss.hasPermission('system:mail-account:create')")
    public CommonResult<Long> createMailAccount(@Valid @RequestBody MailAccountSaveReqVO createReqVO) {
        return success(mailAccountService.createMailAccount(createReqVO));
    }

    /**
     * 修改邮箱账号
     */
    @PutMapping("/update")
    @PreAuthorize("@ss.hasPermission('system:mail-account:update')")
    public CommonResult<Boolean> updateMailAccount(@Valid @RequestBody MailAccountSaveReqVO updateReqVO) {
        mailAccountService.updateMailAccount(updateReqVO);
        return success(true);
    }

    /**
     * 删除邮箱账号
     *
     * @apiNote 必填：编号
     */
    @DeleteMapping("/delete")
    @PreAuthorize("@ss.hasPermission('system:mail-account:delete')")
    public CommonResult<Boolean> deleteMailAccount(@RequestParam Long id) {
        mailAccountService.deleteMailAccount(id);
        return success(true);
    }

    /**
     * 获得邮箱账号
     *
     * @apiNote 必填：编号
     */
    @GetMapping("/get")
    @PreAuthorize("@ss.hasPermission('system:mail-account:query')")
    public CommonResult<MailAccountRespVO> getMailAccount(@RequestParam("id") Long id) {
        MailAccountDO account = mailAccountService.getMailAccount(id);
        MailAccountRespVO respVO = MailAccountConvert.INSTANCE.convertResp(account);
        return success(respVO);
    }

    /**
     * 获得邮箱账号分页
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('system:mail-account:query')")
    public CommonResult<PageResult<MailAccountRespVO>> getMailAccountPage(@Valid MailAccountPageReqVO pageReqVO) {
        PageResult<MailAccountDO> pageResult = mailAccountService.getMailAccountPage(pageReqVO);
        PageResult<MailAccountRespVO> result = MailAccountConvert.INSTANCE.convertPage(pageResult);
        return success(result);
    }

    /**
     * 获得邮箱账号精简列表
     */
    @GetMapping({"/list-all-simple", "simple-list"})
    @PreAuthorize("@ss.hasAnyPermissions('system:mail-account:query','common:query')")
    public CommonResult<List<MailAccountSimpleRespVO>> getSimpleMailAccountList() {
        List<MailAccountDO> list = mailAccountService.getMailAccountList();
        List<MailAccountSimpleRespVO> result = MailAccountConvert.INSTANCE.convertListSimpleResp(list);
        return success(result);
    }
}
