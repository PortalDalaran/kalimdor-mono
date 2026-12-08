package io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.parameter;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 参数配置 Excel 导出请求。
 * 无参构造给 {@code @RequestQueryParam} 实例化用，{@code @Builder} 单独不会生成它。
 *
 * @author admin
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConfigParameterExportReqVO extends ConfigParameterQueryReqVO {

    /**
     * 标题名称
     *
     * @description 若不特别说明，缺省为sheet1
     */
    private String exportSheetName = "sheet1";

    /**
     * 导出文件名
     *
     * @description 导出文件名称，若未设置则根据默认规则（实体中文名称+导出时间）产生文件名
     */
    private String exportFileName;

    /**
     * 导出指定列
     *
     * @description 字符串数组
     * @mock ['name','age']
     */
    private List<String> exportIncludeColumns;

    /**
     * 排除指定列
     *
     * @description 字符串数组
     * @mock ['createTime','age']
     */
    private List<String> exportExcludeColumns;

}
