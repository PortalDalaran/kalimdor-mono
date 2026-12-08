package io.github.portaldalaran.kalimdor.system.convert.tenant;

import io.github.portaldalaran.kalimdor.system.controller.admin.tenant.vo.tenant.TenantSaveReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.user.vo.user.UserSaveReqVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@link TenantConvert#convertUserSaveReqVO} 窄测——租户开通时派生管理员账号。
 */
class TenantConvertTest {

    private final TenantConvert convert = TenantConvert.INSTANCE;

    @Test
    @DisplayName("联系人映射为昵称、联系手机映射为手机号")
    void mapContactToUser() {
        TenantSaveReqVO tenant = new TenantSaveReqVO();
        tenant.setUsername("tenant01");
        tenant.setPassword("pass1234");
        tenant.setContactName("张三");
        tenant.setContactMobile("13800000000");

        UserSaveReqVO user = convert.convertUserSaveReqVO(tenant);

        assertThat(user.getUsername()).isEqualTo("tenant01");
        assertThat(user.getPassword()).isEqualTo("pass1234");
        assertThat(user.getNickname()).isEqualTo("张三");
        assertThat(user.getMobile()).isEqualTo("13800000000");
    }

    @Test
    @DisplayName("租户上其它字段不串到用户上")
    void noExtraFields() {
        TenantSaveReqVO tenant = new TenantSaveReqVO();
        tenant.setId(5L);
        tenant.setName("租户名");
        tenant.setUsername("tenant01");
        tenant.setPassword("pass1234");
        tenant.setContactName("张三");

        UserSaveReqVO user = convert.convertUserSaveReqVO(tenant);

        assertThat(user.getId()).isNull();
        assertThat(user.getEmail()).isNull();
        assertThat(user.getPostIds()).isNull();
        assertThat(user.getDeptId()).isNull();
        assertThat(user.getMobile()).isNull();
    }
}
