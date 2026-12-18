package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page Object cho /login. */
public class LoginPage extends BasePage {

    private static final By USERNAME = By.id("username");
    private static final By PASSWORD = By.id("password");
    private static final By BTN_LOGIN = By.id("btn-login");
    private static final By LINK_REGISTER = By.id("link-register");
    private static final By ERROR_MSG = By.id("error-msg");
    private static final By SUCCESS_MSG = By.id("success-msg");

    public LoginPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public LoginPage open() {
        open("/login");
        return this;
    }

    /** Nhập thông tin và bấm đăng nhập; ở lại trang hiện tại (dùng cho trường hợp đăng nhập thất bại). */
    public LoginPage login(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        click(BTN_LOGIN);
        return this;
    }

    /** Đăng nhập thành công: chờ chuyển sang /packages. */
    public PackagePage loginSuccessfully(String username, String password) {
        login(username, password);
        waitForUrlContaining("/packages");
        return new PackagePage(driver, baseUrl);
    }

    public RegisterPage clickRegisterLink() {
        click(LINK_REGISTER);
        waitForUrlContaining("/register");
        return new RegisterPage(driver, baseUrl);
    }

    public String getErrorMessage() {
        return textOrEmpty(ERROR_MSG);
    }

    public String getSuccessMessage() {
        return textOrEmpty(SUCCESS_MSG);
    }

    public boolean isLoginFormDisplayed() {
        return exists(BTN_LOGIN);
    }
}
