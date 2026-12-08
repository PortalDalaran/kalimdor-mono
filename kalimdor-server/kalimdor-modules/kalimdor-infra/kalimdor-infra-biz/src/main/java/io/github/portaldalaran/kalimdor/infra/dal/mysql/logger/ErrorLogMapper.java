package io.github.portaldalaran.kalimdor.infra.dal.mysql.logger;


import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.orm.mybatis.mapper.BaseMapperX;
import io.github.portaldalaran.kalimdor.framework.orm.mybatis.query.LambdaQueryWrapperX;
import io.github.portaldalaran.kalimdor.infra.controller.admin.logger.vo.errorlog.ErrorLogPageReqVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.logger.ErrorLogDO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;

/**
 * API 错误日志 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface ErrorLogMapper extends BaseMapperX<ErrorLogDO> {

    default PageResult<ErrorLogDO> selectPage(ErrorLogPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ErrorLogDO>()
                .eqIfPresent(ErrorLogDO::getUserId, reqVO.getUserId())
                .eqIfPresent(ErrorLogDO::getUserType, reqVO.getUserType())
                .eqIfPresent(ErrorLogDO::getApplicationName, reqVO.getApplicationName())
                .likeIfPresent(ErrorLogDO::getRequestUrl, reqVO.getRequestUrl())
                .betweenIfPresent(ErrorLogDO::getExceptionTime, reqVO.getExceptionTime())
                .eqIfPresent(ErrorLogDO::getProcessStatus, reqVO.getProcessStatus())
                .orderByDesc(ErrorLogDO::getId)
        );
    }

    /**
     * 物理删除指定时间之前的日志
     *
     * @param createTime 最大时间
     * @param limit      删除条数，防止一次删除太多
     * @return 删除条数
     */
    @Delete("DELETE FROM infra_api_error_log WHERE create_time < #{createTime} LIMIT #{limit}")
    Integer deleteByCreateTimeLt(@Param("createTime") LocalDateTime createTime, @Param("limit") Integer limit);

}
