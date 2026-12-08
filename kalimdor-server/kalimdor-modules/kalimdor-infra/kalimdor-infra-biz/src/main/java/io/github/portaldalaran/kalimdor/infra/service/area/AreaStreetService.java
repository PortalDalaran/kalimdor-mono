package io.github.portaldalaran.kalimdor.infra.service.area;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.orm.mybatis.dataobject.BaseDO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.street.AreaStreetCreateReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.street.AreaStreetPageReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.street.AreaStreetQueryReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.area.vo.street.AreaStreetUpdateReqVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.area.AreaStreetDO;
import io.github.portaldalaran.talons.core.ITalonsService;
import jakarta.validation.Valid;

import java.util.List;

/**
 *
 * 街道社区Service接口
 *
 * @author aohee@163.com
 *
 */
public interface AreaStreetService<T extends BaseDO> extends ITalonsService<T> {

    /**
     * 创建街道社区
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long create(@Valid AreaStreetCreateReqVO createReqVO);


    /**
     * 更新街道社区
     *
     * @param updateReqVO 更新信息
     */
    void update(@Valid AreaStreetUpdateReqVO updateReqVO);


    /**
     * 删除街道社区
     *
     * @param id 编号
     */
    void delete(Long id);

    /**
     * 批量删除街道社区
     *
     * @param ids 编号
     */
    boolean deleteBatch(List<Long> ids);

    /**
     * 获得街道社区
     *
     * @param id 编号
     * @return 街道社区
     */
    AreaStreetDO get(Long id);

    /**
     * 街道社区列表
     *
     * @param ids 编号
     * @return 街道社区列表
     */
    List<AreaStreetDO> getList(List<Long> ids);

    /**
     * 街道社区分页
     *
     * @param pageReqVO 分页查询
     * @return 街道社区分页
     */
    PageResult<AreaStreetDO> page(AreaStreetPageReqVO pageReqVO);

    /**
     * 获得街道社区列表,
     *
     * @param queryReqVO 查询条件键值对
     * @return 街道社区列表
     */
    List<AreaStreetDO> getList(AreaStreetQueryReqVO queryReqVO);

}