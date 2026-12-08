package io.github.portaldalaran.kalimdor.infra.service.area.impl;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.street.AreaStreetCreateReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.street.AreaStreetPageReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.street.AreaStreetQueryReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.street.AreaStreetUpdateReqVO;
import io.github.portaldalaran.kalimdor.infra.convert.area.AreaStreetConvert;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.area.AreaStreetDO;
import io.github.portaldalaran.kalimdor.infra.dal.mysql.area.AreaStreetMapper;
import io.github.portaldalaran.kalimdor.infra.service.area.AreaStreetService;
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
import static io.github.portaldalaran.kalimdor.infra.constants.ErrorCodeConstants.AREA_STREET_DELETE_BATCH_ERROR;
import static io.github.portaldalaran.kalimdor.infra.constants.ErrorCodeConstants.AREA_STREET_NOT_EXISTS;

/**
 *
 * 街道社区Service实现类
 *
 * @author aohee@163.com
 *
 */
@Service
@Validated
public class AreaStreetServiceImpl extends TalonsServiceImpl<AreaStreetMapper, AreaStreetDO> implements AreaStreetService<AreaStreetDO> {

    @Resource
    private TalonsHelper talonsHelper;

    @Override
    public void checkField(AreaStreetDO entity) {
        try {
            super.checkField(entity);
        } catch (TalonsUniqueException e) {
            throw exception(UNIQUE_FIELD, e.getMessage(), e.getValue());
        }
    }

    @Override
    public Long create(AreaStreetCreateReqVO createReqVO) {
        // 插入
        AreaStreetDO areaStreet = AreaStreetConvert.INSTANCE.convert(createReqVO);
        this.save(areaStreet, true);
        // 返回
        return areaStreet.getId();
    }


    @Override
    public void update(AreaStreetUpdateReqVO updateReqVO) {
        // 校验存在
        this.validateAreaStreetExists(updateReqVO.getId());
        // 更新
        AreaStreetDO updateObj = AreaStreetConvert.INSTANCE.convert(updateReqVO);
        this.updateById(updateObj, true);
    }


    @Override
    public void delete(Long id) {
        // 校验存在
        this.validateAreaStreetExists(id);
        // 删除
        this.removeById(id, true);
    }

    @Override
    public boolean deleteBatch(List<Long> ids) {
        if (this.removeByIds(ids, true)) {
            return true;
        } else {
            throw exception(AREA_STREET_DELETE_BATCH_ERROR);
        }
    }

    private void validateAreaStreetExists(Long id) {
        if (baseMapper.selectById(id) == null) {
            throw exception(AREA_STREET_NOT_EXISTS);
        }
    }

    @Override
    public AreaStreetDO get(Long id) {
        return this.getById(id, true);
    }

    @Override
    public List<AreaStreetDO> getList(List<Long> ids) {
        return this.selectBatchIds(ids, true);
    }

    @Override
    public PageResult<AreaStreetDO> page(AreaStreetPageReqVO pageReqVO) {
        QueryCriteriaWrapperBuilder<AreaStreetDO> queryBuilder = new QueryCriteriaWrapperBuilder<AreaStreetDO>() {
        };
        queryBuilder.build(pageReqVO);

        PageParam pageParam = new PageParam(pageReqVO.getPageNo(), pageReqVO.getPageSize());
        PageResult<AreaStreetDO> pageResult = baseMapper.selectPage(pageParam, queryBuilder.getQueryWrapper());
        talonsHelper.query(pageResult.getList(), this.getEntityClass(), queryBuilder.getAssociationQueryFields());

        return pageResult;
    }

    @Override
    public List<AreaStreetDO> getList(AreaStreetQueryReqVO queryReqVO) {
        QueryCriteriaWrapperBuilder<AreaStreetDO> queryBuilder = new QueryCriteriaWrapperBuilder<AreaStreetDO>() {
        };
        queryBuilder.build(queryReqVO);

        List<AreaStreetDO> result = baseMapper.selectList(queryBuilder.getQueryWrapper());
        talonsHelper.query(result, this.getEntityClass(), queryBuilder.getAssociationQueryFields());

        return result;
    }

}
