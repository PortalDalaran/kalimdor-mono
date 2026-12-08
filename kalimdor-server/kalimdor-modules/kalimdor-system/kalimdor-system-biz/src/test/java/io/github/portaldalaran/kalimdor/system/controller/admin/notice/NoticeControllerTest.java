package io.github.portaldalaran.kalimdor.system.controller.admin.notice;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.notice.vo.NoticePageReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.notice.vo.NoticeSaveReqVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.notice.NoticeDO;
import io.github.portaldalaran.kalimdor.system.service.notice.NoticeService;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link NoticeController} 切片：创建校验，以及推送时公告不存在返回 500。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class NoticeControllerTest extends MockMvcTestSupport {

    @Mock
    private NoticeService noticeService;

    @InjectMocks
    private NoticeController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static NoticeSaveReqVO saveReq() {
        NoticeSaveReqVO req = new NoticeSaveReqVO();
        req.setTitle("停机通知");
        req.setType(1);
        req.setContent("今晚维护");
        return req;
    }

    private static NoticeDO notice(Long id, String title) {
        NoticeDO notice = new NoticeDO();
        notice.setId(id);
        notice.setTitle(title);
        notice.setType(1);
        notice.setContent("今晚维护");
        return notice;
    }

    @Test
    @DisplayName("创建公告返回编号")
    void create() throws Exception {
        when(noticeService.createNotice(any())).thenReturn(3L);

        mockMvc.perform(post("/system/notice/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(saveReq())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(3));
    }

    @Test
    @DisplayName("标题为空时返回 400，且不调用服务")
    void blankTitle() throws Exception {
        NoticeSaveReqVO req = saveReq();
        req.setTitle("");

        mockMvc.perform(post("/system/notice/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verify(noticeService, never()).createNotice(any());
    }

    @Test
    @DisplayName("分页返回标题")
    void page() throws Exception {
        when(noticeService.getNoticePage(any(NoticePageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(notice(3L, "停机通知")), 1L));

        mockMvc.perform(get("/system/notice/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].title").value("停机通知"));
    }

    @Test
    @DisplayName("按编号查询返回标题")
    void getById() throws Exception {
        when(noticeService.getNotice(3L)).thenReturn(notice(3L, "停机通知"));

        mockMvc.perform(get("/system/notice/get").param("id", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("停机通知"));
    }

    @Test
    @DisplayName("删除把编号交给服务")
    void remove() throws Exception {
        mockMvc.perform(delete("/system/notice/delete").param("id", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(noticeService).deleteNotice(3L);
    }

    @Test
    @DisplayName("推送已存在的公告返回 true")
    void pushExisting() throws Exception {
        when(noticeService.getNotice(3L)).thenReturn(notice(3L, "停机通知"));

        mockMvc.perform(post("/system/notice/push").param("id", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    @DisplayName("推送不存在的公告返回 500")
    void pushMissing() throws Exception {
        when(noticeService.getNotice(3L)).thenReturn(null);

        mockMvc.perform(post("/system/notice/push").param("id", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }
}
