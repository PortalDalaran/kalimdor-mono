package io.github.portaldalaran.kalimdor.system.convert.permission;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.system.controller.admin.permission.vo.role.RoleRespVO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.permission.RoleDO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@link RoleConvert#convertPage} 窄测——把已查好的列表包装成分页结果。
 */
class RoleConvertTest {

    private final RoleConvert convert = RoleConvert.INSTANCE;

    private static RoleDO role(long id, String name) {
        RoleDO role = new RoleDO();
        role.setId(id);
        role.setName(name);
        role.setCode("code" + id);
        role.setSort((int) id);
        role.setStatus(0);
        return role;
    }

    @Test
    @DisplayName("total 取列表长度，元素字段完整拷贝")
    void convertPage() {
        PageResult<RoleRespVO> page = convert.convertPage(List.of(role(1L, "管理员"), role(2L, "普通用户")));

        assertThat(page.getTotal()).isEqualTo(2L);
        assertThat(page.getList()).hasSize(2);
        assertThat(page.getList().get(0).getId()).isEqualTo(1L);
        assertThat(page.getList().get(0).getName()).isEqualTo("管理员");
        assertThat(page.getList().get(0).getCode()).isEqualTo("code1");
        assertThat(page.getList().get(1).getSort()).isEqualTo(2);
    }

    @Test
    @DisplayName("空列表 → total 0，list 为空")
    void emptyList() {
        PageResult<RoleRespVO> page = convert.convertPage(List.of());

        assertThat(page.getTotal()).isZero();
        assertThat(page.getList()).isEmpty();
    }

    @Test
    @DisplayName("convertResp(null) → null")
    void nullSource() {
        assertThat(convert.convertResp(null)).isNull();
    }
}
