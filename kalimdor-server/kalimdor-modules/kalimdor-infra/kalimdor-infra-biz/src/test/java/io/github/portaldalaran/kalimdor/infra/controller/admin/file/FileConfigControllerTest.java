package io.github.portaldalaran.kalimdor.infra.controller.admin.file;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.config.FileConfigPageReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.config.FileConfigSaveReqVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.file.FileConfigDO;
import io.github.portaldalaran.kalimdor.infra.service.file.FileConfigService;
import io.github.portaldalaran.kalimdor.infra.support.MockMvcTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link FileConfigController} 切片：创建校验、设为主配置、连通性测试。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class FileConfigControllerTest extends MockMvcTestSupport {

    @Mock
    private FileConfigService fileConfigService;

    @InjectMocks
    private FileConfigController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static FileConfigSaveReqVO saveReq() {
        FileConfigSaveReqVO req = new FileConfigSaveReqVO();
        req.setName("本地存储");
        req.setStorage(1);
        req.setConfig(Map.of("basePath", "/data"));
        return req;
    }

    private static FileConfigDO config(Long id, String name) {
        FileConfigDO config = new FileConfigDO();
        config.setId(id);
        config.setName(name);
        config.setStorage(1);
        return config;
    }

    @Test
    @DisplayName("创建文件配置返回编号")
    void create() throws Exception {
        when(fileConfigService.createFileConfig(any())).thenReturn(4L);

        mockMvc.perform(post("/infra/file-config/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(saveReq())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(4));
    }

    @Test
    @DisplayName("存储配置为空时返回 400，且不调用服务")
    void missingConfig() throws Exception {
        FileConfigSaveReqVO req = saveReq();
        req.setConfig(null);

        mockMvc.perform(post("/infra/file-config/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verify(fileConfigService, never()).createFileConfig(any());
    }

    @Test
    @DisplayName("设为主配置把编号交给服务")
    void updateMaster() throws Exception {
        mockMvc.perform(put("/infra/file-config/update-master").param("id", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(fileConfigService).updateFileConfigMaster(4L);
    }

    @Test
    @DisplayName("连通性测试返回访问地址")
    void testConfig() throws Exception {
        when(fileConfigService.testFileConfig(4L)).thenReturn("https://cdn.example/ok");

        mockMvc.perform(get("/infra/file-config/test").param("id", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("https://cdn.example/ok"));
    }

    @Test
    @DisplayName("分页返回配置名")
    void page() throws Exception {
        when(fileConfigService.getFileConfigPage(any(FileConfigPageReqVO.class)))
                .thenReturn(new PageResult<>(List.of(config(4L, "本地存储")), 1L));

        mockMvc.perform(get("/infra/file-config/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list[0].name").value("本地存储"));
    }

    @Test
    @DisplayName("批量删除把编号列表交给服务")
    void removeList() throws Exception {
        mockMvc.perform(delete("/infra/file-config/delete-list").param("ids", "1", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(fileConfigService).deleteFileConfigList(eq(List.of(1L, 2L)));
    }
}
