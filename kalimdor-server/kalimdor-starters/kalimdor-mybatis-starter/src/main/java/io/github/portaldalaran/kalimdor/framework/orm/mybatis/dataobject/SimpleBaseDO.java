package io.github.portaldalaran.kalimdor.framework.orm.mybatis.dataobject;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 基础精简实体对象
 * 去掉了 createTime、updateTime、creator、updater、deleted 字段
 *
 * @author aohee@163.com
 */
@Data
public abstract class SimpleBaseDO extends BaseDO implements Serializable {

    /**
     * 创建时间
     */
    @TableField(exist = false)
    private LocalDateTime createTime;

    /**
     * 最后更新时间
     */
    @TableField(exist = false)
    private LocalDateTime updateTime;

    /**
     * 创建者，目前使用 SysUser 的 id 编号
     * 使用 String 类型的原因是，未来可能会存在非数值的情况，留好拓展性。
     */
    @TableField(exist = false)
    private String creator;

    /**
     * 更新者，目前使用 SysUser 的 id 编号
     * 使用 String 类型的原因是，未来可能会存在非数值的情况，留好拓展性。
     */
    @TableField(exist = false)
    private String updater;

    /**
     * 是否删除
     */
    @TableField(exist = false)
    private Boolean deleted;

}
