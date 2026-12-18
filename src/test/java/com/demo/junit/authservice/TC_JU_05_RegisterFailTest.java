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

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TC_JU_05 - [EP+BVA+NEG] Đăng ký thất bại: username, email, mật khẩu, xác nhận, trùng (BR-AUTH-03). Loại: Negative. */
@DisplayName("TC_JU_05 - AuthService.register: đăng ký thất bại")
class TC_JU_05_RegisterFailTest {

    private static final String OK_USER = "testuser1";
    private static final String OK_EMAIL = "t1@petspa.vn";
    private static final String OK_PASS = "Abc123";

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    static Stream<Arguments> invalidRegistrations() {
        return Stream.of(
                // ----- username -----
                Arguments.of("(a) username 2 ký tự", "ab", OK_EMAIL, OK_PASS, OK_PASS),
                Arguments.of("(b) username 21 ký tự", "a".repeat(21), OK_EMAIL, OK_PASS, OK_PASS),
                Arguments.of("(c) username có khoảng trắng giữa", "user name", OK_EMAIL, OK_PASS, OK_PASS),
                Arguments.of("(d) username có dấu gạch ngang", "user-01", OK_EMAIL, OK_PASS, OK_PASS),
                Arguments.of("(e) username rỗng", "", OK_EMAIL, OK_PASS, OK_PASS),
                Arguments.of("(f) username null", null, OK_EMAIL, OK_PASS, OK_PASS),
                // ----- email -----
                Arguments.of("(g) email thiếu @", OK_USER, "abc", OK_PASS, OK_PASS),
                Arguments.of("(h) email thiếu domain", OK_USER, "abc@", OK_PASS, OK_PASS),
                Arguments.of("(i) email thiếu dấu chấm ở domain", OK_USER, "abc@fpt", OK_PASS, OK_PASS),
                Arguments.of("(j) email thiếu phần local", OK_USER, "@fpt.edu.vn", OK_PASS, OK_PASS),
                Arguments.of("(k) email có khoảng trắng", OK_USER, "a b@fpt.edu.vn", OK_PASS, OK_PASS),
                Arguments.of("(l) email null", OK_USER, null, OK_PASS, OK_PASS),
                // ----- password / confirm -----
                Arguments.of("(m) mật khẩu 5 ký tự", OK_USER, OK_EMAIL, "Ab123", "Ab123"),
                Arguments.of("(n) mật khẩu 33 ký tự", OK_USER, OK_EMAIL, "a1".repeat(16) + "b", "a1".repeat(16) + "b"),
                Arguments.of("(o) mật khẩu không có chữ số", OK_USER, OK_EMAIL, "abcdef", "abcdef"),
                Arguments.of("(p) mật khẩu không có chữ cái", OK_USER, OK_EMAIL, "123456", "123456"),
                Arguments.of("(q) mật khẩu có khoảng trắng", OK_USER, OK_EMAIL, "Abc 123", "Abc 123"),
                Arguments.of("(r) mật khẩu null", OK_USER, OK_EMAIL, null, null),
                Arguments.of("(s) xác nhận mật khẩu không khớp", OK_USER, OK_EMAIL, OK_PASS, "Abc124"),
                Arguments.of("(t) xác nhận mật khẩu khác hoa/thường", OK_USER, OK_EMAIL, OK_PASS, "abc123"),
                Arguments.of("(u) xác nhận mật khẩu null", OK_USER, OK_EMAIL, OK_PASS, null),
                // ----- trùng dữ liệu -----
                Arguments.of("(v) trùng username (admin)", "admin", OK_EMAIL, OK_PASS, OK_PASS),
                Arguments.of("(w) trùng username khác hoa/thường (ADMIN)", "ADMIN", OK_EMAIL, OK_PASS, OK_PASS),
                Arguments.of("(x) trùng email (admin@petspa.vn)", OK_USER, "admin@petspa.vn", OK_PASS, OK_PASS),
                Arguments.of("(y) trùng email khác hoa/thường", OK_USER, "ADMIN@PETSPA.VN", OK_PASS, OK_PASS)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidRegistrations")
    @DisplayName("Dữ liệu sai -> IllegalArgumentException và không lưu user mới")
    void registerFail(String label, String username, String email, String password, String confirm) {
        assertThrows(IllegalArgumentException.class,
                () -> authService.register(username, email, password, confirm));

        // Không có tác dụng phụ: không có user mới (id > 3) mang username/email vừa gửi
        assertNoNewUser(DataStore.getInstance().findUserByUsername(username == null ? null : username.trim()));
        assertNoNewUser(DataStore.getInstance().findUserByEmail(email == null ? null : email.trim()));
    }

    private static void assertNoNewUser(User found) {
        assertTrue(found == null || found.getId() <= 3, "Không được lưu user mới khi đăng ký thất bại");
    }
}
