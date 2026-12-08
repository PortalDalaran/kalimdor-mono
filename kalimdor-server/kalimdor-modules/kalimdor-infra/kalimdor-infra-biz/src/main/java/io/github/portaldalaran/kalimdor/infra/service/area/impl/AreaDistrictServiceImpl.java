package io.github.portaldalaran.kalimdor.infra.service.area.impl;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.district.AreaDistrictCreateReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.district.AreaDistrictPageReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.district.AreaDistrictQueryReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.district.AreaDistrictUpdateReqVO;
import io.github.portaldalaran.kalimdor.infra.convert.area.AreaDistrictConvert;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.area.AreaDistrictDO;
import io.github.portaldalaran.kalimdor.infra.dal.mysql.area.AreaDistrictMapper;
import io.github.portaldalaran.kalimdor.infra.service.area.AreaDistrictService;
import io.github.portaldalaran.talons.core.TalonsHelper;
import io.github.portaldalaran.talons.core.TalonsServiceImpl;
import io.github.portaldalaran.talons.exception.TalonsUniqueException;
import io.github.portaldalaran.taming.mybatisplus.QueryCriteriaWrapperBuilder;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static io.github.portaldalaran.kalimdor.framework.core.constant.ErrorCodeGlobalConstants.UNIQUE_FIELD;
import static io.github.portaldalaran.kalimdor.framework.core.utils.ServiceExceptionUtils.exception;
import static io.github.portaldalaran.kalimdor.infra.constants.ErrorCodeConstants.AREA_DISTRICT_DELETE_BATCH_ERROR;
import static io.github.portaldalaran.kalimdor.infra.constants.ErrorCodeConstants.AREA_DISTRICT_NOT_EXISTS;

/**
 *
 * 行政区划Service实现类
 *
 * @author aohee@163.com
 *
 */
@Service
@Validated
public class AreaDistrictServiceImpl extends TalonsServiceImpl<AreaDistrictMapper, AreaDistrictDO> implements AreaDistrictService<AreaDistrictDO> {

    @Resource
    private TalonsHelper talonsHelper;

    @Override
    public void checkField(AreaDistrictDO entity) {
        try {
            super.checkField(entity);
        } catch (TalonsUniqueException e) {
            throw exception(UNIQUE_FIELD, e.getMessage(), e.getValue());
        }
    }

    @Override
    public Long create(AreaDistrictCreateReqVO createReqVO) {
        // 插入
        AreaDistrictDO areaDistrict = AreaDistrictConvert.INSTANCE.convert(createReqVO);
        this.save(areaDistrict, true);
        // 返回
        return areaDistrict.getId();
    }


    @Override
    public void update(AreaDistrictUpdateReqVO updateReqVO) {
        // 校验存在
        this.validateAreaDistrictExists(updateReqVO.getId());
        // 更新
        AreaDistrictDO updateObj = AreaDistrictConvert.INSTANCE.convert(updateReqVO);
        this.updateById(updateObj, true);
    }


    @Override
    public void delete(Long id) {
        // 校验存在
        this.validateAreaDistrictExists(id);
        // 删除
        this.removeById(id, true);
    }

    @Override
    public boolean deleteBatch(List<Long> ids) {
        if (this.removeByIds(ids, true)) {
            return true;
        } else {
            throw exception(AREA_DISTRICT_DELETE_BATCH_ERROR);
        }
    }

    private void validateAreaDistrictExists(Long id) {
        if (baseMapper.selectById(id) == null) {
            throw exception(AREA_DISTRICT_NOT_EXISTS);
        }
    }

    @Override
    public AreaDistrictDO get(Long id) {
        return this.getById(id, true);
    }

    @Override
    public List<AreaDistrictDO> getList(List<Long> ids) {
        return this.selectBatchIds(ids, true);
    }

    @Override
    public PageResult<AreaDistrictDO> page(AreaDistrictPageReqVO pageReqVO) {
        QueryCriteriaWrapperBuilder<AreaDistrictDO> queryBuilder = new QueryCriteriaWrapperBuilder<AreaDistrictDO>() {
        };
        queryBuilder.build(pageReqVO);

        PageParam pageParam = new PageParam(pageReqVO.getPageNo(), pageReqVO.getPageSize());
        PageResult<AreaDistrictDO> pageResult = baseMapper.selectPage(pageParam, queryBuilder.getQueryWrapper());
        talonsHelper.query(pageResult.getList(), this.getEntityClass(), queryBuilder.getAssociationQueryFields());

        return pageResult;
    }

    @Override
    public List<AreaDistrictDO> getList(AreaDistrictQueryReqVO queryReqVO) {
        QueryCriteriaWrapperBuilder<AreaDistrictDO> queryBuilder = new QueryCriteriaWrapperBuilder<AreaDistrictDO>() {
        };
        queryBuilder.build(queryReqVO);

        List<AreaDistrictDO> result = baseMapper.selectList(queryBuilder.getQueryWrapper());
        talonsHelper.query(result, this.getEntityClass(), queryBuilder.getAssociationQueryFields());

        return result;
    }

}
