package io.github.portaldalaran.kalimdor.sample.controller.admin.sample;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.sample.controller.admin.sample.vo.SampleItemSaveReqVO;
import io.github.portaldalaran.kalimdor.sample.dal.dataobject.sample.SampleItemDO;
import io.github.portaldalaran.kalimdor.sample.service.sample.SampleItemService;
import io.github.portaldalaran.kalimdor.sample.support.MockMvcTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;

import java.time.LocalDateTime;
import java.util.List;

import static io.github.portaldalaran.kalimdor.framework.core.utils.ServiceExceptionUtils.exception;
import static io.github.portaldalaran.kalimdor.sample.constants.ErrorCodeConstants.SAMPLE_ITEM_NOT_EXISTS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link SampleItemController} 切片测试——standalone MockMvc + 真实异常处理与校验，Service 用 mock。
 */
@ExtendWith(MockitoExtension.class)
class SampleItemControllerTest extends MockMvcTestSupport {

    @Mock
    private SampleItemService sampleItemService;

    @InjectMocks
    private SampleItemController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static SampleItemDO item(long id) {
        SampleItemDO item = SampleItemDO.builder()
                .id(id).title("标题" + id).summary("摘要").content("正文")
                .coverUrl("http://x.jpg").sort(3).status(0).build();
        item.setCreateTime(LocalDateTime.of(2026, 11, 25, 10, 30));
        return item;
    }

    @Nested
    @DisplayName("POST /sample/item/create")
    class Create {

        @Test
        @DisplayName("合法请求 → code 0 + 编号，Service 收到完整字段")
        void success() throws Exception {
            when(sampleItemService.createSampleItem(any())).thenReturn(42L);
            SampleItemSaveReqVO req = new SampleItemSaveReqVO();
            req.setTitle("新内容");
            req.setStatus(0);
            req.setSort(1);

            mockMvc.perform(post("/sample/item/create")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json(req)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.data").value(42));

            ArgumentCaptor<SampleItemSaveReqVO> captor = ArgumentCaptor.forClass(SampleItemSaveReqVO.class);
            verify(sampleItemService).createSampleItem(captor.capture());
            assertThat(captor.getValue().getTitle()).isEqualTo("新内容");
            assertThat(captor.getValue().getSort()).isEqualTo(1);
        }

        @Test
        @DisplayName("标题为空 → 400 且提示标题不能为空，不调 Service")
        void blankTitle() throws Exception {
            mockMvc.perform(post("/sample/item/create")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"title\":\"\",\"status\":0}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(400))
                    .andExpect(jsonPath("$.msg", containsString("标题不能为空")));

            verify(sampleItemService, never()).createSampleItem(any());
        }

        @Test
        @DisplayName("缺少状态 → 400 且提示状态不能为空")
        void nullStatus() throws Exception {
            mockMvc.perform(post("/sample/item/create")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"title\":\"t\"}"))
                    .andExpect(jsonPath("$.code").value(400))
                    .andExpect(jsonPath("$.msg", containsString("状态不能为空")));
        }
    }

    @Nested
    @DisplayName("PUT /sample/item/update")
    class Update {

        @Test
        @DisplayName("合法请求 → code 0 + true")
        void success() throws Exception {
            SampleItemSaveReqVO req = new SampleItemSaveReqVO();
            req.setId(1L);
            req.setTitle("改后");
            req.setStatus(0);

            mockMvc.perform(put("/sample/item/update")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json(req)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.data").value(true));

            verify(sampleItemService).updateSampleItem(any());
        }
    }

    @Nested
    @DisplayName("DELETE /sample/item/delete")
    class Delete {

        @Test
        @DisplayName("合法 id → code 0 + true")
        void success() throws Exception {
            mockMvc.perform(delete("/sample/item/delete").param("id", "1"))
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.data").value(true));

            verify(sampleItemService).deleteSampleItem(1L);
        }

        @Test
        @DisplayName("Service 抛业务异常 → 原样返回错误码与提示")
        void serviceException() throws Exception {
            doThrow(exception(SAMPLE_ITEM_NOT_EXISTS)).when(sampleItemService).deleteSampleItem(9L);

            mockMvc.perform(delete("/sample/item/delete").param("id", "9"))
                    .andExpect(jsonPath("$.code").value(1_001_001_001))
                    .andExpect(jsonPath("$.msg").value("示例内容不存在"));
        }

        @Test
        @DisplayName("缺少 id → 400 请求参数缺失")
        void missingId() throws Exception {
            mockMvc.perform(delete("/sample/item/delete"))
                    .andExpect(jsonPath("$.code").value(400))
                    .andExpect(jsonPath("$.msg", containsString("请求参数缺失")));

            verify(sampleItemService, never()).deleteSampleItem(any());
        }
    }

    @Nested
    @DisplayName("GET /sample/item/get")
    class Get {

        @Test
        @DisplayName("DO → RespVO，字段完整")
        void success() throws Exception {
            when(sampleItemService.getSampleItem(1L)).thenReturn(item(1L));

            mockMvc.perform(get("/sample/item/get").param("id", "1"))
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.data.id").value(1))
                    .andExpect(jsonPath("$.data.title").value("标题1"))
                    .andExpect(jsonPath("$.data.sort").value(3))
                    .andExpect(jsonPath("$.data.status").value(0));
        }

        @Test
        @DisplayName("Service 返回 null → data 为 null")
        void notFound() throws Exception {
            when(sampleItemService.getSampleItem(2L)).thenReturn(null);

            mockMvc.perform(get("/sample/item/get").param("id", "2"))
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.data").value(org.hamcrest.Matchers.nullValue()));
        }

        @Test
        @DisplayName("id 类型错误 → 400 且提示参数类型错误")
        void typeMismatch() throws Exception {
            mockMvc.perform(get("/sample/item/get").param("id", "abc"))
                    .andExpect(jsonPath("$.code").value(400))
                    .andExpect(jsonPath("$.msg", containsString("请求参数类型错误")));
        }
    }

    @Nested
    @DisplayName("GET /sample/item/page")
    class Page {

        @Test
        @DisplayName("分页结果 total 与列表都透传")
        void success() throws Exception {
            PageResult<SampleItemDO> page = new PageResult<>(List.of(item(1L), item(2L)), 88L);
            when(sampleItemService.getSampleItemPage(any())).thenReturn(page);

            mockMvc.perform(get("/sample/item/page")
                            .param("pageNo", "1").param("pageSize", "10"))
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.data.total").value(88))
                    .andExpect(jsonPath("$.data.list.length()").value(2))
                    .andExpect(jsonPath("$.data.list[0].title").value("标题1"));
        }

        @Test
        @DisplayName("pageSize 超过 100 → 400")
        void pageSizeTooLarge() throws Exception {
            mockMvc.perform(get("/sample/item/page")
                            .param("pageNo", "1").param("pageSize", "101"))
                    .andExpect(jsonPath("$.code").value(400))
                    .andExpect(jsonPath("$.msg", containsString("每页条数最大值为 100")));

            verify(sampleItemService, never()).getSampleItemPage(any());
        }
    }
}
