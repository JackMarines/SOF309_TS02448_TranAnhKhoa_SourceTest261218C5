package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** Lớp cơ sở của các Page Object: gom các thao tác Selenium lặp lại. */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final String baseUrl;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    protected void open(String path) {
        driver.get(baseUrl + path);
    }

    protected void type(By locator, String text) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        element.clear();
        if (text != null && !text.isEmpty()) {
            element.sendKeys(text);
        }
    }

    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    protected boolean exists(By locator) {
        return !driver.findElements(locator).isEmpty();
    }

    /** Văn bản của phần tử, hoặc chuỗi rỗng nếu phần tử không có trên trang. */
    protected String textOrEmpty(By locator) {
        var found = driver.findElements(locator);
        return found.isEmpty() ? "" : found.get(0).getText().trim();
    }

    protected String valueOf(By locator) {
        return driver.findElement(locator).getAttribute("value");
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    /** Chờ URL chứa chuỗi mong đợi (sau khi server redirect). */
    public void waitForUrlContaining(String fragment) {
        wait.until(ExpectedConditions.urlContains(fragment));
    }
}
