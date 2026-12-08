package io.github.portaldalaran.kalimdor.infra.service.area;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.orm.mybatis.dataobject.BaseDO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.district.AreaDistrictCreateReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.district.AreaDistrictPageReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.district.AreaDistrictQueryReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.district.AreaDistrictUpdateReqVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.area.AreaDistrictDO;
import io.github.portaldalaran.talons.core.ITalonsService;
import jakarta.validation.Valid;

import java.util.List;

/**
 *
 * 行政区划Service接口
 *
 * @author aohee@163.com
 *
 */
public interface AreaDistrictService<T extends BaseDO> extends ITalonsService<T> {

    /**
     * 创建行政区划
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long create(@Valid AreaDistrictCreateReqVO createReqVO);


    /**
     * 更新行政区划
     *
     * @param updateReqVO 更新信息
     */
    void update(@Valid AreaDistrictUpdateReqVO updateReqVO);


    /**
     * 删除行政区划
     *
     * @param id 编号
     */
    void delete(Long id);

    /**
     * 批量删除行政区划
     *
     * @param ids 编号
     */
    boolean deleteBatch(List<Long> ids);

    /**
     * 获得行政区划
     *
     * @param id 编号
     * @return 行政区划
     */
    AreaDistrictDO get(Long id);

    /**
     * 行政区划列表
     *
     * @param ids 编号
     * @return 行政区划列表
     */
    List<AreaDistrictDO> getList(List<Long> ids);

    /**
     * 行政区划分页
     *
     * @param pageReqVO 分页查询
     * @return 行政区划分页
     */
    PageResult<AreaDistrictDO> page(AreaDistrictPageReqVO pageReqVO);

    /**
     * 获得行政区划列表,
     *
     * @param queryReqVO 查询条件键值对
     * @return 行政区划列表
     */
    List<AreaDistrictDO> getList(AreaDistrictQueryReqVO queryReqVO);

}