package io.github.portaldalaran.kalimdor.system.controller.admin.notify;

import io.github.portaldalaran.kalimdor.framework.core.enums.UserTypeEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.notify.vo.message.NotifyMessageMyPageReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.notify.vo.message.NotifyMessagePageReqVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.notify.NotifyMessageDO;
import io.github.portaldalaran.kalimdor.system.service.notify.NotifyMessageService;
import io.github.portaldalaran.kalimdor.system.support.MockMvcTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link NotifyMessageController} 切片。standalone 没有登录用户，我的站内信接口把用户编号传成 null。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class NotifyMessageControllerTest extends MockMvcTestSupport {

    @Mock
    private NotifyMessageService notifyMessageService;

    @InjectMocks
    private NotifyMessageController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static NotifyMessageDO message() {
        NotifyMessageDO message = new NotifyMessageDO();
        message.setId(6L);
        message.setTemplateContent("您有新的待办");
        return message;
    }

    @Test
    @DisplayName("按编号查询返回内容")
    void getById() throws Exception {
        when(notifyMessageService.getNotifyMessage(6L)).thenReturn(message());

        mockMvc.perform(get("/system/notify-message/get").param("id", "6"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.templateContent").value("您有新的待办"));
    }

    @Test
    @DisplayName("管理端分页返回内容")
    void page() throws Exception {
        when(notifyMessageService.getNotifyMessagePage(any(NotifyMessagePageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(message()), 1L));

        mockMvc.perform(get("/system/notify-message/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list[0].templateContent").value("您有新的待办"));
    }

    @Test
    @DisplayName("我的分页把当前用户编号和类型交给服务")
    void myPageUsesLoginUser() throws Exception {
        when(notifyMessageService.getMyMyNotifyMessagePage(any(NotifyMessageMyPageReqVO.class), isNull(),
                eq(UserTypeEnum.ADMIN.getCode())))
                .thenReturn(new PageResult<>(List.of(message()), 1L));

        mockMvc.perform(get("/system/notify-message/my-page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1));

        verify(notifyMessageService).getMyMyNotifyMessagePage(any(NotifyMessageMyPageReqVO.class), isNull(),
                eq(UserTypeEnum.ADMIN.getCode()));
    }

    @Test
    @DisplayName("标记已读把编号和当前用户交给服务")
    void markRead() throws Exception {
        mockMvc.perform(put("/system/notify-message/update-read").param("ids", "1", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(notifyMessageService).updateNotifyMessageRead(eq(List.of(1L, 2L)), isNull(),
                eq(UserTypeEnum.ADMIN.getCode()));
    }

    @Test
    @DisplayName("未读数量默认按管理员类型统计")
    void unreadCount() throws Exception {
        when(notifyMessageService.getUnreadNotifyMessageCount(isNull(), eq(UserTypeEnum.ADMIN.getCode())))
                .thenReturn(4L);

        mockMvc.perform(get("/system/notify-message/get-unread-count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(4));
    }

    @Test
    @DisplayName("未读列表默认取 10 条")
    void unreadListDefaultSize() throws Exception {
        when(notifyMessageService.getUnreadNotifyMessageList(isNull(), eq(UserTypeEnum.ADMIN.getCode()), eq(10)))
                .thenReturn(List.of(message()));

        mockMvc.perform(get("/system/notify-message/get-unread-list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].templateContent").value("您有新的待办"));

        verify(notifyMessageService).getUnreadNotifyMessageList(isNull(), eq(UserTypeEnum.ADMIN.getCode()), eq(10));
    }
}
