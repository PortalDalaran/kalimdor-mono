package io.github.portaldalaran.kalimdor.infra.convert.sms;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.infra.controller.admin.sms.vo.channel.SmsChannelRespVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.sms.vo.channel.SmsChannelSaveReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.sms.vo.channel.SmsChannelSimpleRespVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.sms.SmsChannelDO;
import io.github.portaldalaran.kalimdor.framework.sms.core.property.SmsChannelProperties;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 短信渠道Convert
 *
 * @author aohee@163.com
 */
@Mapper
public interface SmsChannelConvert {

    SmsChannelConvert INSTANCE = Mappers.getMapper(SmsChannelConvert.class);

    /**
     * 将DO转换为ResponseVO
     *
     * @param channel
     * @return
     */
    SmsChannelRespVO convertRespVO(SmsChannelDO channel);

    /**
     * 将DO分页转换为ResponseVO分页
     *
     * @param pageResult
     * @return
     */
    PageResult<SmsChannelRespVO> convertPage(PageResult<SmsChannelDO> pageResult);

    /**
     * 将DO列表转换为ResponseVO列表
     *
     * @param list
     * @return
     */
    List<SmsChannelSimpleRespVO> convertListSimpleRespVO(List<SmsChannelDO> list);

    /**
     * 将CreateReqVO转换为DO
     *
     * @param createReqVO
     * @return
     */
    SmsChannelDO convertDOBySaveReqVO(SmsChannelSaveReqVO createReqVO);

    /**
     * 将DO转换为Properties
     *
     * @param channel
     * @return
     */
    SmsChannelProperties convertProperties(SmsChannelDO channel);
}
