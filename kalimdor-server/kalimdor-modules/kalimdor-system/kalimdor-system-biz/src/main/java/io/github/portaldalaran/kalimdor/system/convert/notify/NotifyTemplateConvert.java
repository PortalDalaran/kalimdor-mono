package io.github.portaldalaran.kalimdor.system.convert.notify;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.notify.vo.template.NotifyTemplateRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.notify.vo.template.NotifyTemplateSaveReqVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.notify.NotifyTemplateDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 站内信模版Convert
 *
 * @author aohee@163.com
 */
@Mapper
public interface NotifyTemplateConvert {

    NotifyTemplateConvert INSTANCE = Mappers.getMapper(NotifyTemplateConvert.class);

    /**
     * 站内信模版DO转换为VO
     *
     * @param message
     * @return
     */
    NotifyTemplateRespVO convertResp(NotifyTemplateDO message);

    /**
     * 站内信模版分页DO转换为VO
     *
     * @param pageResult
     * @return
     */
    PageResult<NotifyTemplateRespVO> convertPage(PageResult<NotifyTemplateDO> pageResult);

    /**
     * 站内信模版列表DO转换为VO
     *
     * @param list
     * @return
     */
    List<NotifyTemplateRespVO> convertListResp(List<NotifyTemplateDO> list);

    /**
     * 站内信模版创建VO转换为DO
     *
     * @param createReqVO
     * @return
     */
    NotifyTemplateDO convertDOBySaveReqVO(NotifyTemplateSaveReqVO createReqVO);

}
