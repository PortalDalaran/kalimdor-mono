package io.github.portaldalaran.kalimdor.sample.service.sample;

import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.orm.mybatis.query.LambdaQueryWrapperX;
import io.github.portaldalaran.kalimdor.sample.controller.admin.sample.vo.SampleItemPageReqVO;
import io.github.portaldalaran.kalimdor.sample.controller.admin.sample.vo.SampleItemSaveReqVO;
import io.github.portaldalaran.kalimdor.sample.convert.sample.SampleItemConvert;
import io.github.portaldalaran.kalimdor.sample.dal.dataobject.sample.SampleItemDO;
import io.github.portaldalaran.kalimdor.sample.dal.mysql.sample.SampleItemMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static io.github.portaldalaran.kalimdor.framework.core.utils.ServiceExceptionUtils.exception;
import static io.github.portaldalaran.kalimdor.sample.constants.ErrorCodeConstants.SAMPLE_ITEM_NOT_EXISTS;

/**
 * 示例内容 Service 实现
 *
 * @author aohee@163.com
 */
@Service
@Validated
public class SampleItemServiceImpl implements SampleItemService {

    @Resource
    private SampleItemMapper sampleItemMapper;

    @Override
    public Long createSampleItem(SampleItemSaveReqVO createReqVO) {
        SampleItemDO item = SampleItemConvert.INSTANCE.convertDOBySaveReqVO(createReqVO);
        if (item.getSort() == null) {
            item.setSort(0);
        }
        sampleItemMapper.insert(item);
        return item.getId();
    }

    @Override
    public void updateSampleItem(SampleItemSaveReqVO updateReqVO) {
        validateExists(updateReqVO.getId());
        SampleItemDO updateObj = SampleItemConvert.INSTANCE.convertDOBySaveReqVO(updateReqVO);
        sampleItemMapper.updateById(updateObj);
    }

    @Override
    public void deleteSampleItem(Long id) {
        validateExists(id);
        sampleItemMapper.deleteById(id);
    }

    @Override
    public SampleItemDO getSampleItem(Long id) {
        return sampleItemMapper.selectById(id);
    }

    @Override
    public PageResult<SampleItemDO> getSampleItemPage(SampleItemPageReqVO pageReqVO) {
        return sampleItemMapper.selectPage(pageReqVO);
    }

    @Override
    public List<SampleItemDO> getPublishedList(Integer limit) {
        int size = limit == null || limit <= 0 ? 20 : Math.min(limit, 100);
        return sampleItemMapper.selectList(new LambdaQueryWrapperX<SampleItemDO>()
                .eq(SampleItemDO::getStatus, CommonStatusEnum.ENABLE.getCode())
                .orderByAsc(SampleItemDO::getSort)
                .orderByDesc(SampleItemDO::getId)
                .last("LIMIT " + size));
    }

    private void validateExists(Long id) {
        if (id == null || sampleItemMapper.selectById(id) == null) {
            throw exception(SAMPLE_ITEM_NOT_EXISTS);
        }
    }
}
