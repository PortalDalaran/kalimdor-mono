package io.github.portaldalaran.kalimdor.framework.fio.excel.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 导入Excel结果VO
 *
 * @author xiaoli
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ImportExcelResultVO {
    private Integer index;
    private String value;
}
