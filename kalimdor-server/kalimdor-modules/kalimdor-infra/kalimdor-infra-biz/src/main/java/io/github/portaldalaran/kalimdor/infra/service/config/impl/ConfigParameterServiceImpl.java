package io.github.portaldalaran.kalimdor.infra.service.config.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.github.portaldalaran.kalimdor.framework.commons.utils.ValidationUtils;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.fio.excel.utils.DictConvertUtils;
import io.github.portaldalaran.kalimdor.framework.fio.excel.utils.ExcelUtils;
import io.github.portaldalaran.kalimdor.framework.fio.excel.vo.ImportExcelRespVO;
import io.github.portaldalaran.kalimdor.framework.fio.excel.vo.ImportExcelResultVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.parameter.*;
import io.github.portaldalaran.kalimdor.infra.convert.config.ConfigParameterConvert;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.config.ConfigParameterDO;
import io.github.portaldalaran.kalimdor.infra.dal.mysql.config.ConfigParameterMapper;
import io.github.portaldalaran.kalimdor.infra.service.config.ConfigParameterService;
import io.github.portaldalaran.talons.core.TalonsHelper;
import io.github.portaldalaran.talons.core.TalonsServiceImpl;
import io.github.portaldalaran.talons.exception.TalonsUniqueException;
import io.github.portaldalaran.taming.mybatisplus.QueryCriteriaWrapperBuilder;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static io.github.portaldalaran.kalimdor.framework.core.constant.ErrorCodeGlobalConstants.UNIQUE_FIELD;
import static io.github.portaldalaran.kalimdor.framework.core.utils.ServiceExceptionUtils.exception;
import static io.github.portaldalaran.kalimdor.framework.fio.excel.utils.ExcelUtils.INSERT_MODE;
import static io.github.portaldalaran.kalimdor.framework.fio.excel.utils.ExcelUtils.OVERRIDE_MODE;
import static io.github.portaldalaran.kalimdor.infra.constants.ErrorCodeConstants.*;

/**
 *
 * 参数配置Service实现类
 *
 * @author admin
 *
 */
@Service
@Validated
public class ConfigParameterServiceImpl extends TalonsServiceImpl<ConfigParameterMapper, ConfigParameterDO> implements ConfigParameterService<ConfigParameterDO> {

    @Resource
    private TalonsHelper talonsHelper;

    @Override
    public void checkField(ConfigParameterDO entity) {
        try {
            super.checkField(entity);
        } catch (TalonsUniqueException e) {
            throw exception(UNIQUE_FIELD, e.getMessage(), e.getValue());
        }
    }

    @Override
    public Long create(ConfigParameterCreateReqVO createReqVO) {
        // 插入
        ConfigParameterDO configParameter = ConfigParameterConvert.INSTANCE.convert(createReqVO);
        this.save(configParameter, true);
        // 返回
        return configParameter.getId();
    }


    @Override
    public void update(ConfigParameterUpdateReqVO updateReqVO) {
        // 校验存在
        this.validateConfigParameterExists(updateReqVO.getId());
        // 更新
        ConfigParameterDO updateObj = ConfigParameterConvert.INSTANCE.convert(updateReqVO);
        this.updateById(updateObj, true);
    }


    @Override
    public void delete(Long id) {
        // 校验存在
        this.validateConfigParameterExists(id);
        // 删除
        this.removeById(id, true);
    }

    @Override
    public boolean deleteBatch(List<Long> ids) {
        if (this.removeByIds(ids, true)) {
            return true;
        } else {
            throw exception(CONFIG_PARAMETER_DELETE_BATCH_ERROR);
        }
    }

    private void validateConfigParameterExists(Long id) {
        if (baseMapper.selectById(id) == null) {
            throw exception(CONFIG_PARAMETER_NOT_EXISTS);
        }
    }

    @Override
    public ConfigParameterDO get(Long id) {
        return this.getById(id, true);
    }

    @Override
    public ConfigParameterDO getConfigByKey(String key) {
        LambdaQueryWrapper<ConfigParameterDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ConfigParameterDO::getConfigKey, key);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public List<ConfigParameterDO> getList(List<Long> ids) {
        return this.selectBatchIds(ids, true);
    }

    @Override
    public PageResult<ConfigParameterDO> page(ConfigParameterPageReqVO pageReqVO) {
        QueryCriteriaWrapperBuilder<ConfigParameterDO> queryBuilder = new QueryCriteriaWrapperBuilder<ConfigParameterDO>() {
        };
        queryBuilder.build(pageReqVO);

        PageParam pageParam = new PageParam(pageReqVO.getPageNo(), pageReqVO.getPageSize());
        PageResult<ConfigParameterDO> pageResult = baseMapper.selectPage(pageParam, queryBuilder.getQueryWrapper());
        talonsHelper.query(pageResult.getList(), this.getEntityClass(), queryBuilder.getAssociationQueryFields());

        return pageResult;
    }

    @Override
    public List<ConfigParameterDO> getList(ConfigParameterQueryReqVO queryReqVO) {
        QueryCriteriaWrapperBuilder<ConfigParameterDO> queryBuilder = new QueryCriteriaWrapperBuilder<ConfigParameterDO>() {
        };
        queryBuilder.build(queryReqVO);

        List<ConfigParameterDO> result = baseMapper.selectList(queryBuilder.getQueryWrapper());
        talonsHelper.query(result, this.getEntityClass(), queryBuilder.getAssociationQueryFields());

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ImportExcelRespVO importExcel(List<ConfigParameterExcelVO> importList, String mode) {
        if (importList == null || importList.isEmpty()) {
            throw exception(CONFIG_PARAMETER_IMPORT_LIST_IS_EMPTY);
        }

        //todo 如果有数据权限
        ImportExcelRespVO importExcelRespVO = ImportExcelRespVO.builder()
                .insertSuccess(new ArrayList<>())
                .updateSuccess(new ArrayList<>())
                .failures(new ArrayList<>()).build();

        List<ConfigParameterDO> entityList = ConfigParameterConvert.INSTANCE.convertImportExcel(importList);
        switch (mode) {
            case INSERT_MODE:
                entityList.forEach(o -> o.setId(null));
                break;
            case OVERRIDE_MODE:
                baseMapper.delete(new QueryWrapper<>());
                entityList.forEach(o -> o.setId(null));
                break;
        }
        List<ConfigParameterDO> saveList = new ArrayList<>();
        for (int i = 0; i < entityList.size(); i++) {
            ConfigParameterDO po = entityList.get(i);
            boolean isSave = Objects.isNull(po.getId());
            boolean isSuccess = true;
            ImportExcelResultVO fail = new ImportExcelResultVO();

            try {
                //todo 如果有关联对象
                DictConvertUtils.fill(po, ConfigParameterExcelVO.class);
                this.checkField(po);
                if (isSave) {
                    ConfigParameterCreateReqVO createReqVO = ConfigParameterConvert.INSTANCE.convertCreateReqVO(po);
                    ValidationUtils.validate(createReqVO);
                } else {
                    ConfigParameterUpdateReqVO updateReqVO = ConfigParameterConvert.INSTANCE.convertUpdateReqVO(po);
                    ValidationUtils.validate(updateReqVO);
                }
                saveList.add(po);
            } catch (Exception e) {
                isSuccess = false;
                fail.setIndex(i + 1);
                fail.setValue(e.getMessage());
            }

            if (isSuccess) {
                ExcelUtils.successResult(importExcelRespVO, new ImportExcelResultVO(i + 1, ""), isSave);
            } else {
                if (fail.getIndex() == 0) {
                    fail.setIndex(i + 1);
                    fail.setValue("未知");
                }
                importExcelRespVO.getFailures().add(fail);
            }
        }

        if (!saveList.isEmpty()) {
            switch (mode) {
                case INSERT_MODE, OVERRIDE_MODE:
                    saveBatch(saveList);
                    break;
                default:
                    saveOrUpdateBatch(saveList);
                    break;
            }
        }
        return importExcelRespVO;
    }
}
