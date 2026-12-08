package io.github.portaldalaran.kalimdor.system.controller.admin.dept;

import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.dept.vo.post.PostPageReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.dept.vo.post.PostSaveReqVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.dept.PostDO;
import io.github.portaldalaran.kalimdor.system.service.dept.PostService;
import io.github.portaldalaran.kalimdor.system.support.MockMvcTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MvcResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link PostController} 切片：校验、精简列表只查启用，以及导出把 pageSize 改成不分页。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class PostControllerTest extends MockMvcTestSupport {

    @Mock
    private PostService postService;

    @InjectMocks
    private PostController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static PostSaveReqVO saveReq() {
        PostSaveReqVO req = new PostSaveReqVO();
        req.setName("研发");
        req.setCode("dev");
        req.setSort(1);
        req.setStatus(CommonStatusEnum.ENABLE.getCode());
        return req;
    }

    private static PostDO row(Long id, String name, int sort) {
        PostDO post = new PostDO();
        post.setId(id);
        post.setName(name);
        post.setCode(name);
        post.setSort(sort);
        return post;
    }

    @Test
    @DisplayName("创建岗位返回编号")
    void create() throws Exception {
        when(postService.createPost(any())).thenReturn(6L);

        mockMvc.perform(post("/system/post/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(saveReq())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(6));
    }

    @Test
    @DisplayName("岗位名称为空时返回 400，且不调用服务")
    void blankName() throws Exception {
        PostSaveReqVO req = saveReq();
        req.setName("");

        mockMvc.perform(post("/system/post/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verify(postService, never()).createPost(any());
    }

    @Test
    @DisplayName("状态不在枚举内时返回 400")
    void illegalStatus() throws Exception {
        PostSaveReqVO req = saveReq();
        req.setStatus(9);

        mockMvc.perform(post("/system/post/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @DisplayName("更新成功返回 true")
    void update() throws Exception {
        PostSaveReqVO req = saveReq();
        req.setId(6L);

        mockMvc.perform(put("/system/post/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(true));

        verify(postService).updatePost(any());
    }

    @Test
    @DisplayName("精简列表只查启用，并按 sort 升序")
    void simpleListEnabledAndSorted() throws Exception {
        when(postService.getPostList(isNull(), any())).thenReturn(new ArrayList<>(List.of(
                row(2L, "后", 2),
                row(1L, "先", 1))));

        mockMvc.perform(get("/system/post/simple-list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data[0].name").value("先"))
                .andExpect(jsonPath("$.data[1].name").value("后"));

        verify(postService).getPostList(isNull(), eq(Collections.singleton(CommonStatusEnum.ENABLE.getCode())));
    }

    @Test
    @DisplayName("分页保留服务返回的 total")
    void pageKeepsServiceTotal() throws Exception {
        when(postService.getPostPage(any(PostPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(row(1L, "研发", 1)), 9L));

        mockMvc.perform(get("/system/post/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(9))
                .andExpect(jsonPath("$.data.list[0].name").value("研发"));
    }

    @Test
    @DisplayName("删除把编号交给服务")
    void remove() throws Exception {
        mockMvc.perform(delete("/system/post/delete").param("id", "6"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(postService).deletePost(6L);
    }

    @Test
    @DisplayName("导出把 pageSize 改成不分页，状态为空时仍写出 Excel")
    void exportSetsPageSizeNone() throws Exception {
        when(postService.getPostPage(any(PostPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(row(1L, "研发", 1)), 1L));

        MvcResult result = mockMvc.perform(get("/system/post/export"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString(".xls")))
                .andExpect(header().string("Content-Type", containsString("application/vnd.ms-excel")))
                .andReturn();

        MockHttpServletResponse response = result.getResponse();
        byte[] body = response.getContentAsByteArray();
        assertTrue(body.length > 4, "Excel 内容应非空");
        assertEquals('P', body[0]);
        assertEquals('K', body[1]);
        verify(postService).getPostPage(argThat((PostPageReqVO req) ->
                req != null && PageParam.PAGE_SIZE_NONE.equals(req.getPageSize())));
    }
}
