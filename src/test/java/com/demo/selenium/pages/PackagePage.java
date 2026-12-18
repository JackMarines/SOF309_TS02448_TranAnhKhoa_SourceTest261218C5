package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Page Object cho /packages (danh sách, tìm kiếm, thêm / sửa / xóa gói chăm sóc thú cưng). */
public class PackagePage extends BasePage {

    private static final By WELCOME = By.id("welcome-user");
    private static final By BTN_LOGOUT = By.id("btn-logout");
    private static final By SUCCESS_MSG = By.id("success-msg");
    private static final By ERROR_MSG = By.id("error-msg");

    private static final By PACKAGE_ID = By.id("package-id");
    private static final By CODE = By.id("code");
    private static final By NAME = By.id("name");
    private static final By BASE_PRICE = By.id("basePrice");
    private static final By DAILY_SLOTS = By.id("dailySlots");
    private static final By PET_TYPE = By.id("petType");
    private static final By BTN_SAVE = By.id("btn-save");
    private static final By BTN_RESET = By.id("btn-reset");

    private static final By SEARCH_INPUT = By.id("search-input");
    private static final By BTN_SEARCH = By.id("btn-search");
    private static final By ROWS = By.cssSelector("#package-table tbody tr");

    public PackagePage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public PackagePage open() {
        open("/packages");
        return this;
    }

    // ---------- Phiên làm việc ----------

    public String getWelcomeText() {
        return textOrEmpty(WELCOME);
    }

    public boolean isWelcomeDisplayed() {
        return exists(WELCOME);
    }

    public LoginPage logout() {
        click(BTN_LOGOUT);
        waitForUrlContaining("/login");
        return new LoginPage(driver, baseUrl);
    }

    // ---------- Form thêm / sửa ----------

    public PackagePage fillForm(String code, String name, String basePrice, String dailySlots, String petType) {
        type(CODE, code);
        type(NAME, name);
        type(BASE_PRICE, basePrice);
        type(DAILY_SLOTS, dailySlots);
        type(PET_TYPE, petType);
        return this;
    }

    public PackagePage setName(String name) {
        type(NAME, name);
        return this;
    }

    public PackagePage setBasePrice(String basePrice) {
        type(BASE_PRICE, basePrice);
        return this;
    }

    /** Bấm "Lưu gói" rồi chờ trang nạp lại và hiện thông báo thành công hoặc lỗi. */
    public PackagePage clickSave() {
        click(BTN_SAVE);
        waitForResultMessage();
        return this;
    }

    public PackagePage clickReset() {
        click(BTN_RESET);
        return this;
    }

    /** Thêm một gói qua form. */
    public PackagePage addPackage(String code, String name, String basePrice, String dailySlots, String petType) {
        return fillForm(code, name, basePrice, dailySlots, petType).clickSave();
    }

    // ---------- Tìm kiếm, sửa, xóa ----------

    public PackagePage search(String keyword) {
        type(SEARCH_INPUT, keyword);
        click(BTN_SEARCH);
        wait.until(ExpectedConditions.urlContains("keyword="));
        return this;
    }

    public PackagePage clickEdit(int id) {
        click(By.id("btn-edit-" + id));
        return this;
    }

    public PackagePage clickDelete(int id) {
        click(By.id("btn-delete-" + id));
        waitForResultMessage();
        return this;
    }

    private void waitForResultMessage() {
        wait.until(ExpectedConditions.or(
                ExpectedConditions.presenceOfElementLocated(SUCCESS_MSG),
                ExpectedConditions.presenceOfElementLocated(ERROR_MSG)));
    }

    // ---------- Đọc kết quả ----------

    public String getSuccessMessage() {
        return textOrEmpty(SUCCESS_MSG);
    }

    public String getErrorMessage() {
        return textOrEmpty(ERROR_MSG);
    }

    public int getRowCount() {
        return driver.findElements(ROWS).size();
    }

    public boolean hasRow(String code) {
        return exists(rowOf(code));
    }

    public int countRowsWithCode(String code) {
        return driver.findElements(rowOf(code)).size();
    }

    /** ID (cột 1) của dòng có mã gói tương ứng. */
    public int getRowId(String code) {
        return Integer.parseInt(cell(code, 1));
    }

    public String getRowName(String code) {
        return cell(code, 3);
    }

    /** Giá cơ bản hiển thị ở cột 4 (JSP in kiểu double, ví dụ 250000.0). */
    public double getRowBasePrice(String code) {
        return Double.parseDouble(cell(code, 4));
    }

    public int getRowDailySlots(String code) {
        return Integer.parseInt(cell(code, 5));
    }

    public String getFormPackageId() {
        return valueOf(PACKAGE_ID);
    }

    public String getFormCode() {
        return valueOf(CODE);
    }

    public String getFormName() {
        return valueOf(NAME);
    }

    private By rowOf(String code) {
        return By.cssSelector("tr[data-package-code='" + code + "']");
    }

    private String cell(String code, int columnIndex) {
        WebElement row = driver.findElement(rowOf(code));
        return row.findElement(By.cssSelector("td:nth-child(" + columnIndex + ")")).getText().trim();
    }
}
