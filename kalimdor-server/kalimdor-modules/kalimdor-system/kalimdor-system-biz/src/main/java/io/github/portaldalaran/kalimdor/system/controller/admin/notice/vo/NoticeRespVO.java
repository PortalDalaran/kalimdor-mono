package io.github.portaldalaran.kalimdor.system.controller.admin.notice.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理后台-通知公告信息ResponseVO
 *
 * @author aohee@163.com
 */
@Data
public class NoticeRespVO {

    /**
     * 通知公告序号
     *
     * @apiNote 必填
     */
    private Long id;

    /**
     * 公告标题
     *
     * @apiNote 必填
     */
    private String title;

    /**
     * 公告类型
     *
     * @apiNote 必填
     */
    private Integer type;

    /**
     * 公告内容
     *
     * @apiNote 必填
     */
    private String content;

    /**
     * 状态
     *
     * @apiNote 必填, 参见CommonStatusEnum枚举类
     */
    private Integer status;

    /**
     * 创建时间
     *
     * @apiNote 必填
     */
    private LocalDateTime createTime;
}
