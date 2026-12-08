package io.github.portaldalaran.kalimdor.system.controller.admin.dept;

import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.framework.fio.excel.utils.ExcelUtils;
import io.github.portaldalaran.kalimdor.system.controller.admin.dept.vo.post.PostPageReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.dept.vo.post.PostRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.dept.vo.post.PostSaveReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.dept.vo.post.PostSimpleRespVO;
import io.github.portaldalaran.kalimdor.system.convert.dept.PostConvert;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.dept.PostDO;
import io.github.portaldalaran.kalimdor.system.service.dept.PostService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import static io.github.portaldalaran.kalimdor.framework.core.pojo.CommonResult.success;

/**
 * 管理后台-岗位
 *
 * @author aohee@163.com
 */
@RestController
@RequestMapping("/system/post")
@Validated
public class PostController {

    @Resource
    private PostService postService;

    /**
     * 创建岗位
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    @PostMapping("/create")
    @PreAuthorize("@ss.hasPermission('system:post:create')")
    public CommonResult<Long> createPost(@Valid @RequestBody PostSaveReqVO createReqVO) {
        Long postId = postService.createPost(createReqVO);
        return success(postId);
    }

    /**
     * 修改岗位
     *
     * @param updateReqVO 更新信息
     * @return 是否成功
     */
    @PutMapping("/update")
    @PreAuthorize("@ss.hasPermission('system:post:update')")
    public CommonResult<Boolean> updatePost(@Valid @RequestBody PostSaveReqVO updateReqVO) {
        postService.updatePost(updateReqVO);
        return success(true);
    }

    /**
     * 删除岗位
     *
     * @param id 编号
     * @return 是否成功
     * @apiNote 必填
     */
    @DeleteMapping("/delete")
    @PreAuthorize("@ss.hasPermission('system:post:delete')")
    public CommonResult<Boolean> deletePost(@RequestParam("id") Long id) {
        postService.deletePost(id);
        return success(true);
    }

    /**
     * 获得岗位信息
     *
     * @param id 编号
     * @return 岗位信息
     * @apiNote 必填
     */
    @GetMapping(value = "/get")
    @PreAuthorize("@ss.hasAnyPermissions('system:post:query','common:query')")
    public CommonResult<PostRespVO> getPost(@RequestParam("id") Long id) {
        PostDO post = postService.getPost(id);
        PostRespVO respVO = PostConvert.INSTANCE.convertResp(post);
        return success(respVO);
    }

    /**
     * 获取岗位全列表
     * 只包含被开启的岗位，主要用于前端的下拉选项
     *
     * @return 岗位精简信息列表
     */
    @GetMapping(value = {"/list-all-simple", "simple-list"})
    @PreAuthorize("@ss.hasAnyPermissions('system:post:query','common:query')")
    public CommonResult<List<PostSimpleRespVO>> getSimplePostList() {
        // 获得岗位列表，只要开启状态的
        List<PostDO> list = postService.getPostList(null, Collections.singleton(CommonStatusEnum.ENABLE.getCode()));
        // 排序后，返回给前端
        list.sort(Comparator.comparing(PostDO::getSort));
        List<PostSimpleRespVO> result = PostConvert.INSTANCE.convertListSimpleResp(list);
        return success(result);
    }

    /**
     * 获得岗位分页列表
     *
     * @param pageReqVO 分页查询
     * @return 岗位分页列表
     */
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('system:post:query')")
    public CommonResult<PageResult<PostRespVO>> getPostPage(@Validated PostPageReqVO pageReqVO) {
        PageResult<PostDO> pageResult = postService.getPostPage(pageReqVO);
        PageResult<PostRespVO> result = PostConvert.INSTANCE.convertPage(pageResult);
        return success(result);
    }

    /**
     * 岗位管理导出
     *
     * @param response 响应对象
     * @param reqVO    查询条件
     * @throws IOException IO异常
     */
    @GetMapping("/export")
    @PreAuthorize("@ss.hasPermission('system:post:export')")
    public void export(HttpServletResponse response, @Validated PostPageReqVO reqVO) throws IOException {
        reqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<PostDO> list = postService.getPostPage(reqVO).getList();

        List<PostRespVO> result = PostConvert.INSTANCE.convertListResp(list);
        // 输出
        ExcelUtils.write(response, "岗位数据.xls", "岗位列表", PostRespVO.class, result);
    }
}
