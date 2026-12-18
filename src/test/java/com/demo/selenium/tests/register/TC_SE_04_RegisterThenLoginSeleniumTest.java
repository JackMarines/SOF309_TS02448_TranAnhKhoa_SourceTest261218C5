package com.demo.selenium.tests.register;

import com.demo.selenium.base.SeleniumBase;
import com.demo.selenium.base.TestData;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import com.demo.selenium.pages.PackagePage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** TC_SE_04 - Đăng ký tài khoản mới rồi đăng nhập bằng tài khoản đó (BR-AUTH-03, BR-AUTH-04). Loại: Positive. */
@DisplayName("TC_SE_04 - Đăng ký thành công rồi đăng nhập")
class TC_SE_04_RegisterThenLoginSeleniumTest extends SeleniumBase {

    @Test
    @DisplayName("Đăng ký username mới -> /login?registered=true -> đăng nhập được")
    void dangKyRoiDangNhap() {
        String username = TestData.username();
        String password = "Abc12345";

        RegisterPage registerPage = new RegisterPage(driver, baseUrl).open();
        shot("buoc1-form-dang-ky");
        LoginPage loginPage = registerPage.registerSuccessfully(username, TestData.emailOf(username), password);
        shot("buoc2-sau-khi-dang-ky");

        assertTrue(loginPage.currentUrl().contains("/login?registered=true"), "URL: " + loginPage.currentUrl());
        assertTrue(loginPage.getSuccessMessage().contains("Đăng ký tài khoản thành công"),
                "Thông báo: " + loginPage.getSuccessMessage());

        PackagePage packagePage = loginPage.loginSuccessfully(username, password);
        shot("buoc3-dang-nhap-bang-tai-khoan-moi");

        assertTrue(packagePage.currentUrl().contains("/packages"));
        assertTrue(packagePage.getWelcomeText().contains(username), "Lời chào: " + packagePage.getWelcomeText());
    }
}
