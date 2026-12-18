package com.demo.selenium.tests.packages;

import com.demo.selenium.base.SeleniumBase;
import com.demo.selenium.base.TestData;
import com.demo.selenium.pages.PackagePage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/** TC_SE_10 - Xóa gói chăm sóc (BR-PKG-07). Loại: Positive. */
@DisplayName("TC_SE_10 - Xóa gói spa")
class TC_SE_10_DeletePackageSeleniumTest extends SeleniumBase {

    @Test
    @DisplayName("Xóa gói vừa thêm -> thông báo xóa, dòng biến mất")
    void xoaGoi() {
        String code = TestData.packageCode();
        PackagePage page = loginAs("admin", "Admin123");
        page.addPackage(code, "Gói sẽ xóa " + code, "90000", "3", "Chó Nhỏ");
        int id = page.getRowId(code);
        int rowsBefore = page.getRowCount();
        shot("buoc1-truoc-khi-xoa");

        page.clickDelete(id);
        shot("buoc2-sau-khi-xoa");

        assertEquals("Đã xóa gói chăm sóc thành công", page.getSuccessMessage(), "Lỗi (nếu có): " + page.getErrorMessage());
        assertFalse(page.hasRow(code), "Dòng " + code + " phải biến mất");
        assertEquals(rowsBefore - 1, page.getRowCount());
    }
}
