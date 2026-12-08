package io.github.portaldalaran.kalimdor.system.controller.admin.user.vo.user;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static io.github.portaldalaran.kalimdor.framework.commons.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;


/**
 * 管理后台-用户分页RequestVO
 *
 * @author aohee@163.com
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class UserPageReqVO extends PageParam {

    /**
     * 用户账号
     *
     * @apiNote 模糊匹配
     */
    private String username;

    /**
     * 手机号码
     *
     * @apiNote 模糊匹配
     */
    private String mobile;

    /**
     * 展示状态
     *
     * @apiNote 参见CommonStatusEnum枚举类
     */
    private Integer status;

    /**
     * 创建时间
     */
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

    /**
     * 部门编号
     *
     * @apiNote 同时筛选子部门
     */
    private Long deptId;

    /**
     * 角色编号
     */
    private Long roleId;
}
