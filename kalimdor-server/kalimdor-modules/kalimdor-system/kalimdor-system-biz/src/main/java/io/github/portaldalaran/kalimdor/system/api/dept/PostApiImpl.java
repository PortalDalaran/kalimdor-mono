package io.github.portaldalaran.kalimdor.system.api.dept;

import io.github.portaldalaran.kalimdor.system.api.dept.dto.PostRespDTO;
import io.github.portaldalaran.kalimdor.system.convert.dept.PostConvert;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.dept.PostDO;
import io.github.portaldalaran.kalimdor.system.service.dept.PostService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 岗位 API 实现类
 *
 * @author 芋道源码
 */
@Service
public class PostApiImpl implements PostApi {

    @Resource
    private PostService postService;

    @Override
    public void validPostList(Collection<Long> ids) {
        postService.validatePostList(ids);
    }

    @Override
    public List<PostRespDTO> getPostList(Collection<Long> ids) {
        List<PostDO> list = postService.getPostList(ids);
        return PostConvert.INSTANCE.convertListRespDTO(list);
    }

}
