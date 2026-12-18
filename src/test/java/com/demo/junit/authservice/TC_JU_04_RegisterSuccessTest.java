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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TC_JU_04 - [EP+BVA] Đăng ký thành công, gồm giá trị biên hợp lệ (BR-AUTH-03). Loại: Positive. */
@DisplayName("TC_JU_04 - AuthService.register: đăng ký thành công")
class TC_JU_04_RegisterSuccessTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    static Stream<Arguments> validRegistrations() {
        return Stream.of(
                Arguments.of("(a) username 3 ký tự - biên dưới", "abc", "a1@petspa.vn", "Abc123"),
                Arguments.of("(b) username 20 ký tự - biên trên", "a".repeat(20), "b1@petspa.vn", "Abc123"),
                Arguments.of("(c) username có dấu gạch dưới + số", "Mix_User9", "c1@petspa.vn", "Pass1234"),
                Arguments.of("(d) mật khẩu 32 ký tự - biên trên", "user_d", "d1@petspa.vn", "a1".repeat(16)),
                Arguments.of("(e) username/email có khoảng trắng hai đầu được trim", "  user_e  ", "  e1@petspa.vn  ", "Abc123")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validRegistrations")
    @DisplayName("Dữ liệu hợp lệ -> tạo User role=USER, active=true và lưu vào DataStore")
    void registerSuccess(String label, String username, String email, String password) {
        User created = assertDoesNotThrow(() -> authService.register(username, email, password, password));

        assertNotNull(created);
        assertEquals(username.trim(), created.getUsername());
        assertEquals(email.trim(), created.getEmail());
        assertEquals("USER", created.getRole());
        assertTrue(created.isActive());
        assertEquals(4, created.getId(), "Seed có 3 user nên user mới phải có id = 4");

        assertSame(created, DataStore.getInstance().findUserByUsername(username.trim()));
        assertNotNull(authService.login(username.trim(), password), "Đăng nhập lại bằng tài khoản vừa tạo phải thành công");
    }
}
