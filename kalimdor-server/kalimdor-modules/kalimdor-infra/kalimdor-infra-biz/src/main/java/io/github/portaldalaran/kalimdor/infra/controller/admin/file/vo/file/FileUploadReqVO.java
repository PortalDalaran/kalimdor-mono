package io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.apache.commons.lang3.Strings;
import org.springframework.web.multipart.MultipartFile;

/**
 * 管理后台 - 上传文件 Request VO
 */
@Data
public class FileUploadReqVO {

    /**
     * 文件附件
     */
    @NotNull(message = "文件附件不能为空")
    private MultipartFile file;

    /**
     * 文件目录
     */
    private String directory;

    @AssertTrue(message = "文件目录不正确")
    @JsonIgnore
    public boolean isDirectoryValid() {
        return !Strings.CI.containsAny(directory, "..", "/", "\\");
    }

}
