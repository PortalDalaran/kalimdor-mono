package io.github.portaldalaran.kalimdor.infra.controller.admin.area;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.district.AreaDistrictCreateReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.district.AreaDistrictPageReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.district.AreaDistrictQueryReqVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.area.AreaDistrictDO;
import io.github.portaldalaran.kalimdor.infra.service.area.AreaDistrictService;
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
 * {@link AreaDistrictController} 切片：创建校验、详情、批量删除，
 * 以及 {@code @RequestQueryParam} 的列表和分页。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class AreaDistrictControllerTest extends MockMvcTestSupport {

    @Mock
    private AreaDistrictService<AreaDistrictDO> areaDistrictService;

    @InjectMocks
    private AreaDistrictController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static AreaDistrictCreateReqVO createReq() {
        AreaDistrictCreateReqVO req = new AreaDistrictCreateReqVO();
        req.setName("朝阳区");
        req.setHasChild(true);
        return req;
    }

    @Test
    @DisplayName("创建行政区划返回编号")
    void createDistrict() throws Exception {
        when(areaDistrictService.create(any(AreaDistrictCreateReqVO.class))).thenReturn(11L);

        mockMvc.perform(post("/infra/area-district/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(createReq())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(11));
    }

    @Test
    @DisplayName("是否包含子集为空时返回 400，且不调用服务")
    void missingHasChild() throws Exception {
        AreaDistrictCreateReqVO req = createReq();
        req.setHasChild(null);

        mockMvc.perform(post("/infra/area-district/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verify(areaDistrictService, never()).create(any());
    }

    @Test
    @DisplayName("详情返回名称")
    void detail() throws Exception {
        AreaDistrictDO row = new AreaDistrictDO();
        row.setId(11L);
        row.setName("朝阳区");
        when(areaDistrictService.get(11L)).thenReturn(row);

        mockMvc.perform(get("/infra/area-district/get").param("id", "11"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("朝阳区"));
    }

    @Test
    @DisplayName("批量删除返回服务结果")
    void removeBatch() throws Exception {
        when(areaDistrictService.deleteBatch(eq(List.of(1L, 2L)))).thenReturn(true);

        mockMvc.perform(delete("/infra/area-district/deleteBatch").param("ids", "1", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    @DisplayName("列表把 name@like 写成条件并返回名称")
    void listByName() throws Exception {
        AreaDistrictDO row = new AreaDistrictDO();
        row.setName("朝阳区");
        when(areaDistrictService.getList(any(AreaDistrictQueryReqVO.class))).thenReturn(List.of(row));

        mockMvc.perform(get("/infra/area-district/list").param("name@like", "朝阳"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].name").value("朝阳区"));

        ArgumentCaptor<AreaDistrictQueryReqVO> captor = ArgumentCaptor.forClass(AreaDistrictQueryReqVO.class);
        verify(areaDistrictService).getList(captor.capture());
        QueryCriteriaChecks.assertCriteria(captor.getValue(), "name", "like", "朝阳");
        assertNull(captor.getValue().getName());
    }

    @Test
    @DisplayName("精简列表按是否包含子集等值绑定")
    void simpleListByHasChild() throws Exception {
        AreaDistrictDO row = new AreaDistrictDO();
        row.setName("朝阳区");
        row.setHasChild(true);
        when(areaDistrictService.getList(any(AreaDistrictQueryReqVO.class))).thenReturn(List.of(row));

        mockMvc.perform(get("/infra/area-district/simple-list").param("hasChild", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].name").value("朝阳区"));

        ArgumentCaptor<AreaDistrictQueryReqVO> captor = ArgumentCaptor.forClass(AreaDistrictQueryReqVO.class);
        verify(areaDistrictService).getList(captor.capture());
        assertEquals(Boolean.TRUE, captor.getValue().getHasChild());
        QueryCriteriaChecks.assertCriteria(captor.getValue(), "hasChild", "", "true");
    }

    @Test
    @DisplayName("分页写入父编号和页码")
    void pageByParent() throws Exception {
        AreaDistrictDO row = new AreaDistrictDO();
        row.setName("朝阳区");
        row.setParentId(110100L);
        when(areaDistrictService.page(any(AreaDistrictPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(row), 1L));

        mockMvc.perform(get("/infra/area-district/page")
                        .param("parentId", "110100")
                        .param("pageNo", "2")
                        .param("pageSize", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].name").value("朝阳区"));

        ArgumentCaptor<AreaDistrictPageReqVO> captor = ArgumentCaptor.forClass(AreaDistrictPageReqVO.class);
        verify(areaDistrictService).page(captor.capture());
        assertEquals(110100L, captor.getValue().getParentId());
        assertEquals(2, captor.getValue().getPageNo());
        assertEquals(20, captor.getValue().getPageSize());
        QueryCriteriaChecks.assertCriteria(captor.getValue(), "parentId", "", "110100");
    }
}
