package io.github.portaldalaran.kalimdor.infra.convert.sms;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.infra.controller.admin.sms.vo.log.SmsLogRespVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.sms.SmsLogDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 短信日志 Convert
 *
 * @author aohee@163.com
 */
@Mapper
public interface SmsLogConvert {

    SmsLogConvert INSTANCE = Mappers.getMapper(SmsLogConvert.class);

    /**
     * 将DO转换为ResponseVO
     *
     * @param logDO
     * @return
     */
    SmsLogRespVO convertRespVO(SmsLogDO logDO);

    /**
     * 将DO分页转换为ResponseVO分页
     *
     * @param pageResult
     * @return
     */
    PageResult<SmsLogRespVO> convertPage(PageResult<SmsLogDO> pageResult);

    /**
     * 将DO列表转换为ResponseVO列表
     *
     * @param list
     * @return
     */
    List<SmsLogRespVO> convertListRespVO(List<SmsLogDO> list);
}
