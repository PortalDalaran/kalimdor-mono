package io.github.portaldalaran.kalimdor.sample.controller.miniapp.sample;

import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.sample.dal.dataobject.sample.SampleItemDO;
import io.github.portaldalaran.kalimdor.sample.service.sample.SampleItemService;
import io.github.portaldalaran.kalimdor.sample.support.MockMvcTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link MiniappSampleItemController} 切片测试——已发布列表/详情与状态过滤。
 */
@ExtendWith(MockitoExtension.class)
class MiniappSampleItemControllerTest extends MockMvcTestSupport {

    @Mock
    private SampleItemService sampleItemService;

    @InjectMocks
    private MiniappSampleItemController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static SampleItemDO item(long id, int status) {
        return SampleItemDO.builder()
                .id(id).title("标题" + id).summary("摘要").content("正文")
                .coverUrl("http://x.jpg").sort(9).status(status).build();
    }

    @Test
    @DisplayName("GET /sample/item/list → 小程序 VO 不含 sort/status")
    void list() throws Exception {
        when(sampleItemService.getPublishedList(null)).thenReturn(List.of(item(1L, 0)));

        mockMvc.perform(get("/sample/item/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].title").value("标题1"))
                .andExpect(jsonPath("$.data[0].sort").doesNotExist())
                .andExpect(jsonPath("$.data[0].status").doesNotExist());

        verify(sampleItemService).getPublishedList(null);
    }

    @Test
    @DisplayName("GET /sample/item/list?limit=5 → limit 透传")
    void listWithLimit() throws Exception {
        when(sampleItemService.getPublishedList(5)).thenReturn(List.of());

        mockMvc.perform(get("/sample/item/list").param("limit", "5"))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.length()").value(0));

        verify(sampleItemService).getPublishedList(5);
    }

    @Test
    @DisplayName("GET /sample/item/get 已发布 → 返回详情")
    void getEnabled() throws Exception {
        when(sampleItemService.getSampleItem(1L)).thenReturn(item(1L, CommonStatusEnum.ENABLE.getCode()));

        mockMvc.perform(get("/sample/item/get").param("id", "1"))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.title").value("标题1"));
    }

    @Test
    @DisplayName("GET /sample/item/get 不存在 → 业务错误码")
    void getNotFound() throws Exception {
        when(sampleItemService.getSampleItem(2L)).thenReturn(null);

        mockMvc.perform(get("/sample/item/get").param("id", "2"))
                .andExpect(jsonPath("$.code").value(1_001_001_001))
                .andExpect(jsonPath("$.msg").value("示例内容不存在"));
    }

    @Test
    @DisplayName("GET /sample/item/get 已禁用 → 业务错误码")
    void getDisabled() throws Exception {
        when(sampleItemService.getSampleItem(3L)).thenReturn(item(3L, CommonStatusEnum.DISABLE.getCode()));

        mockMvc.perform(get("/sample/item/get").param("id", "3"))
                .andExpect(jsonPath("$.code").value(1_001_001_001))
                .andExpect(jsonPath("$.msg").value("示例内容不存在"));
    }

    @Test
    @DisplayName("GET /sample/item/get 缺少 id → 400")
    void getMissingId() throws Exception {
        mockMvc.perform(get("/sample/item/get"))
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg", containsString("请求参数缺失")));

        verify(sampleItemService, never()).getSampleItem(org.mockito.ArgumentMatchers.any());
    }
}
