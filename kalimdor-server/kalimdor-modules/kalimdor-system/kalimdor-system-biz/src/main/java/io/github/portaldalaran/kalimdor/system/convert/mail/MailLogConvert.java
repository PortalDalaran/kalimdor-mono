package io.github.portaldalaran.kalimdor.system.convert.mail;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.mail.vo.account.MailAccountSaveReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.mail.vo.log.MailLogRespVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.mail.MailAccountDO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.mail.MailLogDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * 邮件日志Convert
 *
 * @author
 */
@Mapper
public interface MailLogConvert {
    MailLogConvert INSTANCE = Mappers.getMapper(MailLogConvert.class);

    /**
     * 邮件日志DO转Resp
     *
     * @param pageResult
     * @return
     */
    PageResult<MailLogRespVO> convertPage(PageResult<MailLogDO> pageResult);

    /**
     * 邮件日志DO转Resp
     *
     * @param log
     * @return
     */
    MailLogRespVO convertResp(MailLogDO log);

    /**
     * 把createReqVO邮件日志DO
     *
     * @param createReqVO
     * @return
     */
    MailAccountDO convertDOByCreate(MailAccountSaveReqVO createReqVO);

    /***
     * 把updateReqVO邮件日志DO
     * @param updateReqVO
     * @return
     */
    MailAccountDO convertDOByUpdate(MailAccountSaveReqVO updateReqVO);
}
