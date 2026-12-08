package io.github.portaldalaran.kalimdor.system.controller.admin.user;

import cn.idev.excel.FastExcelFactory;
import io.github.portaldalaran.kalimdor.framework.core.api.dict.DictDataCommonApi;
import io.github.portaldalaran.kalimdor.framework.core.api.dict.dto.DictDataRespDTO;
import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.helper.DictHelper;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.user.vo.user.UserImportExcelVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.user.vo.user.UserImportRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.user.vo.user.UserPageReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.user.vo.user.UserSaveReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.user.vo.user.UserUpdatePasswordReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.user.vo.user.UserUpdateStatusReqVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.dept.DeptDO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.user.AdminUserDO;
import io.github.portaldalaran.kalimdor.system.enums.DictTypeConstants;
import io.github.portaldalaran.kalimdor.system.enums.common.SexEnum;
import io.github.portaldalaran.kalimdor.system.service.dept.DeptService;
import io.github.portaldalaran.kalimdor.system.service.user.AdminUserService;
import io.github.portaldalaran.kalimdor.system.support.MockMvcTestSupport;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MvcResult;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link UserController} 切片：创建时密码必填、分页拼接部门、导出不分页。
 * 导入和改状态会查字典，本类用 {@link DictHelper#init} 种上性别和状态。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class UserControllerTest extends MockMvcTestSupport {

    /**
     * 性别、状态字典种进静态缓存，测完清掉，避免影响同进程里的其他测试。
     */
    @BeforeAll
    static void seedUserDict() {
        DictDataCommonApi api = mock(DictDataCommonApi.class);
        when(api.getDictDataList(any())).thenAnswer(invocation -> switch (invocation.getArgument(0, String.class)) {
            case DictTypeConstants.COMMON_STATUS -> List.of(dict("0", "开启"), dict("1", "关闭"));
            case DictTypeConstants.USER_SEX -> List.of(dict("1", "男"), dict("2", "女"));
            default -> List.of();
        });
        DictHelper.init(api);
        DictHelper.clearCache();
    }

    @AfterAll
    static void resetUserDict() {
        DictHelper.init(null);
        DictHelper.clearCache();
    }

    private static DictDataRespDTO dict(String value, String label) {
        DictDataRespDTO row = new DictDataRespDTO();
        row.setValue(value);
        row.setLabel(label);
        return row;
    }

    @Mock
    private AdminUserService userService;

    @Mock
    private DeptService deptService;

    @InjectMocks
    private UserController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static UserSaveReqVO saveReq() {
        UserSaveReqVO req = new UserSaveReqVO();
        req.setUsername("admin");
        req.setNickname("芋艿");
        req.setPassword("admin123");
        return req;
    }

    private static AdminUserDO user() {
        return AdminUserDO.builder()
                .id(8L)
                .username("admin")
                .nickname("芋艿")
                .deptId(1L)
                .build();
    }

    private static DeptDO dept() {
        DeptDO dept = new DeptDO();
        dept.setId(1L);
        dept.setName("研发部");
        return dept;
    }

    @Test
    @DisplayName("创建用户返回编号")
    void create() throws Exception {
        when(userService.createUser(any())).thenReturn(8L);

        mockMvc.perform(post("/system/user/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(saveReq())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(8));
    }

    @Test
    @DisplayName("账号为空时返回 400，且不调用服务")
    void blankUsername() throws Exception {
        UserSaveReqVO req = saveReq();
        req.setUsername("");

        mockMvc.perform(post("/system/user/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verify(userService, never()).createUser(any());
    }

    @Test
    @DisplayName("新建缺少密码时返回 400，且不调用服务")
    void createMissingPassword() throws Exception {
        UserSaveReqVO req = saveReq();
        req.setPassword(null);

        mockMvc.perform(post("/system/user/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verify(userService, never()).createUser(any());
    }

    @Test
    @DisplayName("更新已有用户不必再传密码")
    void updateWithoutPassword() throws Exception {
        UserSaveReqVO req = saveReq();
        req.setId(8L);
        req.setPassword(null);

        mockMvc.perform(put("/system/user/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(userService).updateUser(any());
    }

    @Test
    @DisplayName("重置密码把编号和密码交给服务")
    void resetPassword() throws Exception {
        UserUpdatePasswordReqVO req = new UserUpdatePasswordReqVO();
        req.setId(8L);
        req.setPassword("admin123");

        mockMvc.perform(put("/system/user/update-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(userService).updateUserPassword(eq(8L), eq("admin123"));
    }

    @Test
    @DisplayName("修改状态缺少状态时返回 400，且不调用服务")
    void updateStatusMissingStatus() throws Exception {
        UserUpdateStatusReqVO req = new UserUpdateStatusReqVO();
        req.setId(8L);

        mockMvc.perform(put("/system/user/update-status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verify(userService, never()).updateUserStatus(any(), any());
    }

    @Test
    @DisplayName("修改状态命中字典后把编号和状态交给服务")
    void updateStatusEnabled() throws Exception {
        UserUpdateStatusReqVO req = new UserUpdateStatusReqVO();
        req.setId(8L);
        req.setStatus(CommonStatusEnum.ENABLE.getCode());

        mockMvc.perform(put("/system/user/update-status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(true));

        verify(userService).updateUserStatus(8L, CommonStatusEnum.ENABLE.getCode());
    }

    @Test
    @DisplayName("导入模板写出带示例行的 Excel")
    void importTemplate() throws Exception {
        MvcResult result = mockMvc.perform(get("/system/user/get-import-template"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString(".xls")))
                .andExpect(header().string("Content-Type", containsString("application/vnd.ms-excel")))
                .andReturn();

        byte[] body = result.getResponse().getContentAsByteArray();
        assertTrue(body.length > 4, "Excel 内容应非空");
        assertEquals('P', (char) body[0]);
        assertEquals('K', (char) body[1]);
    }

    @Test
    @DisplayName("导入把解析后的用户和 updateSupport 交给服务")
    void importExcel() throws Exception {
        when(userService.importUserList(anyList(), eq(false))).thenReturn(
                UserImportRespVO.builder().createUsernames(List.of("yunai")).build());
        byte[] workbook = userWorkbook(UserImportExcelVO.builder()
                .username("yunai")
                .nickname("芋道")
                .deptId(1L)
                .sex(SexEnum.MALE.getCode())
                .status(CommonStatusEnum.ENABLE.getCode())
                .build());

        mockMvc.perform(multipart("/system/user/import")
                        .file(new MockMultipartFile("file", "user.xlsx",
                                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", workbook)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.createUsernames[0]").value("yunai"));

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<UserImportExcelVO>> captor = ArgumentCaptor.forClass(List.class);
        verify(userService).importUserList(captor.capture(), eq(false));
        UserImportExcelVO row = captor.getValue().get(0);
        assertEquals("yunai", row.getUsername());
        assertEquals(SexEnum.MALE.getCode(), row.getSex());
        assertEquals(CommonStatusEnum.ENABLE.getCode(), row.getStatus());
    }

    /**
     * 写出一行导入表。性别和状态走字典转换，调用前要先种字典。
     */
    private byte[] userWorkbook(UserImportExcelVO row) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        FastExcelFactory.write(out, UserImportExcelVO.class).sheet("用户列表").doWrite(List.of(row));
        return out.toByteArray();
    }

    @Test
    @DisplayName("分页把部门名称拼到用户上")
    void pageJoinsDeptName() throws Exception {
        when(userService.getUserPage(any(UserPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(user()), 1L));
        when(deptService.getDeptMap(any())).thenReturn(Map.of(1L, dept()));

        mockMvc.perform(get("/system/user/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list[0].username").value("admin"))
                .andExpect(jsonPath("$.data.list[0].deptName").value("研发部"));
    }

    @Test
    @DisplayName("空分页直接返回 total，不再查部门")
    void emptyPageSkipsDept() throws Exception {
        when(userService.getUserPage(any(UserPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(), 9L));

        mockMvc.perform(get("/system/user/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(9))
                .andExpect(jsonPath("$.data.list").isEmpty());

        verify(deptService, never()).getDeptMap(any());
    }

    @Test
    @DisplayName("精简列表只查启用用户并拼接部门")
    void simpleListEnabledOnly() throws Exception {
        when(userService.getUserListByStatus(CommonStatusEnum.ENABLE.getCode())).thenReturn(List.of(user()));
        when(deptService.getDeptMap(any())).thenReturn(Map.of(1L, dept()));

        mockMvc.perform(get("/system/user/simple-list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].nickname").value("芋艿"))
                .andExpect(jsonPath("$.data[0].deptName").value("研发部"));

        verify(userService).getUserListByStatus(eq(CommonStatusEnum.ENABLE.getCode()));
    }

    @Test
    @DisplayName("详情拼接部门名称")
    void getByIdJoinsDept() throws Exception {
        when(userService.getUser(8L)).thenReturn(user());
        when(deptService.getDept(1L)).thenReturn(dept());

        mockMvc.perform(get("/system/user/get").param("id", "8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.deptName").value("研发部"));
    }

    @Test
    @DisplayName("用户不存在时 data 为 null")
    void getMissingUser() throws Exception {
        when(userService.getUser(8L)).thenReturn(null);

        mockMvc.perform(get("/system/user/get").param("id", "8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(nullValue()));

        verify(deptService, never()).getDept(any());
    }

    @Test
    @DisplayName("删除把编号交给服务")
    void remove() throws Exception {
        mockMvc.perform(delete("/system/user/delete").param("id", "8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(userService).deleteUser(8L);
    }

    @Test
    @DisplayName("导出把 pageSize 改成不分页，性别和状态为空时仍写出 Excel")
    void exportSetsPageSizeNone() throws Exception {
        when(userService.getUserPage(any(UserPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(user()), 1L));
        when(deptService.getDeptMap(any())).thenReturn(Map.of(1L, dept()));

        MvcResult result = mockMvc.perform(get("/system/user/export"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString(".xls")))
                .andExpect(header().string("Content-Type", containsString("application/vnd.ms-excel")))
                .andReturn();

        byte[] body = result.getResponse().getContentAsByteArray();
        assertTrue(body.length > 4, "Excel 内容应非空");
        assertEquals('P', (char) body[0]);
        assertEquals('K', (char) body[1]);
        verify(userService).getUserPage(argThat((UserPageReqVO req) ->
                req != null && PageParam.PAGE_SIZE_NONE.equals(req.getPageSize())));
    }
}
