package io.github.portaldalaran.kalimdor.auth.controller.admin.oauth2.vo.user;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 管理后台 - OAuth2获得用户基本信息ResponseVO
 *
 * @author aohee@163.com
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OAuth2UserInfoRespVO {

    /**
     * 用户编号
     *
     * @apiNote 必填
     */
    private Long id;

    /**
     * 用户账号
     *
     * @apiNote 必填
     */
    private String username;

    /**
     * 用户昵称
     *
     * @apiNote 必填
     */
    private String nickname;

    /**
     * 用户邮箱
     */
    private String email;

    /**
     * 手机号码
     */
    private String mobile;

    /**
     * 用户性别
     *
     * @apiNote 参见 SexEnum 枚举类
     */
    private Integer sex;

    /**
     * 用户头像
     */
    private String avatar;

    /**
     * 所在部门
     */
    private Dept dept;

    /**
     * 所属岗位数组
     */
    private List<Post> posts;

    /**
     * 部门
     */
    @Data
    public static class Dept {

        /**
         * 部门编号
         *
         * @apiNote 必填
         */
        private Long id;

        /**
         * 部门名称
         *
         * @apiNote 必填
         */
        private String name;

    }

    /**
     * 岗位
     */
    @Data
    public static class Post {

        /**
         * 岗位编号
         *
         * @apiNote 必填
         */
        private Long id;

        /**
         * 岗位名称
         *
         * @apiNote 必填
         */
        private String name;

    }

}