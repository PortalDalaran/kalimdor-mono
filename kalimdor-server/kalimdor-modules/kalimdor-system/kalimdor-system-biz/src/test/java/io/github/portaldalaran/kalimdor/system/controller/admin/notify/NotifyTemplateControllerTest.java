package io.github.portaldalaran.kalimdor.system.controller.admin.notify;

import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.enums.UserTypeEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.notify.vo.template.NotifyTemplatePageReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.notify.vo.template.NotifyTemplateSaveReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.notify.vo.template.NotifyTemplateSendReqVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.notify.NotifyTemplateDO;
import io.github.portaldalaran.kalimdor.system.service.notify.NotifySendService;
import io.github.portaldalaran.kalimdor.system.service.notify.NotifyTemplateService;
import io.github.portaldalaran.kalimdor.system.support.MockMvcTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link NotifyTemplateController} 切片：校验、批量删除，以及按用户类型选择发送目标。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class NotifyTemplateControllerTest extends MockMvcTestSupport {

    @Mock
    private NotifyTemplateService notifyTemplateService;

    @Mock
    private NotifySendService notifySendService;

    @InjectMocks
    private NotifyTemplateController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static NotifyTemplateSaveReqVO saveReq() {
        NotifyTemplateSaveReqVO req = new NotifyTemplateSaveReqVO();
        req.setName("待办提醒");
        req.setCode("todo");
        req.setType(1);
        req.setNickname("系统");
        req.setContent("您有新的待办");
        req.setStatus(CommonStatusEnum.ENABLE.getCode());
        return req;
    }

    private static NotifyTemplateSendReqVO sendReq(Integer userType) {
        NotifyTemplateSendReqVO req = new NotifyTemplateSendReqVO();
        req.setUserId(5L);
        req.setUserType(userType);
        req.setTemplateCode("todo");
        return req;
    }

    private static NotifyTemplateDO template() {
        NotifyTemplateDO template = new NotifyTemplateDO();
        template.setId(4L);
        template.setName("待办提醒");
        return template;
    }

    @Test
    @DisplayName("创建站内信模板返回编号")
    void create() throws Exception {
        when(notifyTemplateService.createNotifyTemplate(any())).thenReturn(4L);

        mockMvc.perform(post("/system/notify-template/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(saveReq())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(4));
    }

    @Test
    @DisplayName("名称为空时返回 400，且不调用服务")
    void blankName() throws Exception {
        NotifyTemplateSaveReqVO req = saveReq();
        req.setName("");

        mockMvc.perform(post("/system/notify-template/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verify(notifyTemplateService, never()).createNotifyTemplate(any());
    }

    @Test
    @DisplayName("状态不在枚举内时返回 400")
    void illegalStatus() throws Exception {
        NotifyTemplateSaveReqVO req = saveReq();
        req.setStatus(9);

        mockMvc.perform(post("/system/notify-template/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @DisplayName("分页返回模板名")
    void page() throws Exception {
        when(notifyTemplateService.getNotifyTemplatePage(any(NotifyTemplatePageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(template()), 1L));

        mockMvc.perform(get("/system/notify-template/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list[0].name").value("待办提醒"));
    }

    @Test
    @DisplayName("批量删除把编号列表交给服务")
    void removeList() throws Exception {
        mockMvc.perform(delete("/system/notify-template/delete-list").param("ids", "1", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(notifyTemplateService).deleteNotifyTemplateList(eq(List.of(1L, 2L)));
    }

    @Test
    @DisplayName("发给管理员走管理端发送")
    void sendToAdmin() throws Exception {
        when(notifySendService.sendSingleNotifyToAdmin(eq(5L), eq("todo"), isNull())).thenReturn(20L);

        mockMvc.perform(post("/system/notify-template/send-notify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(sendReq(UserTypeEnum.ADMIN.getCode()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(20));

        verify(notifySendService, never()).sendSingleNotifyToMember(any(), any(), any());
    }

    @Test
    @DisplayName("发给会员走会员端发送")
    void sendToMember() throws Exception {
        when(notifySendService.sendSingleNotifyToMember(eq(5L), eq("todo"), isNull())).thenReturn(21L);

        mockMvc.perform(post("/system/notify-template/send-notify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(sendReq(UserTypeEnum.MEMBER.getCode()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(21));

        verify(notifySendService, never()).sendSingleNotifyToAdmin(any(), any(), any());
    }
}
