package com.demo.selenium.tests.register;

import com.demo.selenium.base.SeleniumBase;
import com.demo.selenium.base.TestData;
import com.demo.selenium.pages.RegisterPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** TC_SE_05 - Đăng ký thất bại: server báo lỗi và giữ người dùng ở /register (BR-AUTH-03, BR-AUTH-04). Loại: Negative. */
@DisplayName("TC_SE_05 - Đăng ký thất bại")
class TC_SE_05_RegisterFailSeleniumTest extends SeleniumBase {

    static Stream<Arguments> invalidForms() {
        // Email dùng định dạng mà trình duyệt chấp nhận (type=email) để lỗi do server báo, không bị chặn ở trình duyệt.
        return Stream.of(
                Arguments.of("(a) trùng username admin", "admin", null, "Abc12345", "Abc12345", "Tên đăng nhập đã tồn tại"),
                Arguments.of("(b) xác nhận mật khẩu không khớp", null, null, "Abc12345", "Abc12346", "Xác nhận mật khẩu không khớp"),
                Arguments.of("(c) email thiếu dấu chấm ở domain", null, "abc@fpt", "Abc12345", "Abc12345", "Email không đúng định dạng"),
                Arguments.of("(d) mật khẩu không có chữ số", null, null, "abcdefgh", "abcdefgh", "Mật khẩu phải từ 6–32 ký tự"),
                Arguments.of("(e) username 2 ký tự", "ab", null, "Abc12345", "Abc12345", "Tên đăng nhập phải từ 3–20 ký tự")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidForms")
    @DisplayName("Dữ liệu sai -> hiện #error-msg, ở lại /register")
    void dangKyThatBai(String label, String username, String email, String password, String confirm, String expectedError) {
        String user = username != null ? username : TestData.username();
        String mail = email != null ? email : TestData.emailOf(user);

        RegisterPage page = new RegisterPage(driver, baseUrl).open();
        page.fillForm(user, mail, password, confirm).submit();
        shot("buoc-sau-khi-gui");

        assertTrue(page.getErrorMessage().contains(expectedError),
                "Thông báo lỗi thực tế: '" + page.getErrorMessage() + "', mong đợi chứa: '" + expectedError + "'");
        assertTrue(page.currentUrl().endsWith("/register"), "URL: " + page.currentUrl());
    }
}
