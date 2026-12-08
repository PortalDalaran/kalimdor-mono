package io.github.portaldalaran.kalimdor.system.convert.notice;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.notice.vo.NoticeRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.notice.vo.NoticeSaveReqVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.notice.NoticeDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * 字典数据Convert
 *
 * @author aohee@163.com
 */
@Mapper
public interface NoticeConvert {

    NoticeConvert INSTANCE = Mappers.getMapper(NoticeConvert.class);

    /**
     * 通知公告分页转Resp分页
     *
     * @param pageResult
     * @return
     */
    PageResult<NoticeRespVO> convertPage(PageResult<NoticeDO> pageResult);

    /**
     * 通知公告转Resp
     *
     * @param notice
     * @return
     */
    NoticeRespVO convertResp(NoticeDO notice);

    /**
     * 通知公告创建转DO
     *
     * @param createReqVO
     * @return
     */
    NoticeDO convertDOBySaveReqVO(NoticeSaveReqVO createReqVO);

}
