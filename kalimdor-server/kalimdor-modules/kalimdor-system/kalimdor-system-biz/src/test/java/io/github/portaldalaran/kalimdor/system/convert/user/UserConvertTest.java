package io.github.portaldalaran.kalimdor.system.convert.user;

import io.github.portaldalaran.kalimdor.system.controller.admin.dept.vo.dept.DeptSimpleRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.dept.vo.post.PostSimpleRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.permission.vo.role.RoleSimpleRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.user.vo.profile.UserProfileRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.user.vo.user.UserRespVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.user.vo.user.UserSimpleRespVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.dept.DeptDO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.dept.PostDO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.permission.RoleDO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.user.AdminUserDO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@link UserConvert} default 方法窄测——直接调 MapStruct 生成的 INSTANCE，不 Mock。
 * <p>
 * 关注点：部门名称回填、deptMap 缺失、null/空列表防御、个人中心三块关联对象。
 */
class UserConvertTest {

    private final UserConvert convert = UserConvert.INSTANCE;

    private static AdminUserDO user(long id, Long deptId) {
        return AdminUserDO.builder()
                .id(id).username("u" + id).nickname("n" + id).deptId(deptId)
                .email("u" + id + "@x.com").mobile("1380000000" + id)
                .status(0).postIds(Set.of(1L, 2L)).build();
    }

    private static DeptDO dept(long id, String name) {
        DeptDO dept = new DeptDO();
        dept.setId(id);
        dept.setName(name);
        return dept;
    }

    @Nested
    @DisplayName("convertList")
    class ConvertList {

        @Test
        @DisplayName("null 列表 → 空列表")
        void nullList() {
            assertThat(convert.convertList(null, new HashMap<>())).isEmpty();
        }

        @Test
        @DisplayName("按 deptId 回填部门名称")
        void fillDeptName() {
            Map<Long, DeptDO> deptMap = new HashMap<>();
            deptMap.put(10L, dept(10L, "研发部"));

            List<UserRespVO> list = convert.convertList(List.of(user(1L, 10L)), deptMap);

            assertThat(list).hasSize(1);
            assertThat(list.get(0).getUsername()).isEqualTo("u1");
            assertThat(list.get(0).getDeptId()).isEqualTo(10L);
            assertThat(list.get(0).getDeptName()).isEqualTo("研发部");
        }

        @Test
        @DisplayName("deptMap 缺失该部门 → deptName 保持 null")
        void missingDept() {
            List<UserRespVO> list = convert.convertList(List.of(user(2L, 99L)), new HashMap<>());

            assertThat(list).hasSize(1);
            assertThat(list.get(0).getDeptName()).isNull();
        }
    }

    @Nested
    @DisplayName("convert(user, dept)")
    class ConvertSingle {

        @Test
        @DisplayName("用户字段完整拷贝 + 部门名称")
        void fullCopy() {
            UserRespVO vo = convert.convert(user(3L, 10L), dept(10L, "测试部"));

            assertThat(vo.getId()).isEqualTo(3L);
            assertThat(vo.getUsername()).isEqualTo("u3");
            assertThat(vo.getNickname()).isEqualTo("n3");
            assertThat(vo.getEmail()).isEqualTo("u3@x.com");
            assertThat(vo.getMobile()).isEqualTo("13800000003");
            assertThat(vo.getStatus()).isEqualTo(0);
            assertThat(vo.getPostIds()).containsExactlyInAnyOrder(1L, 2L);
            assertThat(vo.getDeptName()).isEqualTo("测试部");
        }

        @Test
        @DisplayName("dept 为 null → deptName 为 null")
        void nullDept() {
            UserRespVO vo = convert.convert(user(4L, 10L), null);

            assertThat(vo.getDeptId()).isEqualTo(10L);
            assertThat(vo.getDeptName()).isNull();
        }

        @Test
        @DisplayName("user 与 dept 都为 null → 返回 null")
        void bothNull() {
            assertThat(convert.convert(null, null)).isNull();
        }
    }

    @Nested
    @DisplayName("convertSimpleList")
    class ConvertSimpleList {

        @Test
        @DisplayName("null 列表 → 空列表")
        void nullList() {
            assertThat(convert.convertSimpleList(null, new HashMap<>())).isEmpty();
        }

        @Test
        @DisplayName("只保留 id/nickname/deptId/deptName")
        void fillDeptName() {
            Map<Long, DeptDO> deptMap = new HashMap<>();
            deptMap.put(10L, dept(10L, "研发部"));

            List<UserSimpleRespVO> list = convert.convertSimpleList(
                    List.of(user(5L, 10L), user(6L, 99L)), deptMap);

            assertThat(list).hasSize(2);
            assertThat(list.get(0).getId()).isEqualTo(5L);
            assertThat(list.get(0).getNickname()).isEqualTo("n5");
            assertThat(list.get(0).getDeptName()).isEqualTo("研发部");
            assertThat(list.get(1).getDeptName()).isNull();
        }
    }

    @Nested
    @DisplayName("convert(user, roles, dept, posts)")
    class ConvertProfile {

        @Test
        @DisplayName("用户 + 角色 + 部门 + 岗位一起映射")
        void fullCopy() {
            RoleDO role = new RoleDO();
            role.setId(7L);
            role.setName("管理员");
            PostDO post = new PostDO();
            post.setId(8L);
            post.setName("组长");

            UserProfileRespVO vo = convert.convert(user(9L, 10L), List.of(role), dept(10L, "研发部"), List.of(post));

            assertThat(vo.getId()).isEqualTo(9L);
            assertThat(vo.getUsername()).isEqualTo("u9");
            assertThat(vo.getRoles()).hasSize(1);
            assertThat(vo.getRoles().get(0).getId()).isEqualTo(7L);
            assertThat(vo.getRoles().get(0).getName()).isEqualTo("管理员");
            assertThat(vo.getDept()).isNotNull();
            assertThat(vo.getDept().getName()).isEqualTo("研发部");
            assertThat(vo.getPosts()).hasSize(1);
            assertThat(vo.getPosts().get(0).getName()).isEqualTo("组长");
        }

        @Test
        @DisplayName("dept 为 null → dept 为 null，空角色/岗位 → 空列表")
        void nullRelation() {
            UserProfileRespVO vo = convert.convert(user(10L, null), List.of(), null, List.of());

            assertThat(vo.getDept()).isNull();
            assertThat(vo.getRoles()).isEmpty();
            assertThat(vo.getPosts()).isEmpty();
        }

        @Test
        @DisplayName("关联列表为 null → 对应字段为 null")
        void nullRelationLists() {
            UserProfileRespVO vo = convert.convert(user(11L, null), null, null, null);

            assertThat(vo.getRoles()).isNull();
            assertThat(vo.getPosts()).isNull();
            assertThat(vo.getDept()).isNull();
        }
    }

    @Nested
    @DisplayName("MapStruct 生成的单对象转换")
    class Generated {

        @Test
        @DisplayName("convertRespDTO(null) → null")
        void nullSource() {
            assertThat(convert.convertRespDTO(null)).isNull();
            assertThat(convert.convertDTO(null)).isNull();
        }

        @Test
        @DisplayName("convertListSimpleResp 之类的空列表契约")
        void emptyList() {
            assertThat(convert.convertRespDTOList(List.of())).isEmpty();
        }
    }
}
