package io.github.portaldalaran.kalimdor.system.convert.dept;

import io.github.portaldalaran.kalimdor.system.api.dept.dto.DeptRespDTO;
import io.github.portaldalaran.kalimdor.system.controller.admin.dept.vo.dept.DeptRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.dept.vo.dept.DeptSaveReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.dept.vo.dept.DeptSimpleRespVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.dept.DeptDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface DeptConvert {

    DeptConvert INSTANCE = Mappers.getMapper(DeptConvert.class);


    /**
     * 转换为响应 DTO
     *
     * @param dept
     * @return
     */
    DeptRespDTO convertRespDTO(DeptDO dept);

    /**
     * 转换为响应 DTO
     *
     * @param depts
     * @return
     */
    List<DeptRespDTO> convertListRespDTO(List<DeptDO> depts);

    /**
     * 转换为响应 VO
     *
     * @param list
     * @return
     */
    List<DeptRespVO> convertListResp(List<DeptDO> list);

    /**
     * 转换为响应 VO
     *
     * @param list
     * @return
     */
    List<DeptSimpleRespVO> convertListSimpleResp(List<DeptDO> list);


    /**
     * 转换为响应 VO
     *
     * @param dept
     * @return
     */
    DeptRespVO convertResp(DeptDO dept);

    /**
     * 把创建VO转为DO
     *
     * @param createReqVO
     * @return
     */
    DeptDO convertDOByCreate(DeptSaveReqVO createReqVO);

    /**
     * 把更新VO转为DO
     *
     * @param updateReqVO
     * @return
     */
    DeptDO convertDOByUpdate(DeptSaveReqVO updateReqVO);
}
