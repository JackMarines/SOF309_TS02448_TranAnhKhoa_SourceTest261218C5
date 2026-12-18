package com.demo.selenium.tests.login;

import com.demo.selenium.base.SeleniumBase;
import com.demo.selenium.pages.LoginPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TC_SE_02 - Đăng nhập thất bại: sai mật khẩu, sai tài khoản, tài khoản bị khóa (BR-AUTH-01, BR-AUTH-04). Loại: Negative. */
@DisplayName("TC_SE_02 - Đăng nhập thất bại")
class TC_SE_02_LoginFailSeleniumTest extends SeleniumBase {

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "(a) sai mật khẩu, admin, Sai12345, Tên đăng nhập hoặc mật khẩu không đúng",
            "(b) tài khoản không tồn tại, ghost_user, Admin123, Tên đăng nhập hoặc mật khẩu không đúng",
            "(c) tài khoản bị khóa, locked, Locked123, Tài khoản đã bị khóa"
    })
    @DisplayName("Đăng nhập sai -> hiện #error-msg, ở lại trang login")
    void dangNhapThatBai(String label, String username, String password, String expectedError) {
        LoginPage page = new LoginPage(driver, baseUrl).open();

        page.login(username, password);
        shot("buoc-sau-khi-gui");

        assertTrue(page.getErrorMessage().contains(expectedError),
                "Thông báo lỗi thực tế: '" + page.getErrorMessage() + "'");
        assertTrue(page.isLoginFormDisplayed(), "Form đăng nhập phải hiện lại");
        assertFalse(page.currentUrl().contains("/packages"), "URL: " + page.currentUrl());
    }
}
