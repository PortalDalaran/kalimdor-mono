package io.github.portaldalaran.kalimdor.system.controller.admin.dict;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageParam;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.dict.vo.type.DictTypePageReqVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.dict.DictTypeDO;
import io.github.portaldalaran.kalimdor.system.service.dict.DictTypeService;
import io.github.portaldalaran.kalimdor.system.support.MockMvcTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MvcResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link DictTypeController} 切片测试——Excel 导出端点。
 *
 * <p>导出端点走 {@code void} 返回 + HttpServletResponse 写流。
 * 断言 HTTP 200 + Content-Disposition + Content-Type + 非空字节。
 * MapStruct 的 {@code DictTypeConvert.INSTANCE} 是静态实例，测试直接走真实转换逻辑；
 * {@code DictConvert}（Excel converter）遇到 null 字段时不会触发 {@code DictHelper}，
 * 测试数据 status 置 null 即可绕过 Spring 字典上下文依赖。
 */
@ExtendWith(MockitoExtension.class)
class DictTypeControllerTest extends MockMvcTestSupport {

    @Mock
    private DictTypeService dictTypeService;

    @InjectMocks
    private DictTypeController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static DictTypeDO dictType(Long id, String name, String type) {
        return DictTypeDO.builder()
                .id(id).name(name).type(type)
                .status(null) // null → DictConvert 返回空串，不触发 DictHelper
                .remark("测试").build();
    }

    @Nested
    @DisplayName("GET /system/dict-type/export")
    class Export {

        @Test
        @DisplayName("有数据 → 返回 Excel 文件（非空字节 + 正确 Content-Type）")
        void withData() throws Exception {
            List<DictTypeDO> data = List.of(
                    dictType(1L, "性别", "user_sex"),
                    dictType(2L, "状态", "common_status")
            );
            when(dictTypeService.getDictTypePage(any(DictTypePageReqVO.class)))
                    .thenReturn(new PageResult<>(data, (long) data.size()));

            MvcResult result = mockMvc.perform(get("/system/dict-type/export"))
                    .andExpect(status().isOk())
                    .andExpect(header().exists("Content-Disposition"))
                    .andExpect(header().string("Content-Disposition", containsString(".xls")))
                    .andExpect(header().string("Content-Type", containsString("application/vnd.ms-excel")))
                    .andReturn();

            MockHttpServletResponse response = result.getResponse();
            byte[] body = response.getContentAsByteArray();
            // OOXML zip magic bytes: 50 4B 03 04 ("PK\x03\x04")
            org.junit.jupiter.api.Assertions.assertTrue(body.length > 4, "Excel body 应该非空，实际 length=" + body.length);
            org.junit.jupiter.api.Assertions.assertEquals('P', body[0], "OOXML 文件头应该以 'P' 开头");
            org.junit.jupiter.api.Assertions.assertEquals('K', body[1], "OOXML 文件头第二个字节应该是 'K'");

            verify(dictTypeService).getDictTypePage(any(DictTypePageReqVO.class));
        }

        @Test
        @DisplayName("空列表 → 也能导出（只写表头，字节仍非空）")
        void emptyList() throws Exception {
            when(dictTypeService.getDictTypePage(any(DictTypePageReqVO.class)))
                    .thenReturn(new PageResult<>(Collections.emptyList(), 0L));

            MvcResult result = mockMvc.perform(get("/system/dict-type/export"))
                    .andExpect(status().isOk())
                    .andExpect(header().string("Content-Type", containsString("application/vnd.ms-excel")))
                    .andReturn();

            byte[] body = result.getResponse().getContentAsByteArray();
            org.junit.jupiter.api.Assertions.assertTrue(body.length > 0, "空列表的 Excel 仍应包含表头，字节非空");
        }

        @Test
        @DisplayName("导出时 PageSize 被强制设为 PAGE_SIZE_NONE（-1）")
        void pageSizeSetToNone() throws Exception {
            when(dictTypeService.getDictTypePage(any(DictTypePageReqVO.class)))
                    .thenReturn(new PageResult<>(new ArrayList<>(), 0L));

            mockMvc.perform(get("/system/dict-type/export"))
                    .andExpect(status().isOk());

            // 验证 Controller 把 reqVO.pageSize 改成了 PAGE_SIZE_NONE 再传给 Service
            verify(dictTypeService).getDictTypePage(argThat(
                    req -> req != null
                            && req.getPageSize() != null
                            && req.getPageSize() == PageParam.PAGE_SIZE_NONE
            ));
        }

        @Test
        @DisplayName("type 超过 100 字符 → 校验失败，返回 CommonResult 400")
        void typeTooLong() throws Exception {
            String longType = "a".repeat(101);

            mockMvc.perform(get("/system/dict-type/export")
                            .param("type", longType))
                    .andExpect(status().isOk()) // GlobalExceptionHandler 统一 HTTP 200
                    .andExpect(content().json("{\"code\":400}"));
        }
    }
}
