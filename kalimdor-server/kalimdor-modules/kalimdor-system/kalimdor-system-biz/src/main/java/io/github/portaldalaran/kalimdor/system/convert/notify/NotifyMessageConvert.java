package io.github.portaldalaran.kalimdor.system.convert.notify;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.notify.vo.message.NotifyMessageRespVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.notify.NotifyMessageDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 站内信Convert
 *
 * @author aohee@163.com
 */
@Mapper
public interface NotifyMessageConvert {

    NotifyMessageConvert INSTANCE = Mappers.getMapper(NotifyMessageConvert.class);

    /**
     * 站内信消息DO转换为VO
     *
     * @param message
     * @return
     */
    NotifyMessageRespVO convertResp(NotifyMessageDO message);

    /**
     * 站内信消息分页DO转换为VO
     *
     * @param pageResult
     * @return
     */
    PageResult<NotifyMessageRespVO> convertPage(PageResult<NotifyMessageDO> pageResult);

    /**
     * 站内信消息列表DO转换为VO
     *
     * @param list
     * @return
     */
    List<NotifyMessageRespVO> convertListResp(List<NotifyMessageDO> list);
}
