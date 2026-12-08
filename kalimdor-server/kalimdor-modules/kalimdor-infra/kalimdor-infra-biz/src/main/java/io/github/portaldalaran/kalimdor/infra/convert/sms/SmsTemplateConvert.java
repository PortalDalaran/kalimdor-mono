package io.github.portaldalaran.kalimdor.infra.convert.sms;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.infra.controller.admin.sms.vo.template.SmsTemplateRespVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.sms.vo.template.SmsTemplateSaveReqVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.sms.SmsTemplateDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 短信模板Convert
 *
 * @author aohee@163.com
 */
@Mapper
public interface SmsTemplateConvert {

    SmsTemplateConvert INSTANCE = Mappers.getMapper(SmsTemplateConvert.class);

    /**
     * 将DO转换为ResponseVO
     *
     * @param logDO
     * @return
     */
    SmsTemplateRespVO convertRespVO(SmsTemplateDO logDO);

    /**
     * 将DO分页转换为ResponseVO分页
     *
     * @param pageResult
     * @return
     */
    PageResult<SmsTemplateRespVO> convertPage(PageResult<SmsTemplateDO> pageResult);

    /**
     * 将DO列表转换为ResponseVO列表
     *
     * @param list
     * @return
     */
    List<SmsTemplateRespVO> convertListRespVO(List<SmsTemplateDO> list);

    /**
     * 将CreateReqVO转换为DO
     *
     * @param createReqVO
     * @return
     */
    SmsTemplateDO convertDOBySaveReqVO(SmsTemplateSaveReqVO createReqVO);
}
