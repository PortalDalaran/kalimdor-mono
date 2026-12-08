package io.github.portaldalaran.kalimdor.infra.controller.admin.file;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file.FileAccessRespVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file.FileCreateReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file.FileFillAccessReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file.FilePageReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file.FilePresignedUrlRespVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file.FileRefreshAccessReqVO;
import io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file.FileUploadRespVO;
import io.github.portaldalaran.kalimdor.infra.dal.dataobject.file.FileDO;
import io.github.portaldalaran.kalimdor.infra.service.file.FileAccessService;
import io.github.portaldalaran.kalimdor.infra.service.file.FileService;
import io.github.portaldalaran.kalimdor.infra.service.file.ImageThumbService;
import io.github.portaldalaran.kalimdor.infra.service.file.ThumbSize;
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
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link FileController} 切片：上传校验、预签名、换签、分页补访问地址、匿名下载与缩略图。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class FileControllerTest extends MockMvcTestSupport {

    @Mock
    private FileService fileService;
    @Mock
    private FileAccessService fileAccessService;
    @Mock
    private ImageThumbService imageThumbService;

    @InjectMocks
    private FileController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    private static FileCreateReqVO createReq() {
        FileCreateReqVO req = new FileCreateReqVO();
        req.setConfigId(4L);
        req.setPath("docs/a.txt");
        req.setName("a.txt");
        req.setUrl("https://cdn.example/a.txt");
        req.setSize(5);
        return req;
    }

    private static FileUploadRespVO uploaded() {
        FileUploadRespVO resp = new FileUploadRespVO();
        resp.setId(9L);
        resp.setName("a.txt");
        resp.setUrl("https://cdn.example/a.txt");
        return resp;
    }

    @Test
    @DisplayName("上传文件返回编号和稳定地址")
    void upload() throws Exception {
        when(fileService.createFileOfUploadResp(any(byte[].class), eq("a.txt"), eq("docs"), eq("text/plain")))
                .thenReturn(uploaded());
        MockMultipartFile file = new MockMultipartFile("file", "a.txt", "text/plain", "hello".getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/infra/file/upload").file(file).param("directory", "docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.id").value(9))
                .andExpect(jsonPath("$.data.url").value("https://cdn.example/a.txt"));
    }

    @Test
    @DisplayName("目录包含斜杠时返回 400，且不上传")
    void invalidDirectory() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "a.txt", "text/plain", "hello".getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/infra/file/upload").file(file).param("directory", "a/b"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verify(fileService, never()).createFileOfUploadResp(any(), any(), any(), any());
    }

    @Test
    @DisplayName("预签名返回上传地址")
    void presign() throws Exception {
        FilePresignedUrlRespVO resp = new FilePresignedUrlRespVO();
        resp.setUploadUrl("https://oss.example/put");
        when(fileService.presignPutUrl("a.txt", "docs")).thenReturn(resp);

        mockMvc.perform(get("/infra/file/presigned-url").param("name", "a.txt").param("directory", "docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.uploadUrl").value("https://oss.example/put"));
    }

    @Test
    @DisplayName("刷新读签名把票交给访问服务")
    void refresh() throws Exception {
        FileRefreshAccessReqVO req = new FileRefreshAccessReqVO();
        req.setTickets(List.of("ticket-1"));
        FileAccessRespVO access = new FileAccessRespVO();
        access.setAccessUrl("https://cdn.example/signed");
        when(fileAccessService.refresh(List.of("ticket-1"))).thenReturn(List.of(access));

        mockMvc.perform(post("/infra/file/refresh-access")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].accessUrl").value("https://cdn.example/signed"));
    }

    @Test
    @DisplayName("刷新票为空时返回 400，且不调用访问服务")
    void emptyTickets() throws Exception {
        FileRefreshAccessReqVO req = new FileRefreshAccessReqVO();
        req.setTickets(List.of());

        mockMvc.perform(post("/infra/file/refresh-access")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verify(fileAccessService, never()).refresh(any());
    }

    @Test
    @DisplayName("按稳定地址现签")
    void fill() throws Exception {
        FileFillAccessReqVO req = new FileFillAccessReqVO();
        req.setUrls(List.of("https://cdn.example/a.txt"));
        FileAccessRespVO access = new FileAccessRespVO();
        access.setUrl("https://cdn.example/a.txt");
        when(fileAccessService.fillRegisteredAll(List.of("https://cdn.example/a.txt"))).thenReturn(List.of(access));

        mockMvc.perform(post("/infra/file/fill-access")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].url").value("https://cdn.example/a.txt"));
    }

    @Test
    @DisplayName("直传记账返回编号")
    void createRecord() throws Exception {
        when(fileService.createFile(any(FileCreateReqVO.class))).thenReturn(9L);

        mockMvc.perform(post("/infra/file/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(createReq())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(9));
    }

    @Test
    @DisplayName("文件路径为空时返回 400，且不记账")
    void missingPath() throws Exception {
        FileCreateReqVO req = createReq();
        req.setPath(null);

        mockMvc.perform(post("/infra/file/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verify(fileService, never()).createFile(any());
    }

    @Test
    @DisplayName("批量删除把编号列表交给服务")
    void removeList() throws Exception {
        mockMvc.perform(delete("/infra/file/delete-list").param("ids", "1", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        verify(fileService).deleteFileList(eq(List.of(1L, 2L)));
    }

    @Test
    @DisplayName("分页用稳定地址补临时读地址")
    void pageFillsAccess() throws Exception {
        FileDO row = new FileDO();
        row.setId(9L);
        row.setName("a.txt");
        row.setUrl("https://cdn.example/a.txt");
        when(fileService.getFilePage(any(FilePageReqVO.class))).thenReturn(new PageResult<>(List.of(row), 1L));
        FileAccessRespVO access = new FileAccessRespVO();
        access.setAccessUrl("https://cdn.example/signed");
        when(fileAccessService.fill("https://cdn.example/a.txt")).thenReturn(access);

        mockMvc.perform(get("/infra/file/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list[0].name").value("a.txt"))
                .andExpect(jsonPath("$.data.list[0].accessUrl").value("https://cdn.example/signed"));
    }

    @Test
    @DisplayName("匿名下载路径为空时返回 500")
    void blankDownloadPath() throws Exception {
        mockMvc.perform(get("/infra/file/4/get/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }

    @Test
    @DisplayName("文件不存在时 HTTP 状态为 404")
    void missingContent() throws Exception {
        when(fileService.getFileContent(4L, "a.txt")).thenReturn(null);

        mockMvc.perform(get("/infra/file/4/get/a.txt"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("匿名下载写出文件内容")
    void download() throws Exception {
        byte[] content = "hello".getBytes(StandardCharsets.UTF_8);
        when(fileService.getFileContent(4L, "a.txt")).thenReturn(content);

        byte[] body = mockMvc.perform(get("/infra/file/4/get/a.txt"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("attachment")))
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        assertArrayEquals(content, body);
    }

    @Test
    @DisplayName("缩略图命中时写长缓存")
    void thumbHit() throws Exception {
        when(imageThumbService.getOrCreateThumbBytes(eq(4L), eq("photo.jpg"), eq(ThumbSize.T400)))
                .thenReturn(new byte[]{1, 2, 3});

        mockMvc.perform(get("/infra/file/4/get/photo.jpg").param("thumb", "400"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", containsString("immutable")));

        verify(fileService, never()).getFileContent(any(), any());
    }
}
