package io.github.portaldalaran.kalimdor.system.mcp.notify;

import io.github.portaldalaran.kalimdor.framework.core.enums.UserTypeEnum;
import io.github.portaldalaran.kalimdor.framework.core.helper.AuthenticationHolder;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.mcp.core.annotation.McpMapping;
import io.github.portaldalaran.kalimdor.framework.mcp.core.annotation.McpModule;
import io.github.portaldalaran.kalimdor.framework.mcp.core.annotation.McpParam;
import io.github.portaldalaran.kalimdor.framework.mcp.core.annotation.RiskLevel;
import io.github.portaldalaran.kalimdor.system.controller.admin.notify.vo.message.NotifyMessageMyPageReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.notify.vo.message.NotifyMessageRespVO;
import io.github.portaldalaran.kalimdor.system.convert.notify.NotifyMessageConvert;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.notify.NotifyMessageDO;
import io.github.portaldalaran.kalimdor.system.service.notify.NotifyMessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 系统模块对外暴露的 MCP 工具集（站内信子集）。
 * <p>
 * 提供"当前登录用户"的管理后台站内信的查询与已读标记能力，对接
 * {@code NotifyMessageController}。
 * <p>
 * <b>关于操作主体：</b>本工具集与 admin controller 行为完全对齐，统一使用
 * {@link AuthenticationHolder#getLoginUserId()} 取当前登录用户，并硬编码
 * {@link UserTypeEnum#ADMIN}（即仅操作"管理后台站内信"，不涉及 MEMBER / APP 等其它端）。
 * 因此 MCP 令牌必须能解析出一个真实管理员用户（{@code LoginUser.id} 对应
 * {@code system_users.id}）；若令牌的 {@code userId} 是 OAuth2 客户端 id 而非真实管理员 id，
 * 将查不到任何数据。
 *
 * @author kalimdor
 */
@Slf4j
@McpModule("system")
@RequiredArgsConstructor
public class NotifyMessageMcpAction {

    private final NotifyMessageService notifyMessageService;

    // ------------------------------------------------------------------
    // 查询类工具（SAFE）
    // ------------------------------------------------------------------

    /**
     * 分页查询当前登录用户的管理后台站内信，可按已读状态过滤。
     *
     * @return 站内信分页结果
     */
    @McpMapping(
            name = "system_notify_message_my_page",
            description = "分页查询当前登录用户（管理后台）的站内信，可按已读状态过滤。"
                    + "调用方不需要传 userId / userType，服务端会从 MCP 令牌中解析。",
            risk = RiskLevel.SAFE
    )
    @PreAuthorize("@ss.hasAnyPermissions('system:notify-message:query','common:query')")
    public PageResult<NotifyMessageRespVO> getMyNotifyMessagePage(
            @McpParam(description = "已读状态：true=已读, false=未读；不传返回全部", required = false) Boolean readStatus,
            @McpParam(description = "页码，从 1 开始；默认 1", required = false) Integer pageNo,
            @McpParam(description = "每页条数，1-100；默认 10", required = false) Integer pageSize
    ) {
        NotifyMessageMyPageReqVO reqVO = new NotifyMessageMyPageReqVO();
        reqVO.setReadStatus(readStatus);
        if (pageNo != null) {
            reqVO.setPageNo(pageNo);
        }
        if (pageSize != null) {
            reqVO.setPageSize(pageSize);
        }
        long loginUserId = AuthenticationHolder.getLoginUserId();
        PageResult<NotifyMessageDO> pageResult =
                notifyMessageService.getMyMyNotifyMessagePage(reqVO, loginUserId, UserTypeEnum.ADMIN.code());
        return NotifyMessageConvert.INSTANCE.convertPage(pageResult);
    }

    /**
     * 获取当前登录用户最新的未读站内信列表，常用于消息中心红点 / 通知铃铛下拉。
     *
     * @return 未读站内信列表（按创建时间倒序，截取前 {@code size} 条）
     */
    @McpMapping(
            name = "system_notify_message_unread_list",
            description = "获取当前登录用户最新的未读站内信列表（按创建时间倒序），默认取最近 10 条。"
                    + "调用方不需要传 userId / userType，服务端会从 MCP 令牌中解析。",
            risk = RiskLevel.SAFE
    )
    @PreAuthorize("@ss.hasAnyPermissions('system:notify-message:query','common:query')")
    public List<NotifyMessageRespVO> getUnreadNotifyMessageList(
            @McpParam(description = "获取数量，默认 10", required = false) Integer size
    ) {
        Integer effectiveSize = (size == null || size <= 0) ? 10 : size;
        long loginUserId = AuthenticationHolder.getLoginUserId();
        List<NotifyMessageDO> list = notifyMessageService.getUnreadNotifyMessageList(
                loginUserId, UserTypeEnum.ADMIN.code(), effectiveSize);
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        return NotifyMessageConvert.INSTANCE.convertListResp(list);
    }


    // ------------------------------------------------------------------
    // 写操作（PRIVILEGED）—— 标记已读
    // ------------------------------------------------------------------

    /**
     * 把指定 id 列表的站内信标记为已读。
     * <p>
     * 服务端按 {@code (当前登录用户, 管理员类型, id IN ids)} 三元组过滤，
     * 不会越权修改其它用户的消息。
     *
     * @return 实际更新条数
     */
    @McpMapping(
            name = "system_notify_message_read",
            description = "把当前登录用户名下指定 id 列表的站内信标记为已读，返回实际更新条数。"
                    + "服务端按 (当前登录用户, 管理员类型, id IN ids) 三元组过滤，不会越权修改其它用户的消息。"
                    + "调用方不需要传 userId / userType，服务端会从 MCP 令牌中解析。",
            risk = RiskLevel.PRIVILEGED
    )
    @PreAuthorize("@ss.hasAnyPermissions('common:update')")
    @Transactional(rollbackFor = Exception.class)
    public Integer updateNotifyMessageRead(
            @McpParam(description = "待标记为已读的站内信 id 数组，至少一个") Long[] ids
    ) {
        if (ids == null || ids.length == 0) {
            return 0;
        }
        long loginUserId = AuthenticationHolder.getLoginUserId();
        return notifyMessageService.updateNotifyMessageRead(Arrays.asList(ids), loginUserId, UserTypeEnum.ADMIN.code());
    }

    /**
     * 把当前登录用户名下所有未读站内信一键标记为已读。
     *
     * @return 实际更新条数
     */
    @McpMapping(
            name = "system_notify_message_read_all",
            description = "把当前登录用户名下的所有未读站内信一键标记为已读，返回实际更新条数。"
                    + "调用方不需要传任何参数，服务端会从 MCP 令牌中解析操作主体。",
            risk = RiskLevel.PRIVILEGED
    )
    @PreAuthorize("@ss.hasAnyPermissions('common:update')")
    @Transactional(rollbackFor = Exception.class)
    public Integer updateAllNotifyMessageRead() {
        long loginUserId = AuthenticationHolder.getLoginUserId();
        return notifyMessageService.updateAllNotifyMessageRead(loginUserId, UserTypeEnum.ADMIN.code());
    }
}
