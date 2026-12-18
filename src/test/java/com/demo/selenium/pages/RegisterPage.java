package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page Object cho /register. */
public class RegisterPage extends BasePage {

    private static final By USERNAME = By.id("username");
    private static final By EMAIL = By.id("email");
    private static final By PASSWORD = By.id("password");
    private static final By CONFIRM = By.id("confirmPassword");
    private static final By BTN_REGISTER = By.id("btn-register");
    private static final By ERROR_MSG = By.id("error-msg");

    public RegisterPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public RegisterPage open() {
        open("/register");
        return this;
    }

    public RegisterPage fillForm(String username, String email, String password, String confirmPassword) {
        type(USERNAME, username);
        type(EMAIL, email);
        type(PASSWORD, password);
        type(CONFIRM, confirmPassword);
        return this;
    }

    public RegisterPage submit() {
        click(BTN_REGISTER);
        return this;
    }

    /** Đăng ký hợp lệ: server redirect sang /login?registered=true. */
    public LoginPage registerSuccessfully(String username, String email, String password) {
        fillForm(username, email, password, password).submit();
        waitForUrlContaining("registered=true");
        return new LoginPage(driver, baseUrl);
    }

    public String getErrorMessage() {
        return textOrEmpty(ERROR_MSG);
    }
}
