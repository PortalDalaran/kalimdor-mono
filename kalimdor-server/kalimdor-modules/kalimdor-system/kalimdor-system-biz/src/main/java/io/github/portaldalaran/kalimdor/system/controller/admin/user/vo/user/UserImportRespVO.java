package io.github.portaldalaran.kalimdor.system.controller.admin.user.vo.user;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 管理后台-用户导入ResponseVO
 *
 * @author aohee@163.com
 */
@Data
@Builder
public class UserImportRespVO {

    /**
     * 创建成功的用户名数组
     *
     * @apiNote 必填
     */
    private List<String> createUsernames;

    /**
     * 更新成功的用户名数组
     *
     * @apiNote 必填
     */
    private List<String> updateUsernames;

    /**
     * 导入失败的用户集合
     *
     * @apiNote 必填, key为用户名, value为失败原因
     */
    private Map<String, String> failureUsernames;
}
