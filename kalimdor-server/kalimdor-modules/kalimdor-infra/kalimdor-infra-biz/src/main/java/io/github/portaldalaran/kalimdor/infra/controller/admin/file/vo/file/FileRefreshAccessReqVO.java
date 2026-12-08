package io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 批量刷新文件读签名 Request VO（只收 HMAC 票，不接受裸 path）
 *
 * @author aohee@163.com
 */
@Data
public class FileRefreshAccessReqVO {

    /**
     * 刷新票列表
     */
    @NotEmpty(message = "刷新票不能为空")
    @Size(max = 50, message = "单次最多刷新 50 个文件")
    private List<String> tickets;

}
