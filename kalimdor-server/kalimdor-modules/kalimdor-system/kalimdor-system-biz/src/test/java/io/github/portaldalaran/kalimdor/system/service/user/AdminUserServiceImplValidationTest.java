package io.github.portaldalaran.kalimdor.system.service.user;

import io.github.portaldalaran.kalimdor.framework.core.exception.ServiceException;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.user.AdminUserDO;
import io.github.portaldalaran.kalimdor.system.dal.mysql.user.AdminUserMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link AdminUserServiceImpl} 纯校验方法窄测——mapper / encoder 全 mock，不连库。
 */
@ExtendWith(MockitoExtension.class)
class AdminUserServiceImplValidationTest {

    @InjectMocks
    private AdminUserServiceImpl service;

    @Mock
    private AdminUserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    private static AdminUserDO user(long id) {
        AdminUserDO user = new AdminUserDO();
        user.setId(id);
        user.setNickname("n" + id);
        user.setStatus(0);
        return user;
    }

    private static void assertCode(Throwable e, int code) {
        assertThat(e).isInstanceOf(ServiceException.class);
        assertThat(((ServiceException) e).getCode()).isEqualTo(code);
    }

    @Nested
    @DisplayName("validateUserExists")
    class UserExists {

        @Test
        @DisplayName("id 为 null → 直接返回 null，不查库")
        void nullId() {
            assertThat(service.validateUserExists(null)).isNull();
            verify(userMapper, never()).selectById(org.mockito.ArgumentMatchers.any(java.io.Serializable.class));
        }

        @Test
        @DisplayName("查到 → 返回原对象")
        void found() {
            AdminUserDO u = user(1L);
            when(userMapper.selectById(1L)).thenReturn(u);

            assertThat(service.validateUserExists(1L)).isSameAs(u);
        }

        @Test
        @DisplayName("查不到 → USER_NOT_EXISTS")
        void notFound() {
            when(userMapper.selectById(2L)).thenReturn(null);

            assertThatThrownBy(() -> service.validateUserExists(2L))
                    .satisfies(e -> assertCode(e, 1_002_003_003));
        }
    }

    @Nested
    @DisplayName("validateUsernameUnique")
    class UsernameUnique {

        @Test
        @DisplayName("空账号 → 不查库")
        void blank() {
            service.validateUsernameUnique(1L, " ");

            verify(userMapper, never()).selectByUsername(org.mockito.ArgumentMatchers.any(String.class));
        }

        @Test
        @DisplayName("库里没有 → 通过")
        void notExists() {
            when(userMapper.selectByUsername("new")).thenReturn(null);

            assertThatCode(() -> service.validateUsernameUnique(null, "new")).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("新增且账号已存在 → USER_USERNAME_EXISTS")
        void createConflict() {
            when(userMapper.selectByUsername("dup")).thenReturn(user(9L));

            assertThatThrownBy(() -> service.validateUsernameUnique(null, "dup"))
                    .satisfies(e -> assertCode(e, 1_002_003_000));
        }

        @Test
        @DisplayName("更新时账号属于别的用户 → 冲突")
        void updateConflict() {
            when(userMapper.selectByUsername("dup")).thenReturn(user(9L));

            assertThatThrownBy(() -> service.validateUsernameUnique(1L, "dup"))
                    .satisfies(e -> assertCode(e, 1_002_003_000));
        }

        @Test
        @DisplayName("更新时账号就是自己 → 通过")
        void updateSelf() {
            when(userMapper.selectByUsername("mine")).thenReturn(user(1L));

            assertThatCode(() -> service.validateUsernameUnique(1L, "mine")).doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("validateEmailUnique")
    class EmailUnique {

        @Test
        @DisplayName("空邮箱 → 不查库")
        void blank() {
            service.validateEmailUnique(1L, "");

            verify(userMapper, never()).selectByEmail(org.mockito.ArgumentMatchers.any(String.class));
        }

        @Test
        @DisplayName("新增且邮箱已存在 → USER_EMAIL_EXISTS")
        void createConflict() {
            when(userMapper.selectByEmail("a@x.com")).thenReturn(user(9L));

            assertThatThrownBy(() -> service.validateEmailUnique(null, "a@x.com"))
                    .satisfies(e -> assertCode(e, 1_002_003_002));
        }

        @Test
        @DisplayName("更新时邮箱属于别的用户 → 冲突")
        void updateConflict() {
            when(userMapper.selectByEmail("a@x.com")).thenReturn(user(9L));

            assertThatThrownBy(() -> service.validateEmailUnique(1L, "a@x.com"))
                    .satisfies(e -> assertCode(e, 1_002_003_002));
        }

        @Test
        @DisplayName("更新时邮箱就是自己 → 通过")
        void updateSelf() {
            when(userMapper.selectByEmail("mine@x.com")).thenReturn(user(1L));

            assertThatCode(() -> service.validateEmailUnique(1L, "mine@x.com")).doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("validateMobileUnique")
    class MobileUnique {

        @Test
        @DisplayName("空手机号 → 不查库")
        void blank() {
            service.validateMobileUnique(1L, null);

            verify(userMapper, never()).selectByMobile(org.mockito.ArgumentMatchers.any(String.class));
        }

        @Test
        @DisplayName("新增且手机号已存在 → USER_MOBILE_EXISTS")
        void createConflict() {
            when(userMapper.selectByMobile("13800000000")).thenReturn(user(9L));

            assertThatThrownBy(() -> service.validateMobileUnique(null, "13800000000"))
                    .satisfies(e -> assertCode(e, 1_002_003_001));
        }

        @Test
        @DisplayName("更新时手机号属于别的用户 → 冲突")
        void updateConflict() {
            when(userMapper.selectByMobile("13800000000")).thenReturn(user(9L));

            assertThatThrownBy(() -> service.validateMobileUnique(1L, "13800000000"))
                    .satisfies(e -> assertCode(e, 1_002_003_001));
        }

        @Test
        @DisplayName("更新时手机号就是自己 → 通过")
        void updateSelf() {
            when(userMapper.selectByMobile("13800000001")).thenReturn(user(1L));

            assertThatCode(() -> service.validateMobileUnique(1L, "13800000001")).doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("validateOldPassword")
    class OldPassword {

        @Test
        @DisplayName("用户不存在 → USER_NOT_EXISTS")
        void userNotFound() {
            when(userMapper.selectById(3L)).thenReturn(null);

            assertThatThrownBy(() -> service.validateOldPassword(3L, "x"))
                    .satisfies(e -> assertCode(e, 1_002_003_003));
        }

        @Test
        @DisplayName("密码不匹配 → USER_PASSWORD_FAILED")
        void mismatch() {
            AdminUserDO u = user(4L);
            u.setPassword("encoded");
            when(userMapper.selectById(4L)).thenReturn(u);
            when(passwordEncoder.matches("raw", "encoded")).thenReturn(false);

            assertThatThrownBy(() -> service.validateOldPassword(4L, "raw"))
                    .satisfies(e -> assertCode(e, 1_002_003_005));
        }

        @Test
        @DisplayName("密码匹配 → 通过")
        void match() {
            AdminUserDO u = user(5L);
            u.setPassword("encoded");
            when(userMapper.selectById(5L)).thenReturn(u);
            when(passwordEncoder.matches("raw", "encoded")).thenReturn(true);

            assertThatCode(() -> service.validateOldPassword(5L, "raw")).doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("validateUserList")
    class UserList {

        @Test
        @DisplayName("空集合 → 直接返回，不查库")
        void empty() {
            service.validateUserList(List.of());

            verify(userMapper, never()).selectBatchIds(org.mockito.ArgumentMatchers.any(java.util.Collection.class));
        }

        @Test
        @DisplayName("存在缺失的用户 → USER_NOT_EXISTS")
        void missing() {
            when(userMapper.selectBatchIds(List.of(1L, 2L))).thenReturn(List.of(user(1L)));

            assertThatThrownBy(() -> service.validateUserList(List.of(1L, 2L)))
                    .satisfies(e -> assertCode(e, 1_002_003_003));
        }

        @Test
        @DisplayName("用户被禁用 → USER_IS_DISABLE")
        void disabled() {
            AdminUserDO disabled = user(1L);
            disabled.setStatus(1);
            when(userMapper.selectBatchIds(List.of(1L))).thenReturn(List.of(disabled));

            assertThatThrownBy(() -> service.validateUserList(List.of(1L)))
                    .satisfies(e -> assertCode(e, 1_002_003_006));
        }

        @Test
        @DisplayName("全部存在且启用 → 通过")
        void ok() {
            when(userMapper.selectBatchIds(List.of(1L, 2L))).thenReturn(List.of(user(1L), user(2L)));

            assertThatCode(() -> service.validateUserList(List.of(1L, 2L))).doesNotThrowAnyException();
        }
    }
}
