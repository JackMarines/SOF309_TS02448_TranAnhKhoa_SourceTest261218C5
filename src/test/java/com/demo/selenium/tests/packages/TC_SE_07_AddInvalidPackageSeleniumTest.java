package com.demo.selenium.tests.packages;

import com.demo.selenium.base.SeleniumBase;
import com.demo.selenium.base.TestData;
import com.demo.selenium.pages.PackagePage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TC_SE_07 - Thêm gói với dữ liệu sai: báo lỗi, số dòng trong bảng không đổi (BR-PKG-02..06). Loại: Negative. */
@DisplayName("TC_SE_07 - Thêm gói spa không hợp lệ")
class TC_SE_07_AddInvalidPackageSeleniumTest extends SeleniumBase {

    static Stream<Arguments> invalidInputs() {
        // code == null nghĩa là dùng mã mới sinh ra, để lỗi cần kiểm tra không bị lỗi mã che mất
        return Stream.of(
                Arguments.of("(a) mã trùng PK-001", "PK-001", "Gói trùng mã", "100000", "10", "Chó Nhỏ", "đã tồn tại"),
                Arguments.of("(b) mã 2 ký tự", "AB", "Gói lỗi", "100000", "10", "Chó Nhỏ", "Mã gói phải từ 3–15 ký tự"),
                Arguments.of("(c) tên 1 ký tự", null, "A", "100000", "10", "Chó Nhỏ", "Tên gói phải từ 2–100 ký tự"),
                Arguments.of("(d) giá 20.000.001 (vượt biên)", null, "Gói lỗi", "20000001", "10", "Chó Nhỏ", "Giá gói cơ bản"),
                Arguments.of("(e) số suất 101 (vượt biên)", null, "Gói lỗi", "100000", "101", "Chó Nhỏ", "Số suất nhận mỗi ngày"),
                Arguments.of("(f) loại thú cưng 1 ký tự", null, "Gói lỗi", "100000", "10", "C", "Loại thú cưng phải từ 2–40 ký tự")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidInputs")
    @DisplayName("Dữ liệu sai -> #error-msg, không thêm dòng")
    void themGoiLoi(String label, String code, String name, String basePrice, String dailySlots, String petType, String expectedError) {
        String usedCode = code != null ? code : TestData.packageCode();
        PackagePage page = loginAs("admin", "Admin123");
        int before = page.getRowCount();

        page.addPackage(usedCode, name, basePrice, dailySlots, petType);
        shot("buoc-sau-khi-luu");

        assertTrue(page.getErrorMessage().contains(expectedError),
                "Thông báo lỗi thực tế: '" + page.getErrorMessage() + "'");
        assertEquals("", page.getSuccessMessage());
        assertEquals(before, page.getRowCount(), "Số dòng phải giữ nguyên");
    }
}
