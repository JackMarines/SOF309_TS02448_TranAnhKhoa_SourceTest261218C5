package com.demo.selenium.base;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.model.Media;
import com.demo.repository.DataStore;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.PackagePage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Base64;

/**
 * Lớp nền cho mọi test Selenium:
 * - bảo đảm có server (nhúng hoặc -DbaseUrl) và reset DataStore trước mỗi test khi server nhúng;
 * - mở Chrome mới cho mỗi lần chạy, nên mỗi test có session sạch;
 * - chụp ảnh vào target/screenshots/ ở các bước quan trọng và khi test kết thúc.
 *
 * Tùy chọn: -Dheadless=true chạy Chrome không hiện cửa sổ.
 */
@ExtendWith(ScreenshotExtension.class)
public abstract class SeleniumBase {

    private static final Path SCREENSHOT_DIR = Path.of("target", "screenshots");

    protected WebDriver driver;
    protected String baseUrl;
    private String currentName = "test";
    private ExtentTest extentTest;

    @BeforeAll
    static void startServer() throws Exception {
        EmbeddedServer.start();
    }

    @BeforeEach
    void setUpBase(TestInfo info) {
        if (EmbeddedServer.isEmbedded()) {
            DataStore.getInstance().reset();
        }
        baseUrl = EmbeddedServer.baseUrl();
        currentName = sanitize(info.getDisplayName());
        extentTest = ExtentManager.get().createTest(getClass().getSimpleName() + " | " + info.getDisplayName());

        ChromeOptions options = new ChromeOptions();
        if (Boolean.getBoolean("headless")) {
            options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");
        }
        options.addArguments("--window-size=1280,900", "--remote-allow-origins=*");
        driver = new ChromeDriver(options);
    }

    @AfterEach
    void tearDownBase() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    // ---------- Tiện ích dùng chung ----------

    /** Mở /login, đăng nhập thành công và trả về trang gói spa. */
    protected PackagePage loginAs(String username, String password) {
        return new LoginPage(driver, baseUrl).open().loginSuccessfully(username, password);
    }

    /** Chụp ảnh ở một bước quan trọng: target/screenshots/<Class>_<test>_<bước>.png và đính vào Extent Report. */
    protected void shot(String step) {
        String base64 = takeScreenshot(sanitize(step));
        if (base64 != null) {
            extentTest.info("Bước: " + step, media(base64));
        }
    }

    /** Ghi kết quả cuối cùng vào Extent Report kèm ảnh (gọi từ ScreenshotExtension). */
    void reportResult(Throwable failure) {
        String base64 = takeScreenshot(failure == null ? "RESULT_PASS" : "RESULT_FAIL");
        if (failure == null) {
            if (base64 != null) {
                extentTest.pass("Test đạt (PASS)", media(base64));
            } else {
                extentTest.pass("Test đạt (PASS)");
            }
        } else {
            extentTest.fail(failure);
            if (base64 != null) {
                extentTest.fail("Ảnh màn hình khi thất bại", media(base64));
            }
        }
    }

    private String takeScreenshot(String label) {
        if (driver == null) {
            return null;
        }
        try {
            Files.createDirectories(SCREENSHOT_DIR);
            File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String fileName = getClass().getSimpleName() + "_" + currentName + "_" + label + ".png";
            Files.copy(source.toPath(), SCREENSHOT_DIR.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            return Base64.getEncoder().encodeToString(Files.readAllBytes(source.toPath()));
        } catch (IOException | RuntimeException e) {
            System.err.println("Không chụp được ảnh màn hình: " + e.getMessage());
            return null;
        }
    }

    private static Media media(String base64) {
        return MediaEntityBuilder.createScreenCaptureFromBase64String(base64).build();
    }

    private static String sanitize(String text) {
        String cleaned = text.replaceAll("[^A-Za-z0-9]+", "_").replaceAll("^_+|_+$", "");
        return cleaned.length() > 50 ? cleaned.substring(0, 50) : cleaned;
    }
}
