package io.github.portaldalaran.kalimdor.auth.convert.auth;

import cn.hutool.core.collection.CollUtil;
import io.github.portaldalaran.kalimdor.auth.controller.admin.auth.vo.*;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.oauth2.OAuth2AccessTokenDO;
import io.github.portaldalaran.kalimdor.framework.commons.utils.BeanUtils;
import io.github.portaldalaran.kalimdor.system.api.permission.dto.MenuRespDTO;
import io.github.portaldalaran.kalimdor.system.api.permission.dto.RoleRespDTO;
import io.github.portaldalaran.kalimdor.infra.api.sms.dto.code.SmsCodeSendReqDTO;
import io.github.portaldalaran.kalimdor.infra.api.sms.dto.code.SmsCodeUseReqDTO;
import io.github.portaldalaran.kalimdor.system.api.user.dto.AdminUserRespDTO;
import io.github.portaldalaran.kalimdor.system.api.user.dto.AuthRegisterReqDTO;
import io.github.portaldalaran.kalimdor.system.enums.permission.MenuTypeEnum;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import org.slf4j.LoggerFactory;

import java.util.*;

import static io.github.portaldalaran.kalimdor.framework.commons.collection.CollectionUtils.convertSet;
import static io.github.portaldalaran.kalimdor.framework.commons.collection.CollectionUtils.filterList;
import static io.github.portaldalaran.kalimdor.framework.core.constant.Constants.MENU_ID_ROOT;

/**
 * Auth Convert
 *
 * @author aohee@163.com
 */
@Mapper
public interface AuthConvert {

    AuthConvert INSTANCE = Mappers.getMapper(AuthConvert.class);

    AuthLoginRespVO convert(OAuth2AccessTokenDO bean);

    SmsCodeSendReqDTO convert(AuthSmsSendReqVO reqVO);

    SmsCodeUseReqDTO convert(AuthSmsLoginReqVO reqVO, Integer scene, String usedIp);

    default AuthPermissionInfoRespVO convert(AdminUserRespDTO user, List<RoleRespDTO> roleList, List<MenuRespDTO> menuList) {
        return AuthPermissionInfoRespVO.builder()
                .user(BeanUtils.toBean(user, AuthPermissionInfoRespVO.UserVO.class))
                .roles(convertSet(roleList, RoleRespDTO::getCode))
                .permissions(convertSet(menuList, MenuRespDTO::getPermission))
                .menus(buildMenuTree(menuList))
                .build();
    }

    AuthPermissionInfoRespVO.MenuVO convertTreeNode(MenuRespDTO menu);

    /**
     * 将菜单列表，构建成菜单树
     *
     * @param menuList 菜单列表
     * @return 菜单树
     */
    default List<AuthPermissionInfoRespVO.MenuVO> buildMenuTree(List<MenuRespDTO> menuList) {
        if (CollUtil.isEmpty(menuList)) {
            return Collections.emptyList();
        }
        menuList.removeIf(menu -> menu.getType().equals(MenuTypeEnum.BUTTON.getCode()));
        menuList.sort(Comparator.comparing(MenuRespDTO::getSort));

        Map<Long, AuthPermissionInfoRespVO.MenuVO> treeNodeMap = new LinkedHashMap<>();
        menuList.forEach(menu -> treeNodeMap.put(menu.getId(), AuthConvert.INSTANCE.convertTreeNode(menu)));
        treeNodeMap.values().stream().filter(node -> !node.getParentId().equals(MENU_ID_ROOT)).forEach(childNode -> {
            AuthPermissionInfoRespVO.MenuVO parentNode = treeNodeMap.get(childNode.getParentId());
            if (parentNode == null) {
                LoggerFactory.getLogger(getClass()).error("[buildRouterTree][resource({}) 找不到父资源({})]",
                        childNode.getId(), childNode.getParentId());
                return;
            }
            if (parentNode.getChildren() == null) {
                parentNode.setChildren(new ArrayList<>());
            }
            parentNode.getChildren().add(childNode);
        });
        return filterList(treeNodeMap.values(), node -> MENU_ID_ROOT.equals(node.getParentId()));
    }

    /**
     * 转换注册请求
     *
     * @param registerReqVO 注册 VO
     * @return DTO
     */
    AuthRegisterReqDTO convertRegisterReq(AuthRegisterReqVO registerReqVO);
}
