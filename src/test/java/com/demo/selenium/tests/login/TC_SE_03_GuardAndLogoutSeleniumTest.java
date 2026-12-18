package com.demo.selenium.tests.login;

import com.demo.selenium.base.SeleniumBase;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.PackagePage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** TC_SE_03 - Chưa đăng nhập thì /packages chuyển về /login; đăng xuất xong cũng bị chặn lại (BR-PKG-01, BR-AUTH-04.5). Loại: Negative. */
@DisplayName("TC_SE_03 - Chặn truy cập /packages khi chưa đăng nhập, đăng xuất")
class TC_SE_03_GuardAndLogoutSeleniumTest extends SeleniumBase {

    @Test
    @DisplayName("(a) Mở /packages khi chưa đăng nhập -> về /login")
    void chuaDangNhap() {
        PackagePage page = new PackagePage(driver, baseUrl).open();
        page.waitForUrlContaining("/login");
        shot("buoc-bi-chuyen-ve-login");

        assertTrue(page.currentUrl().contains("/login"), "URL: " + page.currentUrl());
        assertTrue(new LoginPage(driver, baseUrl).isLoginFormDisplayed());
    }

    @Test
    @DisplayName("(b) Đăng nhập, đăng xuất, rồi mở lại /packages -> về /login")
    void dangXuatRoiTruyCapLai() {
        PackagePage packagePage = loginAs("admin", "Admin123");

        LoginPage loginPage = packagePage.logout();
        shot("buoc-sau-khi-dang-xuat");
        assertTrue(loginPage.currentUrl().contains("/login"), "URL: " + loginPage.currentUrl());

        new PackagePage(driver, baseUrl).open().waitForUrlContaining("/login");
        assertTrue(driver.getCurrentUrl().contains("/login"), "URL: " + driver.getCurrentUrl());
    }
}
