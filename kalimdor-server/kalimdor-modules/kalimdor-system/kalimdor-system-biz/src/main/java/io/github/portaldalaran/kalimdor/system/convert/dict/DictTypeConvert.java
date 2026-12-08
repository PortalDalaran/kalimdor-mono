package io.github.portaldalaran.kalimdor.system.convert.dict;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.dict.vo.type.DictTypeRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.dict.vo.type.DictTypeSimpleRespVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.dict.DictTypeDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 字典类型Convert
 *
 * @author aohee@163.com
 */
@Mapper
public interface DictTypeConvert {

    DictTypeConvert INSTANCE = Mappers.getMapper(DictTypeConvert.class);

    /**
     * 字典类型列表转精简列表
     *
     * @param list
     * @return
     */
    List<DictTypeSimpleRespVO> convertListSimpleResp(List<DictTypeDO> list);

    /**
     * 字典类型分页转Resp分页
     *
     * @param pageResult
     * @return
     */
    PageResult<DictTypeRespVO> convertPage(PageResult<DictTypeDO> pageResult);

    /**
     * 字典类型DO转Resp
     *
     * @param typeDO
     * @return
     */
    DictTypeRespVO convertResp(DictTypeDO typeDO);

    /**
     * 字典类型列表转Resp列表
     *
     * @param list
     * @return
     */
    List<DictTypeRespVO> convertListResp(List<DictTypeDO> list);
}
