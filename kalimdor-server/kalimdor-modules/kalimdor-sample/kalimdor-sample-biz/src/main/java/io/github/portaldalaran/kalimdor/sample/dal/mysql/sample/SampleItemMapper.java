package io.github.portaldalaran.kalimdor.sample.dal.mysql.sample;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.orm.mybatis.mapper.BaseMapperX;
import io.github.portaldalaran.kalimdor.framework.orm.mybatis.query.LambdaQueryWrapperX;
import io.github.portaldalaran.kalimdor.sample.controller.admin.sample.vo.SampleItemPageReqVO;
import io.github.portaldalaran.kalimdor.sample.dal.dataobject.sample.SampleItemDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 示例内容 Mapper
 *
 * @author aohee@163.com
 */
@Mapper
public interface SampleItemMapper extends BaseMapperX<SampleItemDO> {

    default PageResult<SampleItemDO> selectPage(SampleItemPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SampleItemDO>()
                .likeIfPresent(SampleItemDO::getTitle, reqVO.getTitle())
                .eqIfPresent(SampleItemDO::getStatus, reqVO.getStatus())
                .orderByAsc(SampleItemDO::getSort)
                .orderByDesc(SampleItemDO::getId));
    }
}
