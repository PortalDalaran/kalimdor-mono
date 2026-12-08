package io.github.portaldalaran.kalimdor.system.convert.mail;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.mail.vo.account.MailAccountRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.mail.vo.account.MailAccountSimpleRespVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.mail.MailAccountDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 邮件账号Convert
 *
 * @author aohee@163.com
 */
@Mapper
public interface MailAccountConvert {
    MailAccountConvert INSTANCE = Mappers.getMapper(MailAccountConvert.class);


    /**
     * 邮件账号DO转Resp
     *
     * @param account
     * @return
     */
    MailAccountRespVO convertResp(MailAccountDO account);

    /**
     * 转邮件账号Resp分页
     *
     * @param pageResult
     * @return
     */
    PageResult<MailAccountRespVO> convertPage(PageResult<MailAccountDO> pageResult);

    /**
     * 邮件账号列表转Resp列表
     *
     * @param list
     * @return
     */
    List<MailAccountSimpleRespVO> convertListSimpleResp(List<MailAccountDO> list);
}
