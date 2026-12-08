package io.github.portaldalaran.kalimdor.infra.dal.mysql.logger;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.orm.mybatis.mapper.BaseMapperX;
import io.github.portaldalaran.kalimdor.framework.orm.mybatis.query.LambdaQueryWrapperX;
import io.github.portaldalaran.kalimdor.infra.controller.admin.logger.vo.accesslog.AccessLogPageReqVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.logger.AccessLogDO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;

/**
 * API 访问日志 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface AccessLogMapper extends BaseMapperX<AccessLogDO> {

    default PageResult<AccessLogDO> selectPage(AccessLogPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<AccessLogDO>()
                .eqIfPresent(AccessLogDO::getUserId, reqVO.getUserId())
                .eqIfPresent(AccessLogDO::getUserType, reqVO.getUserType())
                .eqIfPresent(AccessLogDO::getApplicationName, reqVO.getApplicationName())
                .likeIfPresent(AccessLogDO::getRequestUrl, reqVO.getRequestUrl())
                .betweenIfPresent(AccessLogDO::getBeginTime, reqVO.getBeginTime())
                .geIfPresent(AccessLogDO::getDuration, reqVO.getDuration())
                .eqIfPresent(AccessLogDO::getResultCode, reqVO.getResultCode())
                .orderByDesc(AccessLogDO::getId)
        );
    }

    /**
     * 物理删除指定时间之前的日志
     *
     * @param createTime 最大时间
     * @param limit      删除条数，防止一次删除太多
     * @return 删除条数
     */
    @Delete("DELETE FROM infra_api_access_log WHERE create_time < #{createTime} LIMIT #{limit}")
    Integer deleteByCreateTimeLt(@Param("createTime") LocalDateTime createTime, @Param("limit") Integer limit);

}
