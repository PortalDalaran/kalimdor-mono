package io.github.portaldalaran.kalimdor.infra.service.config.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.paging.*;
import io.github.portaldalaran.kalimdor.infra.convert.config.ConfigPagingConvert;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.config.ConfigPagingDO;
import io.github.portaldalaran.kalimdor.infra.dal.mysql.config.ConfigPagingMapper;
import io.github.portaldalaran.kalimdor.infra.service.config.ConfigPagingService;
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
import static io.github.portaldalaran.kalimdor.infra.constants.ErrorCodeConstants.*;

/**
 *
 * 分页查询配置Service实现类
 *
 * @author aohee@163.com
 *
 */
@Service
@Validated
public class ConfigPagingServiceImpl extends TalonsServiceImpl<ConfigPagingMapper, ConfigPagingDO> implements ConfigPagingService<ConfigPagingDO> {

    @Resource
    private TalonsHelper talonsHelper;

    @Override
    public void checkField(ConfigPagingDO entity) {
        try {
            super.checkField(entity);
        } catch (TalonsUniqueException e) {
            throw exception(UNIQUE_FIELD, e.getMessage(), e.getValue());
        }
    }

    @Override
    public Long create(ConfigPagingCreateReqVO createReqVO) {
        // 插入
        ConfigPagingDO configPaging = ConfigPagingConvert.INSTANCE.convert(createReqVO);
        this.save(configPaging, true);
        // 返回
        return configPaging.getId();
    }


    @Override
    public void update(ConfigPagingUpdateReqVO updateReqVO) {
        // 校验存在
        this.validateConfigPagingExists(updateReqVO.getId());
        // 更新
        ConfigPagingDO updateObj = ConfigPagingConvert.INSTANCE.convert(updateReqVO);
        this.updateById(updateObj, true);
    }

    @Override
    public void saveCustom(ConfigPagingSaveReqVO saveReqVO) {
        if(saveReqVO.getUserId() == null){
            throw exception(CONFIG_PAGING_USER_ID_IS_EMPTY);
        }
        ConfigPagingDO updateObj = ConfigPagingConvert.INSTANCE.convertSaveReqVO(saveReqVO);
        LambdaQueryWrapper<ConfigPagingDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ConfigPagingDO::getUserId, saveReqVO.getUserId());
        queryWrapper.eq(ConfigPagingDO::getModelCode, saveReqVO.getModelCode());
        ConfigPagingDO configPaging = baseMapper.selectOne(queryWrapper);
        if(configPaging != null){
            updateObj.setId(configPaging.getId());
            baseMapper.updateById(updateObj);
        }else {
            baseMapper.insert(updateObj);
        }
    }

    @Override
    public void delete(Long id) {
        // 校验存在
        this.validateConfigPagingExists(id);
        // 删除
        this.removeById(id, true);
    }

    @Override
    public boolean deleteBatch(List<Long> ids) {
        if (this.removeByIds(ids, true)) {
            return true;
        } else {
            throw exception(CONFIG_PAGING_DELETE_BATCH_ERROR);
        }
    }

    private void validateConfigPagingExists(Long id) {
        if (baseMapper.selectById(id) == null) {
            throw exception(CONFIG_PAGING_NOT_EXISTS);
        }
    }

    @Override
    public ConfigPagingDO get(Long id) {
        return this.getById(id, true);
    }

    @Override
    public List<ConfigPagingDO> getList(List<Long> ids) {
        return this.selectBatchIds(ids, true);
    }

    @Override
    public PageResult<ConfigPagingDO> page(ConfigPagingPageReqVO pageReqVO) {
        QueryCriteriaWrapperBuilder<ConfigPagingDO> queryBuilder = new QueryCriteriaWrapperBuilder<ConfigPagingDO>() {
        };
        queryBuilder.build(pageReqVO);

        PageParam pageParam = new PageParam(pageReqVO.getPageNo(), pageReqVO.getPageSize());
        PageResult<ConfigPagingDO> pageResult = baseMapper.selectPage(pageParam, queryBuilder.getQueryWrapper());
        talonsHelper.query(pageResult.getList(), this.getEntityClass(), queryBuilder.getAssociationQueryFields());

        return pageResult;
    }

    @Override
    public List<ConfigPagingDO> getList(ConfigPagingQueryReqVO queryReqVO) {
        QueryCriteriaWrapperBuilder<ConfigPagingDO> queryBuilder = new QueryCriteriaWrapperBuilder<ConfigPagingDO>() {
        };
        queryBuilder.build(queryReqVO);

        List<ConfigPagingDO> result = baseMapper.selectList(queryBuilder.getQueryWrapper());
        talonsHelper.query(result, this.getEntityClass(), queryBuilder.getAssociationQueryFields());

        return result;
    }

}
