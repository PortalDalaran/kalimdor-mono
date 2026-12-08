package io.github.portaldalaran.kalimdor.infra.service.config;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.orm.mybatis.dataobject.BaseDO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.paging.*;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.config.ConfigPagingDO;
import io.github.portaldalaran.talons.core.ITalonsService;
import jakarta.validation.Valid;

import java.util.List;

/**
 *
 * 分页查询配置Service接口
 *
 * @author aohee@163.com
 *
 */
public interface ConfigPagingService<T extends BaseDO> extends ITalonsService<T> {

    /**
     * 创建分页查询配置
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long create(@Valid ConfigPagingCreateReqVO createReqVO);


    /**
     * 更新分页查询配置
     *
     * @param updateReqVO 更新信息
     */
    void update(@Valid ConfigPagingUpdateReqVO updateReqVO);

    /**
     * 保存自定义分页查询配置
     * @param saveReqVO
     */
    void saveCustom(@Valid ConfigPagingSaveReqVO saveReqVO);

    /**
     * 删除分页查询配置
     *
     * @param id 编号
     */
    void delete(Long id);

    /**
     * 批量删除分页查询配置
     *
     * @param ids 编号
     */
    boolean deleteBatch(List<Long> ids);

    /**
     * 获得分页查询配置
     *
     * @param id 编号
     * @return 分页查询配置
     */
    ConfigPagingDO get(Long id);

    /**
     * 分页查询配置列表
     *
     * @param ids 编号
     * @return 分页查询配置列表
     */
    List<ConfigPagingDO> getList(List<Long> ids);

    /**
     * 分页查询配置分页
     *
     * @param pageReqVO 分页查询
     * @return 分页查询配置分页
     */
    PageResult<ConfigPagingDO> page(ConfigPagingPageReqVO pageReqVO);

    /**
     * 获得分页查询配置列表,
     *
     * @param queryReqVO 查询条件键值对
     * @return 分页查询配置列表
     */
    List<ConfigPagingDO> getList(ConfigPagingQueryReqVO queryReqVO);

}