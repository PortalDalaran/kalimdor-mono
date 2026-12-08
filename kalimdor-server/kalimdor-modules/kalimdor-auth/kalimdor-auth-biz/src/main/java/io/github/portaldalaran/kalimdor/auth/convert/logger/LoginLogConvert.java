package io.github.portaldalaran.kalimdor.auth.convert.logger;

import io.github.portaldalaran.kalimdor.auth.api.logger.dto.LoginLogCreateReqDTO;
import io.github.portaldalaran.kalimdor.auth.controller.admin.logger.vo.LoginLogRespVO;
import io.github.portaldalaran.kalimdor.auth.dal.dataobject.logger.LoginLogDO;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface LoginLogConvert {

    LoginLogConvert INSTANCE = Mappers.getMapper(LoginLogConvert.class);

    LoginLogDO convertDTO(LoginLogCreateReqDTO reqDTO);

    /**
     * 转换分页结果
     *
     * @param pageResult
     * @return
     */
    PageResult<LoginLogRespVO> convertPage(PageResult<LoginLogDO> pageResult);

    /**
     * 转换列表
     *
     * @param list
     * @return
     */
    List<LoginLogRespVO> convertRespList(List<LoginLogDO> list);
}
