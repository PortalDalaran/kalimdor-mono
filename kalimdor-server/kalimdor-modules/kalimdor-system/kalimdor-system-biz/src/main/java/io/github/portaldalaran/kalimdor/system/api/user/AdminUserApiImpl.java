package io.github.portaldalaran.kalimdor.system.api.user;

import io.github.portaldalaran.kalimdor.framework.commons.collection.CollectionUtils;
import io.github.portaldalaran.kalimdor.framework.commons.utils.BeanUtils;
import io.github.portaldalaran.kalimdor.framework.dp.util.DataPermissionUtils;
import io.github.portaldalaran.kalimdor.system.api.user.dto.AdminUserDTO;
import io.github.portaldalaran.kalimdor.system.api.user.dto.AdminUserRespDTO;
import io.github.portaldalaran.kalimdor.system.api.user.dto.AuthRegisterReqDTO;
import io.github.portaldalaran.kalimdor.system.api.user.dto.UserProfileUpdateDTO;
import io.github.portaldalaran.kalimdor.system.controller.admin.user.vo.profile.UserProfileUpdateReqVO;
import io.github.portaldalaran.kalimdor.system.convert.user.UserConvert;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.dept.DeptDO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.user.AdminUserDO;
import io.github.portaldalaran.kalimdor.system.service.dept.DeptService;
import io.github.portaldalaran.kalimdor.system.service.user.AdminUserService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;


/**
 * Admin 用户 API 实现类
 *
 * @author 芋道源码
 */
@Service
public class AdminUserApiImpl implements AdminUserApi {

    @Resource
    private AdminUserService userService;
    @Resource
    private DeptService deptService;

    @Override
    public AdminUserDTO getUserByUsername(String username) {
        AdminUserDO user = userService.getUserByUsername(username);
        return UserConvert.INSTANCE.convertDTO(user);
    }

    @Override
    public AdminUserDTO getUserByMobile(String mobile) {
        AdminUserDO user = userService.getUserByMobile(mobile);
        return UserConvert.INSTANCE.convertDTO(user);
    }

    @Override
    public AdminUserRespDTO getUser(Long id) {
        AdminUserDO user = userService.getUser(id);
        return UserConvert.INSTANCE.convertRespDTO(user);
    }

    @Override
    public List<AdminUserRespDTO> getUserListBySubordinate(Long id) {
        // 1.1 获取用户负责的部门
        List<DeptDO> depts = deptService.getDeptListByLeaderUserId(id);
        if (CollectionUtils.isEmpty(depts)) {
            return Collections.emptyList();
        }
        // 1.2 获取所有子部门
        Set<Long> deptIds = CollectionUtils.convertSet(depts, DeptDO::getId);
        List<DeptDO> childDeptList = deptService.getChildDeptList(deptIds);
        if (CollectionUtils.isNotEmpty(childDeptList)) {
            deptIds.addAll(CollectionUtils.convertSet(childDeptList, DeptDO::getId));
        }

        // 2. 获取部门对应的用户信息
        List<AdminUserDO> users = userService.getUserListByDeptIds(deptIds);
        // 排除自己
        users.removeIf(item -> item.getId().equals(id));

        return UserConvert.INSTANCE.convertRespDTOList(users);
    }

    @Override
    public List<AdminUserRespDTO> getUserList(Collection<Long> ids) {
        // 禁用数据权限。原因是，一般基于指定 id 的 API 查询，都是数据拼接为主
        return DataPermissionUtils.executeIgnore(() -> {
            List<AdminUserDO> users = userService.getUserList(ids);
            return UserConvert.INSTANCE.convertRespDTOList(users);
        });
    }

    @Override
    public List<AdminUserRespDTO> getUserListByDeptIds(Collection<Long> deptIds) {
        List<AdminUserDO> users = userService.getUserListByDeptIds(deptIds);
        return UserConvert.INSTANCE.convertRespDTOList(users);
    }

    @Override
    public List<AdminUserRespDTO> getUserListByPostIds(Collection<Long> postIds) {
        List<AdminUserDO> users = userService.getUserListByPostIds(postIds);
        return UserConvert.INSTANCE.convertRespDTOList(users);
    }

    @Override
    public void validateUserList(Collection<Long> ids) {
        userService.validateUserList(ids);
    }

    @Override
    public boolean isPasswordMatch(String rawPassword, String encodedPassword) {
        return userService.isPasswordMatch(rawPassword, encodedPassword);
    }

    @Override
    public void updateUserPassword(Long id, String password) {
        userService.updateUserPassword(id, password);
    }

    @Override
    public void updateUserLogin(Long id, String loginIp) {
        userService.updateUserLogin(id, loginIp);
    }

    @Override
    public Long registerUser(AuthRegisterReqDTO registerReqVO) {
        return userService.registerUser(registerReqVO);
    }

    @Override
    public void updateUserProfile(Long id, UserProfileUpdateDTO reqVO) {
        userService.updateUserProfile(id, BeanUtils.toBean(reqVO, UserProfileUpdateReqVO.class));
    }
}
