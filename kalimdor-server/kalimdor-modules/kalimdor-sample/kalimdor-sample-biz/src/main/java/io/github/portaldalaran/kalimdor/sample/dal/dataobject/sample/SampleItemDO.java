package io.github.portaldalaran.kalimdor.sample.dal.dataobject.sample;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.github.portaldalaran.kalimdor.framework.tenant.core.db.TenantBaseDO;
import lombok.*;

/**
 * 示例内容 DO（金样例实体，AI 新功能请照此抄）
 *
 * @author aohee@163.com
 */
@TableName("sample_item")
@KeySequence("sample_item_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SampleItemDO extends TenantBaseDO {

    @TableId
    private Long id;

    /** 标题 */
    private String title;

    /** 摘要 */
    private String summary;

    /** 正文 */
    private String content;

    /** 封面图 URL */
    private String coverUrl;

    /** 排序（越小越靠前） */
    private Integer sort;

    /** 状态，见 CommonStatusEnum：0 启用（小程序可见）/ 1 停用 */
    private Integer status;
}
