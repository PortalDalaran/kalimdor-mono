package io.github.portaldalaran.kalimdor.framework.fio.excel.dto;


import lombok.Builder;
import lombok.Data;

import java.util.List;


/**
 * Excel导入ResponseDTO
 *
 * @author aohee@163.com
 */
@Data
@Builder
public class ImportExcelRespDTO {

    /**
     * 创建成功的序号
     *
     * @apiNote index 为excel序号，value
     */
    private List<ImportExcelResultDTO> insertSuccess;

    /**
     * 更新成功的序号
     *
     * @apiNote index 为excel序号，value
     */
    private List<ImportExcelResultDTO> updateSuccess;

    /**
     * 导入失败的序号集合
     *
     * @apiNote index 为excel序号，value 为失败原因
     */
    private List<ImportExcelResultDTO> failures;

}
