package io.github.portaldalaran.kalimdor.system.convert.dict;

import io.github.portaldalaran.kalimdor.framework.core.api.dict.dto.DictDataRespDTO;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.dict.vo.data.DictDataRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.dict.vo.data.DictDataSimpleRespVO;
import io.github.portaldalaran.kalimdor.system.controller.miniapp.dict.vo.MiniappDictDataRespVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.dict.DictDataDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 字典数据Convert
 *
 * @author aohee@163.com
 */
@Mapper
public interface DictDataConvert {

    DictDataConvert INSTANCE = Mappers.getMapper(DictDataConvert.class);

    /**
     * 字典数据DO转DTO
     *
     * @param dictData
     * @return
     */
    DictDataRespDTO convertRespDTO(DictDataDO dictData);

    /**
     * 字典数据列表转DTO列表
     *
     * @param list
     * @return
     */
    List<DictDataRespDTO> convertListRespDTO(List<DictDataDO> list);

    /**
     * 字典数据列表转精简列表
     *
     * @param list
     * @return
     */
    List<DictDataSimpleRespVO> convertListSimpleResp(List<DictDataDO> list);

    /**
     * 字典数据分页转Resp分页
     *
     * @param pageResult
     * @return
     */
    PageResult<DictDataRespVO> convertPage(PageResult<DictDataDO> pageResult);

    /**
     * 字典数据DO转Resp
     *
     * @param dictData
     * @return
     */
    DictDataRespVO convertResp(DictDataDO dictData);

    /**
     * 字典数据列表转Resp列表
     *
     * @param list
     * @return
     */
    List<DictDataRespVO> convertListResp(List<DictDataDO> list);

    /**
     * 字典数据列表转小程序列表
     *
     * @param list
     * @return
     */
    List<MiniappDictDataRespVO> convertMiniappListResp(List<DictDataDO> list);
}
