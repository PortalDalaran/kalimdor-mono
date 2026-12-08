package io.github.portaldalaran.kalimdor.system.controller.admin.permission.vo.permission;

import io.github.portaldalaran.kalimdor.framework.core.validation.IntEnum;
import io.github.portaldalaran.kalimdor.system.enums.permission.DataScopeEnum;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Collections;
import java.util.Set;

/**
 * 管理后台-赋予角色数据权限RequestVO
 *
 * @author aohee@163.com
 */
@Data
public class PermissionAssignRoleDataScopeReqVO {

    /**
     * 角色编号
     *
     * @apiNote 必填
     */
    @NotNull(message = "角色编号不能为空")
    private Long roleId;

    /**
     * 数据范围
     *
     * @apiNote 必填, 参见DataScopeEnum枚举类
     */
    @NotNull(message = "数据范围不能为空")
    @IntEnum(value = DataScopeEnum.class, message = "数据范围必须是 {value}")
    private Integer dataScope;

    /**
     * 部门编号列表
     *
     * @apiNote 只有范围类型为DEPT_CUSTOM时，该字段才需要
     */
    private Set<Long> dataScopeDeptIds = Collections.emptySet();
}
