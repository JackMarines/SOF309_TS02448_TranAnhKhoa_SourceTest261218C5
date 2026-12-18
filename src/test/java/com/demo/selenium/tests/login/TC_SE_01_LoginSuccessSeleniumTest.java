package com.demo.selenium.tests.login;

import com.demo.selenium.base.SeleniumBase;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.PackagePage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** TC_SE_01 - Đăng nhập thành công bằng từng tài khoản active (BR-AUTH-01, BR-AUTH-04). Loại: Positive. */
@DisplayName("TC_SE_01 - Đăng nhập thành công")
class TC_SE_01_LoginSuccessSeleniumTest extends SeleniumBase {

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "(a) admin, admin, Admin123",
            "(b) staff, staff, Staff123"
    })
    @DisplayName("Đăng nhập đúng -> /packages và hiện lời chào")
    void dangNhapThanhCong(String label, String username, String password) {
        LoginPage loginPage = new LoginPage(driver, baseUrl).open();
        shot("buoc1-form-dang-nhap");

        PackagePage packagePage = loginPage.loginSuccessfully(username, password);
        shot("buoc2-trang-goi-spa");

        assertTrue(packagePage.currentUrl().contains("/packages"), "URL: " + packagePage.currentUrl());
        assertTrue(packagePage.isWelcomeDisplayed());
        assertTrue(packagePage.getWelcomeText().contains(username), "Lời chào: " + packagePage.getWelcomeText());
    }
}
