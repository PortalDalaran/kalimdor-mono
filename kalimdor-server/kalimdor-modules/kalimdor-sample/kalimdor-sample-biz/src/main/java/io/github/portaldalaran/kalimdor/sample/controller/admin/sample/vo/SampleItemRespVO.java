package io.github.portaldalaran.kalimdor.sample.controller.admin.sample.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理后台-示例内容 Response VO
 *
 * @author aohee@163.com
 */
@Data
public class SampleItemRespVO {

    private Long id;
    private String title;
    private String summary;
    private String content;
    private String coverUrl;
    private Integer sort;
    private Integer status;
    private LocalDateTime createTime;
}
