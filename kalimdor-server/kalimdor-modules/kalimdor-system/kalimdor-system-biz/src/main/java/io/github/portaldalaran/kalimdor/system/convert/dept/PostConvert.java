package io.github.portaldalaran.kalimdor.system.convert.dept;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.api.dept.dto.PostRespDTO;
import io.github.portaldalaran.kalimdor.system.controller.admin.dept.vo.post.PostRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.dept.vo.post.PostSaveReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.dept.vo.post.PostSimpleRespVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.dept.PostDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 岗位Convert
 *
 * @author aohee@163.com
 */
@Mapper
public interface PostConvert {

    PostConvert INSTANCE = Mappers.getMapper(PostConvert.class);

    /**
     * 转换为响应对象
     *
     * @param list
     * @return
     */
    List<PostRespDTO> convertListRespDTO(List<PostDO> list);

    /**
     * 转换为响应对象
     *
     * @param post
     * @return
     */
    PostRespVO convertResp(PostDO post);

    /**
     * 转换为响应对象
     *
     * @param list
     * @return
     */
    List<PostSimpleRespVO> convertListSimpleResp(List<PostDO> list);

    /**
     * 转换为响应对象
     *
     * @param pageResult
     * @return
     */
    PageResult<PostRespVO> convertPage(PageResult<PostDO> pageResult);

    /**
     * 转换为响应对象
     *
     * @param list
     * @return
     */
    List<PostRespVO> convertListResp(List<PostDO> list);

    /**
     * 转换为响应对象
     *
     * @param createReqVO
     * @return
     */
    PostDO convertByCreate(PostSaveReqVO createReqVO);

    /**
     * 转换为响应对象
     *
     * @param updateReqVO
     * @return
     */
    PostDO convertByUpdate(PostSaveReqVO updateReqVO);
}
