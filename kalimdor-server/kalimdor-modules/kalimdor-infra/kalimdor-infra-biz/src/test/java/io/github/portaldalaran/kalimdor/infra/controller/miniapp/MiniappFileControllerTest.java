package io.github.portaldalaran.kalimdor.infra.controller.miniapp;

import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file.FileCreateReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file.FileUploadRespVO;
import io.github.portaldalaran.kalimdor.infra.service.file.FileAccessService;
import io.github.portaldalaran.kalimdor.infra.service.file.FileService;
import io.github.portaldalaran.kalimdor.infra.support.MockMvcTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link MiniappFileController} 切片：上传与直传记账。
 * 上传参数没有 {@code @Valid}，目录格式不在这一层拦截。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class MiniappFileControllerTest extends MockMvcTestSupport {

    @Mock
    private FileService fileService;
    @Mock
    private FileAccessService fileAccessService;

    @InjectMocks
    private MiniappFileController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    @Test
    @DisplayName("上传文件返回稳定地址")
    void upload() throws Exception {
        FileUploadRespVO resp = new FileUploadRespVO();
        resp.setUrl("https://cdn.example/a.txt");
        when(fileService.createFileOfUploadResp(any(byte[].class), eq("a.txt"), eq("docs"), eq("text/plain")))
                .thenReturn(resp);
        MockMultipartFile file = new MockMultipartFile("file", "a.txt", "text/plain", "hello".getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/infra/file/upload").file(file).param("directory", "docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.url").value("https://cdn.example/a.txt"));
    }

    @Test
    @DisplayName("目录包含斜杠时仍然交给服务")
    void directoryNotValidated() throws Exception {
        when(fileService.createFileOfUploadResp(any(byte[].class), any(), eq("a/b"), any()))
                .thenReturn(new FileUploadRespVO());
        MockMultipartFile file = new MockMultipartFile("file", "a.txt", "text/plain", "hello".getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/infra/file/upload").file(file).param("directory", "a/b"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
    }

    @Test
    @DisplayName("直传记账返回编号")
    void createRecord() throws Exception {
        FileCreateReqVO req = new FileCreateReqVO();
        req.setConfigId(4L);
        req.setPath("docs/a.txt");
        req.setName("a.txt");
        req.setUrl("https://cdn.example/a.txt");
        req.setSize(5);
        when(fileService.createFile(any(FileCreateReqVO.class))).thenReturn(9L);

        mockMvc.perform(post("/infra/file/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(9));
    }

    @Test
    @DisplayName("文件名为空时返回 400，且不记账")
    void missingName() throws Exception {
        FileCreateReqVO req = new FileCreateReqVO();
        req.setConfigId(4L);
        req.setPath("docs/a.txt");
        req.setUrl("https://cdn.example/a.txt");
        req.setSize(5);

        mockMvc.perform(post("/infra/file/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verify(fileService, never()).createFile(any());
    }
}
