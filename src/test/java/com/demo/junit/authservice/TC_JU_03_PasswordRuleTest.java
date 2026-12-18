package com.demo.junit.authservice;

import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** TC_JU_03 - [BVA+EP] Quy tắc mật khẩu 6–32 ký tự, không khoảng trắng, có chữ + số (BR-AUTH-02). Loại: Positive + Negative. */
@DisplayName("TC_JU_03 - AuthService.isValidPassword: quy tắc mật khẩu")
class TC_JU_03_PasswordRuleTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    static Stream<Arguments> passwords() {
        return Stream.of(
                Arguments.of("(a) 6 ký tự - biên dưới hợp lệ", "Abc123", true),
                Arguments.of("(b) 5 ký tự - dưới biên", "Ab123", false),
                Arguments.of("(c) 32 ký tự - biên trên hợp lệ", "a1".repeat(16), true),
                Arguments.of("(d) 33 ký tự - vượt biên", "a1".repeat(16) + "b", false),
                Arguments.of("(e) toàn chữ thường + số", "abc123", true),
                Arguments.of("(f) chỉ có chữ, không có số", "abcdef", false),
                Arguments.of("(g) chỉ có số, không có chữ", "123456", false),
                Arguments.of("(h) chứa khoảng trắng giữa", "Abc 123", false),
                Arguments.of("(i) chứa tab cuối", "Abc123\t", false),
                Arguments.of("(j) toàn khoảng trắng 6 ký tự", "      ", false),
                Arguments.of("(k) chuỗi rỗng", "", false),
                Arguments.of("(l) null", null, false)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("passwords")
    @DisplayName("isValidPassword theo BR-AUTH-02")
    void validatePassword(String label, String password, boolean expected) {
        assertEquals(expected, authService.isValidPassword(password));
    }
}
