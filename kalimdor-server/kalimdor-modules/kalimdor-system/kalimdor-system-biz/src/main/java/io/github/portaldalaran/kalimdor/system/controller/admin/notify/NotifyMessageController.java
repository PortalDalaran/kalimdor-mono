package io.github.portaldalaran.kalimdor.system.controller.admin.notify;

import io.github.portaldalaran.kalimdor.framework.core.enums.UserTypeEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.notify.vo.message.NotifyMessageMyPageReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.notify.vo.message.NotifyMessagePageReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.notify.vo.message.NotifyMessageRespVO;
import io.github.portaldalaran.kalimdor.system.convert.notify.NotifyMessageConvert;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.notify.NotifyMessageDO;
import io.github.portaldalaran.kalimdor.system.service.notify.NotifyMessageService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static io.github.portaldalaran.kalimdor.framework.core.helper.AuthenticationHolder.getLoginUserId;
import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;

/**
 * 管理后台-我的站内信
 *
 * @author aohee@163.com
 */
@RestController
@RequestMapping("/system/notify-message")
@Validated
public class NotifyMessageController {

    @Resource
    private NotifyMessageService notifyMessageService;

    /**
     * 获得站内信
     *
     * @param id 编号
     * @return 站内信
     * @apiNote 必填
     */
    @GetMapping("/get")
    @PreAuthorize("@ss.hasPermission('system:notify-message:query')")
    public CommonResult<NotifyMessageRespVO> getNotifyMessage(@RequestParam("id") Long id) {
        NotifyMessageDO message = notifyMessageService.getNotifyMessage(id);
        NotifyMessageRespVO respVO = NotifyMessageConvert.INSTANCE.convertResp(message);
        return success(respVO);
    }

    /**
     * 获得站内信分页
     *
     * @param pageVO 分页查询
     * @return 站内信分页
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasAnyPermissions('system:notify-message:query','common:query')")
    public CommonResult<PageResult<NotifyMessageRespVO>> getNotifyMessagePage(@Valid NotifyMessagePageReqVO pageVO) {
        PageResult<NotifyMessageDO> pageResult = notifyMessageService.getNotifyMessagePage(pageVO);
        PageResult<NotifyMessageRespVO> result = NotifyMessageConvert.INSTANCE.convertPage(pageResult);
        return success(result);
    }

    /**
     * 获得我的站内信分页
     *
     * @param pageVO 分页查询
     * @return 站内信分页
     */
    @GetMapping("/my-page")
    @PreAuthorize("@ss.hasAnyPermissions('system:notify-message:query','common:query')")
    public CommonResult<PageResult<NotifyMessageRespVO>> getMyMyNotifyMessagePage(@Valid NotifyMessageMyPageReqVO pageVO) {
        PageResult<NotifyMessageDO> pageResult = notifyMessageService.getMyMyNotifyMessagePage(pageVO,
                getLoginUserId(), UserTypeEnum.ADMIN.getCode());
        PageResult<NotifyMessageRespVO> result = NotifyMessageConvert.INSTANCE.convertPage(pageResult);
        return success(result);
    }

    /**
     * 标记站内信为已读
     *
     * @param ids 编号列表
     * @return 是否成功
     * @apiNote 必填
     */
    @PutMapping("/update-read")
    @PreAuthorize("@ss.hasAnyPermissions('common:update')")
    public CommonResult<Boolean> updateNotifyMessageRead(@RequestParam("ids") List<Long> ids) {
        notifyMessageService.updateNotifyMessageRead(ids, getLoginUserId(), UserTypeEnum.ADMIN.getCode());
        return success(Boolean.TRUE);
    }

    /**
     * 标记所有站内信为已读
     *
     * @return 是否成功
     */
    @PutMapping("/update-all-read")
    @PreAuthorize("@ss.hasAnyPermissions('common:update')")
    public CommonResult<Boolean> updateAllNotifyMessageRead() {
        notifyMessageService.updateAllNotifyMessageRead(getLoginUserId(), UserTypeEnum.ADMIN.getCode());
        return success(Boolean.TRUE);
    }

    /**
     * 获取当前用户的最新站内信列表
     *
     * @param size 获取数量
     * @return 站内信列表
     * @apiNote 默认10条
     */
    @GetMapping("/get-unread-list")
    @PreAuthorize("@ss.hasAnyPermissions('system:notify-message:query','common:query')")
    public CommonResult<List<NotifyMessageRespVO>> getUnreadNotifyMessageList(
            @RequestParam(name = "size", defaultValue = "10") Integer size) {
        List<NotifyMessageDO> list = notifyMessageService.getUnreadNotifyMessageList(
                getLoginUserId(), UserTypeEnum.ADMIN.getCode(), size);
        List<NotifyMessageRespVO> result = NotifyMessageConvert.INSTANCE.convertListResp(list);
        return success(result);
    }

    /**
     * 获得当前用户的未读站内信数量
     *
     * @return 未读数量
     */
    @GetMapping("/get-unread-count")
    @PreAuthorize("@ss.hasAnyPermissions('system:notify-message:query','common:query')")
    public CommonResult<Long> getUnreadNotifyMessageCount() {
        return success(notifyMessageService.getUnreadNotifyMessageCount(
                getLoginUserId(), UserTypeEnum.ADMIN.getCode()));
    }
}
