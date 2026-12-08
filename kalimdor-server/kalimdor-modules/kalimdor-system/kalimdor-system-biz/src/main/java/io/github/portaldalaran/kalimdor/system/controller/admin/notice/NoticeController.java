package io.github.portaldalaran.kalimdor.system.controller.admin.notice;

import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.notice.vo.NoticePageReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.notice.vo.NoticeRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.notice.vo.NoticeSaveReqVO;
import io.github.portaldalaran.kalimdor.system.convert.notice.NoticeConvert;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.notice.NoticeDO;
import io.github.portaldalaran.kalimdor.system.service.notice.NoticeService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.Assert;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;

/**
 * 管理后台-通知公告
 *
 * @author aohee@163.com
 */
@RestController
@RequestMapping("/system/notice")
@Validated
public class NoticeController {

    @Resource
    private NoticeService noticeService;

//    @Resource
//    private WebSocketSenderApi webSocketSenderApi;

    /**
     * 创建通知公告
     *
     * @param createReqVO 创建信息
     * @return 通知公告编号
     */
    @PostMapping("/create")
    @PreAuthorize("@ss.hasPermission('system:notice:create')")
    public CommonResult<Long> createNotice(@Valid @RequestBody NoticeSaveReqVO createReqVO) {
        Long noticeId = noticeService.createNotice(createReqVO);
        return success(noticeId);
    }

    /**
     * 修改通知公告
     *
     * @param updateReqVO 更新信息
     * @return 是否成功
     */
    @PutMapping("/update")
    @PreAuthorize("@ss.hasPermission('system:notice:update')")
    public CommonResult<Boolean> updateNotice(@Valid @RequestBody NoticeSaveReqVO updateReqVO) {
        noticeService.updateNotice(updateReqVO);
        return success(true);
    }

    /**
     * 删除通知公告
     *
     * @param id 编号
     * @return 是否成功
     * @apiNote 必填
     */
    @DeleteMapping("/delete")
    @PreAuthorize("@ss.hasPermission('system:notice:delete')")
    public CommonResult<Boolean> deleteNotice(@RequestParam("id") Long id) {
        noticeService.deleteNotice(id);
        return success(true);
    }

    /**
     * 获取通知公告列表
     *
     * @param pageReqVO 分页查询
     * @return 通知公告分页列表
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('system:notice:query')")
    public CommonResult<PageResult<NoticeRespVO>> getNoticePage(@Validated NoticePageReqVO pageReqVO) {
        PageResult<NoticeDO> pageResult = noticeService.getNoticePage(pageReqVO);
        PageResult<NoticeRespVO> result = NoticeConvert.INSTANCE.convertPage(pageResult);
        return success(result);
    }

    /**
     * 获得通知公告
     *
     * @param id 编号
     * @return 通知公告
     * @apiNote 必填
     */
    @GetMapping("/get")
    @PreAuthorize("@ss.hasPermission('system:notice:query')")
    public CommonResult<NoticeRespVO> getNotice(@RequestParam("id") Long id) {
        NoticeDO notice = noticeService.getNotice(id);
        NoticeRespVO respVO = NoticeConvert.INSTANCE.convertResp(notice);
        return success(respVO);
    }

    /**
     * 推送通知公告
     *
     * @param id 编号
     * @return 是否成功
     * @apiNote 必填, 只发送给websocket连接在线的用户
     */
    @PostMapping("/push")
    @PreAuthorize("@ss.hasPermission('system:notice:update')")
    public CommonResult<Boolean> push(@RequestParam("id") Long id) {
        NoticeDO notice = noticeService.getNotice(id);
        Assert.notNull(notice, "公告不能为空");
        // 通过 websocket 推送给在线的用户
//        webSocketSenderApi.sendObject(UserTypeEnum.ADMIN.getCode(), "notice-push", notice);
        return success(true);
    }
}
