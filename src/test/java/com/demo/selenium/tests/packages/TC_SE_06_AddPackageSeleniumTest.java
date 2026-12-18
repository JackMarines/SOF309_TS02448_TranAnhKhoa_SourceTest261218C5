package com.demo.selenium.tests.packages;

import com.demo.selenium.base.SeleniumBase;
import com.demo.selenium.base.TestData;
import com.demo.selenium.pages.PackagePage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TC_SE_06 - Thêm gói chăm sóc mới qua form (BR-PKG-02..07). Loại: Positive. */
@DisplayName("TC_SE_06 - Thêm gói spa")
class TC_SE_06_AddPackageSeleniumTest extends SeleniumBase {

    @Test
    @DisplayName("Thêm gói hợp lệ -> thông báo thành công, dòng mới xuất hiện trong bảng")
    void themGoi() {
        String code = TestData.packageCode();
        PackagePage page = loginAs("admin", "Admin123");
        int before = page.getRowCount();

        page.fillForm(code, "Massage Thư Giãn " + code, "320000", "6", "Mèo Anh");
        shot("buoc1-form-da-dien");
        page.clickSave();
        shot("buoc2-sau-khi-luu");

        assertEquals("Thêm gói chăm sóc mới thành công", page.getSuccessMessage(), "Lỗi (nếu có): " + page.getErrorMessage());
        assertTrue(page.hasRow(code), "Bảng phải có dòng " + code);
        assertEquals("Massage Thư Giãn " + code, page.getRowName(code));
        assertEquals(320000.0, page.getRowBasePrice(code));
        assertEquals(6, page.getRowDailySlots(code));
        assertEquals(before + 1, page.getRowCount());
    }
}
