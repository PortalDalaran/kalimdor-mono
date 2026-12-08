package io.github.portaldalaran.kalimdor.framework.fio.excel.vo;

import lombok.Builder;
import lombok.Data;

import java.util.List;


/**
 * Excel导入ResponseVO
 *
 * @author aohee@163.com
 */
@Data
@Builder
public class ImportExcelRespVO {

    /**
     * 创建成功的序号
     *
     * @apiNote index为excel序号
     */
    private List<ImportExcelResultVO> insertSuccess;

    /**
     * 更新成功的序号
     *
     * @apiNote index为excel序号
     */
    private List<ImportExcelResultVO> updateSuccess;

    /**
     * 导入失败的序号集合
     *
     * @apiNote index为excel序号，value为失败原因
     */
    private List<ImportExcelResultVO> failures;

}
