package io.github.portaldalaran.kalimdor.sample.controller.miniapp.sample.vo;

import lombok.Data;

/**
 * 小程序-示例内容列表/详情 Response VO
 *
 * @author aohee@163.com
 */
@Data
public class SampleItemMiniappRespVO {

    private Long id;
    private String title;
    private String summary;
    private String content;
    private String coverUrl;
}
