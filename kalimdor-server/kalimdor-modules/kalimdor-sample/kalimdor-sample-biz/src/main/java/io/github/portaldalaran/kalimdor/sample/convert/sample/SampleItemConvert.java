package io.github.portaldalaran.kalimdor.sample.convert.sample;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.sample.controller.admin.sample.vo.SampleItemRespVO;
import io.github.portaldalaran.kalimdor.sample.controller.admin.sample.vo.SampleItemSaveReqVO;
import io.github.portaldalaran.kalimdor.sample.controller.miniapp.sample.vo.SampleItemMiniappRespVO;
import io.github.portaldalaran.kalimdor.sample.dal.dataobject.sample.SampleItemDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 示例内容 Convert
 *
 * @author aohee@163.com
 */
@Mapper
public interface SampleItemConvert {

    SampleItemConvert INSTANCE = Mappers.getMapper(SampleItemConvert.class);

    SampleItemDO convertDOBySaveReqVO(SampleItemSaveReqVO reqVO);

    SampleItemRespVO convertResp(SampleItemDO bean);

    PageResult<SampleItemRespVO> convertPage(PageResult<SampleItemDO> page);

    SampleItemMiniappRespVO convertMiniapp(SampleItemDO bean);

    List<SampleItemMiniappRespVO> convertMiniappList(List<SampleItemDO> list);
}
