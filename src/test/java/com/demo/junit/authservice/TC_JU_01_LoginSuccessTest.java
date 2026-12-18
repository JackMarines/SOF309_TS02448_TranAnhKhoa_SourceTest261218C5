package com.demo.junit.authservice;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TC_JU_01 - [EP] Đăng nhập thành công (BR-AUTH-01). Loại: Positive. */
@DisplayName("TC_JU_01 - AuthService.login: đăng nhập thành công")
class TC_JU_01_LoginSuccessTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    static Stream<Arguments> validLogins() {
        return Stream.of(
                Arguments.of("(a) admin / Admin123", "admin", "Admin123", "ADMIN"),
                Arguments.of("(b) staff / Staff123", "staff", "Staff123", "USER"),
                Arguments.of("(c) username có khoảng trắng hai đầu được trim", "  admin  ", "Admin123", "ADMIN")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validLogins")
    @DisplayName("Tài khoản active + đúng mật khẩu -> trả về User")
    void loginSuccess(String label, String username, String password, String expectedRole) {
        User user = assertDoesNotThrow(() -> authService.login(username, password));

        assertNotNull(user);
        assertEquals(username.trim(), user.getUsername());
        assertEquals(expectedRole, user.getRole());
        assertTrue(user.isActive());
    }
}
