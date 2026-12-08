package io.github.portaldalaran.kalimdor.framework.fio.excel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 公共Excel导入结果DTO
 *
 * @author aohee@163.com
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ImportExcelResultDTO {
    private Integer index;
    private String value;
}
