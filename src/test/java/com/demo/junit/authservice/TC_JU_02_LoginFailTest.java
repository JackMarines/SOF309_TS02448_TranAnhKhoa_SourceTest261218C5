package com.demo.junit.authservice;

import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TC_JU_02 - [EP+NEG] Đăng nhập thất bại: thiếu dữ liệu, sai tài khoản/mật khẩu, tài khoản bị khóa (BR-AUTH-01). Loại: Negative. */
@DisplayName("TC_JU_02 - AuthService.login: đăng nhập thất bại")
class TC_JU_02_LoginFailTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    static Stream<Arguments> invalidCredentials() {
        return Stream.of(
                Arguments.of("(a) username = null", null, "Admin123"),
                Arguments.of("(b) username rỗng", "", "Admin123"),
                Arguments.of("(c) username toàn khoảng trắng", "   ", "Admin123"),
                Arguments.of("(d) password = null", "admin", null),
                Arguments.of("(e) password rỗng", "admin", ""),
                Arguments.of("(f) username không tồn tại", "ghost_user", "Admin123"),
                Arguments.of("(g) sai mật khẩu", "admin", "Sai12345"),
                Arguments.of("(h) sai hoa/thường mật khẩu", "admin", "admin123"),
                Arguments.of("(i) tài khoản bị khóa nhưng SAI mật khẩu -> null (không lộ trạng thái khóa)", "locked", "Sai12345")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidCredentials")
    @DisplayName("Thiếu dữ liệu / sai thông tin -> trả về null")
    void loginReturnsNull(String label, String username, String password) {
        assertNull(authService.login(username, password));
    }

    @Test
    @DisplayName("(j) Tài khoản bị khóa + đúng mật khẩu -> IllegalStateException")
    void lockedAccountThrows() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> authService.login("locked", "Locked123"));
        assertTrue(ex.getMessage().contains("khóa"), "Thông báo phải nêu tài khoản bị khóa: " + ex.getMessage());
    }
}
