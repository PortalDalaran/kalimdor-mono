package io.github.portaldalaran.kalimdor.sample.service.sample;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.sample.controller.admin.sample.vo.SampleItemPageReqVO;
import io.github.portaldalaran.kalimdor.sample.controller.admin.sample.vo.SampleItemSaveReqVO;
import io.github.portaldalaran.kalimdor.sample.dal.dataobject.sample.SampleItemDO;

import java.util.List;

/**
 * 示例内容 Service
 *
 * @author aohee@163.com
 */
public interface SampleItemService {

    /** 创建示例内容 */
    Long createSampleItem(SampleItemSaveReqVO createReqVO);

    /** 更新示例内容 */
    void updateSampleItem(SampleItemSaveReqVO updateReqVO);

    /** 删除示例内容 */
    void deleteSampleItem(Long id);

    /** 获得示例内容 */
    SampleItemDO getSampleItem(Long id);

    /** 分页 */
    PageResult<SampleItemDO> getSampleItemPage(SampleItemPageReqVO pageReqVO);

    /** 小程序已发布列表 */
    List<SampleItemDO> getPublishedList(Integer limit);
}
