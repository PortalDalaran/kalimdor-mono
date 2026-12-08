package io.github.portaldalaran.kalimdor.auth.controller.admin.social;

import io.github.portaldalaran.kalimdor.auth.api.social.dto.SocialUserBindReqDTO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.social.vo.user.SocialUserBindReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.social.vo.user.SocialUserPageReqVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.social.vo.user.SocialUserUnbindReqVO;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.social.SocialUserDO;
import io.github.portaldalaran.kalimdor.auth.service.social.SocialUserService;
import io.github.portaldalaran.kalimdor.auth.support.MockMvcTestSupport;
import io.github.portaldalaran.kalimdor.framework.core.enums.UserTypeEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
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
 * {@link SocialUserController} 切片：绑定、解绑、已绑定列表。
 * standalone 没有登录用户，用户编号传 null，用户类型固定为管理员。
 * 已绑定列表的头像目前取的是昵称。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class SocialUserControllerTest extends MockMvcTestSupport {

    @Mock
    private SocialUserService socialUserService;

    @InjectMocks
    private SocialUserController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static SocialUserDO user() {
        SocialUserDO user = new SocialUserDO();
        user.setId(6L);
        user.setType(34);
        user.setOpenid("openid-1");
        user.setNickname("芋道");
        return user;
    }

    @Test
    @DisplayName("绑定时用户编号为 null，用户类型为管理员")
    void bind() throws Exception {
        SocialUserBindReqVO req = new SocialUserBindReqVO();
        req.setType(34);
        req.setCode("auth-code");
        req.setState("state-1");

        mockMvc.perform(post("/auth/social-user/bind")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        ArgumentCaptor<SocialUserBindReqDTO> captor = ArgumentCaptor.forClass(SocialUserBindReqDTO.class);
        verify(socialUserService).bindSocialUser(captor.capture());
        assertNull(captor.getValue().getUserId());
        assertEquals(UserTypeEnum.ADMIN.getCode(), captor.getValue().getUserType());
        assertEquals(34, captor.getValue().getSocialType());
        assertEquals("auth-code", captor.getValue().getCode());
    }

    @Test
    @DisplayName("授权码为空时返回 400，且不绑定")
    void missingCode() throws Exception {
        SocialUserBindReqVO req = new SocialUserBindReqVO();
        req.setType(34);
        req.setState("state-1");

        mockMvc.perform(post("/auth/social-user/bind")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verify(socialUserService, never()).bindSocialUser(any());
    }

    @Test
    @DisplayName("解绑时用户编号为 null")
    void unbind() throws Exception {
        SocialUserUnbindReqVO req = new SocialUserUnbindReqVO();
        req.setType(34);
        req.setOpenid("openid-1");

        mockMvc.perform(delete("/auth/social-user/unbind")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(socialUserService).unbindSocialUser(isNull(), eq(UserTypeEnum.ADMIN.getCode()), eq(34), eq("openid-1"));
    }

    @Test
    @DisplayName("已绑定列表把头像写成昵称")
    void bindListCopiesNicknameToAvatar() throws Exception {
        when(socialUserService.getSocialUserList(isNull(), eq(UserTypeEnum.ADMIN.getCode())))
                .thenReturn(List.of(user()));

        mockMvc.perform(get("/auth/social-user/get-bind-list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].nickname").value("芋道"))
                .andExpect(jsonPath("$.data[0].avatar").value("芋道"));
    }

    @Test
    @DisplayName("分页返回昵称")
    void page() throws Exception {
        when(socialUserService.getSocialUserPage(any(SocialUserPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(user()), 1L));

        mockMvc.perform(get("/auth/social-user/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list[0].nickname").value("芋道"));
    }
}
