package io.github.portaldalaran.kalimdor.system.controller.admin.user;

import io.github.portaldalaran.kalimdor.system.controller.admin.user.vo.profile.UserProfileUpdatePasswordReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.user.vo.profile.UserProfileUpdateReqVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.dept.DeptDO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.dept.PostDO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.permission.RoleDO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.user.AdminUserDO;
import io.github.portaldalaran.kalimdor.system.service.dept.DeptService;
import io.github.portaldalaran.kalimdor.system.service.dept.PostService;
import io.github.portaldalaran.kalimdor.system.service.permission.PermissionService;
import io.github.portaldalaran.kalimdor.system.service.permission.RoleService;
import io.github.portaldalaran.kalimdor.system.service.user.AdminUserService;
import io.github.portaldalaran.kalimdor.system.support.MockMvcTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;

import java.io.InputStream;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link UserProfileController} 切片。standalone 没有登录用户，当前用户编号为 null。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class UserProfileControllerTest extends MockMvcTestSupport {

    @Mock
    private AdminUserService userService;
    @Mock
    private DeptService deptService;
    @Mock
    private PostService postService;
    @Mock
    private PermissionService permissionService;
    @Mock
    private RoleService roleService;

    @InjectMocks
    private UserProfileController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static AdminUserDO user() {
        return AdminUserDO.builder()
                .id(8L)
                .username("admin")
                .nickname("芋艿")
                .deptId(1L)
                .postIds(Set.of(2L))
                .build();
    }

    @Test
    @DisplayName("个人信息拼上角色、部门和岗位")
    void profileAssemblesRelations() throws Exception {
        when(userService.getUser(isNull())).thenReturn(user());
        when(permissionService.getUserRoleIdListByUserId(8L)).thenReturn(Set.of(1L));
        RoleDO role = new RoleDO();
        role.setId(1L);
        role.setName("管理员");
        when(roleService.getRoleListFromCache(any())).thenReturn(List.of(role));
        DeptDO dept = new DeptDO();
        dept.setId(1L);
        dept.setName("研发部");
        when(deptService.getDept(1L)).thenReturn(dept);
        PostDO post = new PostDO();
        post.setId(2L);
        post.setName("研发");
        when(postService.getPostList(any())).thenReturn(List.of(post));

        mockMvc.perform(get("/system/user/profile/get"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.username").value("admin"))
                .andExpect(jsonPath("$.data.roles[0].name").value("管理员"))
                .andExpect(jsonPath("$.data.dept.name").value("研发部"))
                .andExpect(jsonPath("$.data.posts[0].name").value("研发"));

        verify(userService).getUser(isNull());
    }

    @Test
    @DisplayName("当前用户不存在时返回 500")
    void profileMissingUser() throws Exception {
        when(userService.getUser(isNull())).thenReturn(null);

        mockMvc.perform(get("/system/user/profile/get"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }

    @Test
    @DisplayName("修改资料把当前用户编号交给服务")
    void updateProfile() throws Exception {
        UserProfileUpdateReqVO req = new UserProfileUpdateReqVO();
        req.setNickname("芋艿");

        mockMvc.perform(put("/system/user/profile/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(userService).updateUserProfile(isNull(), any());
    }

    @Test
    @DisplayName("邮箱格式错误时返回 400，且不调用服务")
    void invalidEmail() throws Exception {
        UserProfileUpdateReqVO req = new UserProfileUpdateReqVO();
        req.setEmail("not-an-email");

        mockMvc.perform(put("/system/user/profile/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verify(userService, never()).updateUserProfile(any(), any());
    }

    @Test
    @DisplayName("修改密码把当前用户编号和请求体交给服务")
    void updatePassword() throws Exception {
        UserProfileUpdatePasswordReqVO req = new UserProfileUpdatePasswordReqVO();
        req.setOldPassword("old123");
        req.setNewPassword("new123");

        mockMvc.perform(put("/system/user/profile/update-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(userService).updateUserPassword(isNull(), any(UserProfileUpdatePasswordReqVO.class));
    }

    @Test
    @DisplayName("新密码过短时返回 400")
    void passwordTooShort() throws Exception {
        UserProfileUpdatePasswordReqVO req = new UserProfileUpdatePasswordReqVO();
        req.setOldPassword("old123");
        req.setNewPassword("a");

        mockMvc.perform(put("/system/user/profile/update-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @DisplayName("上传头像返回地址")
    void updateAvatar() throws Exception {
        when(userService.updateUserAvatar(isNull(), any(InputStream.class))).thenReturn("https://cdn.example/a.png");

        mockMvc.perform(multipart("/system/user/profile/update-avatar")
                        .file(new MockMultipartFile("avatarFile", "a.png", "image/png", new byte[]{1})))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value("https://cdn.example/a.png"));
    }
}
