package io.github.portaldalaran.kalimdor.system.convert.user;

import io.github.portaldalaran.kalimdor.framework.commons.collection.CollectionUtils;
import io.github.portaldalaran.kalimdor.framework.commons.utils.BeanUtils;
import io.github.portaldalaran.kalimdor.system.api.user.dto.AdminUserDTO;
import io.github.portaldalaran.kalimdor.system.api.user.dto.AdminUserRespDTO;
import io.github.portaldalaran.kalimdor.system.api.user.dto.AuthRegisterReqDTO;
import io.github.portaldalaran.kalimdor.system.controller.admin.dept.vo.dept.DeptSimpleRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.dept.vo.post.PostSimpleRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.permission.vo.role.RoleSimpleRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.user.vo.profile.UserProfileRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.user.vo.profile.UserProfileUpdateReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.user.vo.user.UserImportExcelVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.user.vo.user.UserRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.user.vo.user.UserSaveReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.user.vo.user.UserSimpleRespVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.dept.DeptDO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.dept.PostDO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.permission.RoleDO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.user.AdminUserDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;
import java.util.Map;

/**
 * 用户Convert
 *
 * @author aohee@163.com
 */
@Mapper
public interface UserConvert {

    UserConvert INSTANCE = Mappers.getMapper(UserConvert.class);

    default List<UserRespVO> convertList(List<AdminUserDO> list, Map<Long, DeptDO> deptMap) {
        return CollectionUtils.convertList(list, user -> convert(user, deptMap.get(user.getDeptId())));
    }

    default UserRespVO convert(AdminUserDO user, DeptDO dept) {
        UserRespVO userVO = BeanUtils.toBean(user, UserRespVO.class);
        if (dept != null) {
            userVO.setDeptName(dept.getName());
        }
        return userVO;
    }

    default List<UserSimpleRespVO> convertSimpleList(List<AdminUserDO> list, Map<Long, DeptDO> deptMap) {
        return CollectionUtils.convertList(list, user -> {
            UserSimpleRespVO userVO = BeanUtils.toBean(user, UserSimpleRespVO.class);
            DeptDO deptDO = deptMap.get(user.getDeptId());
            if (deptDO != null) {
                userVO.setDeptName(deptDO.getName());
            }
            return userVO;
        });
    }

    default UserProfileRespVO convert(AdminUserDO user, List<RoleDO> userRoles,
                                      DeptDO dept, List<PostDO> posts) {
        UserProfileRespVO userVO = BeanUtils.toBean(user, UserProfileRespVO.class);
        userVO.setRoles(BeanUtils.toBean(userRoles, RoleSimpleRespVO.class));
        userVO.setDept(BeanUtils.toBean(dept, DeptSimpleRespVO.class));
        userVO.setPosts(BeanUtils.toBean(posts, PostSimpleRespVO.class));
        return userVO;
    }

    /**
     * 把DO转为RespDTO
     *
     * @param users
     * @return
     */
    List<AdminUserRespDTO> convertRespDTOList(List<AdminUserDO> users);

    /**
     * 把DO转为RespDTO
     *
     * @param user
     * @return
     */
    AdminUserRespDTO convertRespDTO(AdminUserDO user);

    /**
     * 把DO转为DTO
     *
     * @param user
     * @return
     */
    AdminUserDTO convertDTO(AdminUserDO user);

    /**
     * 把创建VO转为DO
     *
     * @param createReqVO
     * @return
     */
    AdminUserDO convertDOByCreate(UserSaveReqVO createReqVO);

    /**
     * 把更新VO转为DO
     *
     * @param registerReqVO
     * @return
     */
    AdminUserDO convertDOByRegister(AuthRegisterReqDTO registerReqVO);

    /**
     * 把更新VO转为DO
     *
     * @param updateReqVO
     * @return
     */
    AdminUserDO convertDOByUpdate(UserSaveReqVO updateReqVO);

    /**
     * DO转为SaveReqVO
     *
     * @param oldUser
     * @return
     */
    UserSaveReqVO convertSaveReqVO(AdminUserDO oldUser);

    /**
     * 把更新VO转为DO
     *
     * @param reqVO
     * @return
     */
    AdminUserDO convertDOByProfile(UserProfileUpdateReqVO reqVO);

    /**
     * 把导入的Excel数据转为SaveReqVO
     *
     * @param importUser
     * @return
     */
    UserSaveReqVO convertSaveReqVOByImport(UserImportExcelVO importUser);

    /**
     * 把导入的Excel数据转为DO
     *
     * @param importUser
     * @return
     */
    AdminUserDO convertDOByImport(UserImportExcelVO importUser);
}
