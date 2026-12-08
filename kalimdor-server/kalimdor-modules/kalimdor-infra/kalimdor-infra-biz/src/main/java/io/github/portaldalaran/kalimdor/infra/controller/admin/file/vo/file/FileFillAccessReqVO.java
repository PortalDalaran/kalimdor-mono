package io.github.portaldalaran.kalimdor.infra.controller.admin.file.vo.file;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 按稳定 url 批量现签读地址（富文本冷加载等）；须登录，不接受裸 path
 *
 * @author aohee@163.com
 */
@Data
public class FileFillAccessReqVO {

    /**
     * 稳定 url 列表（入库字段 / 富文本中的 src）
     */
    @NotEmpty(message = "url 列表不能为空")
    @Size(max = 50, message = "单次最多现签 50 个文件")
    private List<String> urls;

}
