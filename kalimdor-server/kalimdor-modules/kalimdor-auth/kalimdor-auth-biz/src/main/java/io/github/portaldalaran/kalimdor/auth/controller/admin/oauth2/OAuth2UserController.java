package io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2;

import io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.user.OAuth2UserInfoRespVO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.user.OAuth2UserUpdateReqVO;
import io.github.portaldalaran.kalimdor.framework.commons.collection.CollectionUtils;
import io.github.portaldalaran.kalimdor.framework.commons.utils.BeanUtils;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.system.api.dept.DeptApi;
import io.github.portaldalaran.kalimdor.system.api.dept.PostApi;
import io.github.portaldalaran.kalimdor.system.api.dept.dto.DeptRespDTO;
import io.github.portaldalaran.kalimdor.system.api.dept.dto.PostRespDTO;
import io.github.portaldalaran.kalimdor.system.api.user.AdminUserApi;
import io.github.portaldalaran.kalimdor.system.api.user.dto.AdminUserRespDTO;
import io.github.portaldalaran.kalimdor.system.api.user.dto.UserProfileUpdateDTO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static io.github.portaldalaran.kalimdor.framework.core.helper.AuthenticationHolder.getLoginUserId;
import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;

/**
 * 提供给外部应用调用为主
 * <p>
 * 1. 在 getUserInfo 方法上，添加 @PreAuthorize("@ss.hasScope('user.read')") 注解，声明需要满足 scope = user.read
 * 2. 在 updateUserInfo 方法上，添加 @PreAuthorize("@ss.hasScope('user.write')") 注解，声明需要满足 scope = user.write
 */
@RestController
@RequestMapping("/auth/oauth2/user")
@Validated
@Slf4j
public class OAuth2UserController {

    @Resource
    private AdminUserApi adminUserApi;
    @Resource
    private DeptApi deptApi;
    @Resource
    private PostApi postApi;

    /**
     * 获得用户基本信息
     */
    @GetMapping("/get")
    @PreAuthorize("@ss.hasScope('auth.user.read')") //
    public CommonResult<OAuth2UserInfoRespVO> getUserInfo() {
        // 获得用户基本信息
        AdminUserRespDTO user = adminUserApi.getUser(getLoginUserId());
        OAuth2UserInfoRespVO resp = BeanUtils.toBean(user, OAuth2UserInfoRespVO.class);
        // 获得部门信息
        if (user.getDeptId() != null) {
            DeptRespDTO dept = deptApi.getDept(user.getDeptId());
            resp.setDept(BeanUtils.toBean(dept, OAuth2UserInfoRespVO.Dept.class));
        }
        // 获得岗位信息
        if (CollectionUtils.isNotEmpty(user.getPostIds())) {
            List<PostRespDTO> posts = postApi.getPostList(user.getPostIds());
            resp.setPosts(BeanUtils.toBean(posts, OAuth2UserInfoRespVO.Post.class));
        }
        return success(resp);
    }

    /**
     * 更新用户基本信息
     */
    @PutMapping("/update")
    @PreAuthorize("@ss.hasScope('auth.user.write')")
    public CommonResult<Boolean> updateUserInfo(@Valid @RequestBody OAuth2UserUpdateReqVO reqVO) {
        adminUserApi.updateUserProfile(getLoginUserId(), BeanUtils.toBean(reqVO, UserProfileUpdateDTO.class));
        return success(true);
    }

}