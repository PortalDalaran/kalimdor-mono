package io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2;

import io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.user.OAuth2UserUpdateReqVO;
import io.github.portaldalaran.kalimdor.auth.support.MockMvcTestSupport;
import io.github.portaldalaran.kalimdor.system.api.dept.DeptApi;
import io.github.portaldalaran.kalimdor.system.api.dept.PostApi;
import io.github.portaldalaran.kalimdor.system.api.user.AdminUserApi;
import io.github.portaldalaran.kalimdor.system.api.user.dto.AdminUserRespDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link OAuth2UserController} 切片：没有登录用户时按 null 取用户。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class OAuth2UserControllerTest extends MockMvcTestSupport {

    @Mock
    private AdminUserApi adminUserApi;
    @Mock
    private DeptApi deptApi;
    @Mock
    private PostApi postApi;

    @InjectMocks
    private OAuth2UserController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    @Test
    @DisplayName("用户不存在时返回 500")
    void missingUser() throws Exception {
        when(adminUserApi.getUser(isNull())).thenReturn(null);

        mockMvc.perform(get("/auth/oauth2/user/get"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }

    @Test
    @DisplayName("没有部门和岗位时只返回昵称")
    void userInfo() throws Exception {
        AdminUserRespDTO user = new AdminUserRespDTO();
        user.setNickname("芋道");
        when(adminUserApi.getUser(isNull())).thenReturn(user);

        mockMvc.perform(get("/auth/oauth2/user/get"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.nickname").value("芋道"));
    }

    @Test
    @DisplayName("更新资料时用户编号为 null")
    void updateProfile() throws Exception {
        OAuth2UserUpdateReqVO req = new OAuth2UserUpdateReqVO();
        req.setNickname("新昵称");

        mockMvc.perform(put("/auth/oauth2/user/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(adminUserApi).updateUserProfile(isNull(), any());
    }
}
