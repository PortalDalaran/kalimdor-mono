package io.github.portaldalaran.kalimdor.system.convert.mail;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.mail.vo.template.MailTemplateRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.mail.vo.template.MailTemplateSaveReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.mail.vo.template.MailTemplateSimpleRespVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.mail.MailTemplateDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 邮件日志Convert
 *
 * @author aohee@163.com
 */
@Mapper
public interface MailTemplateConvert {
    MailTemplateConvert INSTANCE = Mappers.getMapper(MailTemplateConvert.class);

    /**
     * 邮件日志DO转Resp
     *
     * @param template
     * @return
     */
    MailTemplateRespVO convertResp(MailTemplateDO template);

    /**
     * 转邮件日志Resp分页
     *
     * @param pageResult
     * @return
     */
    PageResult<MailTemplateRespVO> convertPage(PageResult<MailTemplateDO> pageResult);

    /**
     * 转邮件日志Resp列表
     *
     * @param list
     * @return
     */
    List<MailTemplateSimpleRespVO> convertListSimpleResp(List<MailTemplateDO> list);

    /**
     * @param createReqVO
     * @return
     */
    MailTemplateDO convertDOBySaveReqVO(MailTemplateSaveReqVO createReqVO);
}
