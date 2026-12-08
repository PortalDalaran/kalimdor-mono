package io.github.portaldalaran.kalimdor.infra.service.config;

import java.util.*;
import jakarta.validation.*;

import io.github.portaldalaran.talons.core.ITalonsService;
import io.github.portaldalaran.kalimdor.framework.orm.mybatis.dataobject.BaseDO;

import io.github.portaldalaran.kalimdor.infra.controller.admin.config.vo.parameter.*;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.config.ConfigParameterDO;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.fio.excel.vo.ImportExcelRespVO;

/**
 *
 * 参数配置Service接口
 * @author admin
 *
 */
public interface ConfigParameterService <T extends BaseDO> extends ITalonsService<T> {

    /**
     * 创建参数配置
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long create(@Valid ConfigParameterCreateReqVO createReqVO);


    /**
     * 更新参数配置
     *
     * @param updateReqVO 更新信息
     */
    void update(@Valid ConfigParameterUpdateReqVO updateReqVO);


    /**
     * 删除参数配置
     *
     * @param id 编号
     */
    void delete(Long id);

    /**
    * 批量删除参数配置
    *
    * @param ids 编号
    */
    boolean deleteBatch(List<Long> ids);

    /**
     * 获得参数配置
     *
     * @param id 编号
     * @return 参数配置
     */
    ConfigParameterDO get(Long id);

    /**
     * 根据参数键名查询参数配置
     * @param key
     * @return
     */
    ConfigParameterDO getConfigByKey(String key);

    /**
     * 参数配置列表
     *
     * @param ids 编号
     * @return 参数配置列表
     */
    List<ConfigParameterDO> getList(List<Long> ids);

    /**
     * 参数配置分页
     *
     * @param pageReqVO 分页查询
     * @return 参数配置分页
     */
    PageResult<ConfigParameterDO> page(ConfigParameterPageReqVO pageReqVO);

    /**
    * 获得参数配置列表,
    *
    * @param queryReqVO 查询条件键值对
    * @return 参数配置列表
    */
    List<ConfigParameterDO> getList(ConfigParameterQueryReqVO queryReqVO);

    /**
    * 批量导入参数配置 excel
    *
    * @param importList     导入参数配置列表
    * @param mode 数据处理模式
    * @return 导入结果
    */
    ImportExcelRespVO importExcel(List<ConfigParameterExcelVO> importList, String mode);

}