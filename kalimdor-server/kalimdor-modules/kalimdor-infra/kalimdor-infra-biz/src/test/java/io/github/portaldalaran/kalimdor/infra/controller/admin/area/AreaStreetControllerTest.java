package io.github.portaldalaran.kalimdor.infra.controller.admin.area;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.street.AreaStreetCreateReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.street.AreaStreetPageReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.street.AreaStreetQueryReqVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.area.AreaStreetDO;
import io.github.portaldalaran.kalimdor.infra.service.area.AreaStreetService;
import io.github.portaldalaran.kalimdor.infra.support.MockMvcTestSupport;
import io.github.portaldalaran.kalimdor.infra.support.QueryCriteriaChecks;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link AreaStreetController} 切片：创建校验、详情、批量删除，
 * 以及 {@code @RequestQueryParam} 的列表和分页。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class AreaStreetControllerTest extends MockMvcTestSupport {

    @Mock
    private AreaStreetService<AreaStreetDO> areaStreetService;

    @InjectMocks
    private AreaStreetController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static AreaStreetCreateReqVO createReq() {
        AreaStreetCreateReqVO req = new AreaStreetCreateReqVO();
        req.setName("望京街道");
        req.setHasChild(false);
        return req;
    }

    @Test
    @DisplayName("创建街道返回编号")
    void createStreet() throws Exception {
        when(areaStreetService.create(any(AreaStreetCreateReqVO.class))).thenReturn(12L);

        mockMvc.perform(post("/infra/area-street/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(createReq())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(12));
    }

    @Test
    @DisplayName("是否包含子集为空时返回 400，且不调用服务")
    void missingHasChild() throws Exception {
        AreaStreetCreateReqVO req = createReq();
        req.setHasChild(null);

        mockMvc.perform(post("/infra/area-street/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verify(areaStreetService, never()).create(any());
    }

    @Test
    @DisplayName("详情返回名称")
    void detail() throws Exception {
        AreaStreetDO row = new AreaStreetDO();
        row.setId(12L);
        row.setName("望京街道");
        when(areaStreetService.get(12L)).thenReturn(row);

        mockMvc.perform(get("/infra/area-street/get").param("id", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("望京街道"));
    }

    @Test
    @DisplayName("批量删除返回服务结果")
    void removeBatch() throws Exception {
        when(areaStreetService.deleteBatch(eq(List.of(1L, 2L)))).thenReturn(true);

        mockMvc.perform(delete("/infra/area-street/deleteBatch").param("ids", "1", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    @DisplayName("列表把 name@like 写成条件并返回名称")
    void listByName() throws Exception {
        AreaStreetDO row = new AreaStreetDO();
        row.setName("望京街道");
        when(areaStreetService.getList(any(AreaStreetQueryReqVO.class))).thenReturn(List.of(row));

        mockMvc.perform(get("/infra/area-street/list").param("name@like", "望京"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].name").value("望京街道"));

        ArgumentCaptor<AreaStreetQueryReqVO> captor = ArgumentCaptor.forClass(AreaStreetQueryReqVO.class);
        verify(areaStreetService).getList(captor.capture());
        QueryCriteriaChecks.assertCriteria(captor.getValue(), "name", "like", "望京");
        assertNull(captor.getValue().getName());
    }

    @Test
    @DisplayName("精简列表按是否包含子集等值绑定")
    void simpleListByHasChild() throws Exception {
        AreaStreetDO row = new AreaStreetDO();
        row.setName("望京街道");
        row.setHasChild(false);
        when(areaStreetService.getList(any(AreaStreetQueryReqVO.class))).thenReturn(List.of(row));

        mockMvc.perform(get("/infra/area-street/simple-list").param("hasChild", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].name").value("望京街道"));

        ArgumentCaptor<AreaStreetQueryReqVO> captor = ArgumentCaptor.forClass(AreaStreetQueryReqVO.class);
        verify(areaStreetService).getList(captor.capture());
        assertEquals(Boolean.FALSE, captor.getValue().getHasChild());
        QueryCriteriaChecks.assertCriteria(captor.getValue(), "hasChild", "", "false");
    }

    @Test
    @DisplayName("分页写入父编号和页码")
    void pageByParent() throws Exception {
        AreaStreetDO row = new AreaStreetDO();
        row.setName("望京街道");
        row.setParentId(110105L);
        when(areaStreetService.page(any(AreaStreetPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(row), 1L));

        mockMvc.perform(get("/infra/area-street/page")
                        .param("parentId", "110105")
                        .param("pageNo", "2")
                        .param("pageSize", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].name").value("望京街道"));

        ArgumentCaptor<AreaStreetPageReqVO> captor = ArgumentCaptor.forClass(AreaStreetPageReqVO.class);
        verify(areaStreetService).page(captor.capture());
        assertEquals(110105L, captor.getValue().getParentId());
        assertEquals(2, captor.getValue().getPageNo());
        assertEquals(20, captor.getValue().getPageSize());
        QueryCriteriaChecks.assertCriteria(captor.getValue(), "parentId", "", "110105");
    }
}
