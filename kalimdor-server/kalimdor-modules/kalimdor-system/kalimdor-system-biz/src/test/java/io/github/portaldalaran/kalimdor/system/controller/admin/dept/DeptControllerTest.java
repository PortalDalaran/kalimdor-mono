package io.github.portaldalaran.kalimdor.system.controller.admin.dept;

import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.system.controller.admin.dept.vo.dept.DeptListReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.dept.vo.dept.DeptSaveReqVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.dept.DeptDO;
import io.github.portaldalaran.kalimdor.system.service.dept.DeptService;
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
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link DeptController} 切片：创建校验，以及精简列表只查启用部门。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class DeptControllerTest extends MockMvcTestSupport {

    @Mock
    private DeptService deptService;

    @InjectMocks
    private DeptController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static DeptSaveReqVO saveReq() {
        DeptSaveReqVO req = new DeptSaveReqVO();
        req.setName("研发部");
        req.setSort(1);
        req.setStatus(CommonStatusEnum.ENABLE.getCode());
        return req;
    }

    private static DeptDO dept(Long id, String name) {
        DeptDO dept = new DeptDO();
        dept.setId(id);
        dept.setName(name);
        dept.setSort(1);
        dept.setStatus(CommonStatusEnum.ENABLE.getCode());
        return dept;
    }

    @Test
    @DisplayName("创建部门返回编号")
    void create() throws Exception {
        when(deptService.createDept(any())).thenReturn(4L);

        mockMvc.perform(post("/system/dept/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(saveReq())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(4));
    }

    @Test
    @DisplayName("邮箱格式错误时返回 400")
    void invalidEmail() throws Exception {
        DeptSaveReqVO req = saveReq();
        req.setEmail("not-an-email");

        mockMvc.perform(post("/system/dept/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @DisplayName("列表把部门名称返回给前端")
    void list() throws Exception {
        when(deptService.getDeptList(any(DeptListReqVO.class))).thenReturn(List.of(dept(4L, "研发部")));

        mockMvc.perform(get("/system/dept/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].name").value("研发部"));
    }

    @Test
    @DisplayName("精简列表只查询启用状态")
    void simpleListEnabledOnly() throws Exception {
        when(deptService.getDeptList(any(DeptListReqVO.class))).thenReturn(List.of(dept(4L, "研发部")));

        mockMvc.perform(get("/system/dept/simple-list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(4));

        verify(deptService).getDeptList(argThat((DeptListReqVO req) ->
                req != null && CommonStatusEnum.ENABLE.getCode().equals(req.getStatus())));
    }

    @Test
    @DisplayName("删除把编号交给服务")
    void deleteDept() throws Exception {
        mockMvc.perform(delete("/system/dept/delete").param("id", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(deptService).deleteDept(4L);
    }
}
