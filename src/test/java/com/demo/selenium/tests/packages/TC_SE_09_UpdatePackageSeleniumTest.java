package com.demo.selenium.tests.packages;

import com.demo.selenium.base.SeleniumBase;
import com.demo.selenium.base.TestData;
import com.demo.selenium.pages.PackagePage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * TC_SE_09 - Cập nhật gói: bấm Sửa, đổi dữ liệu, bấm Lưu phải cập nhật đúng bản ghi (BR-PKG-07). Loại: Positive.
 *
 * Expected suy ra từ BUSINESS_RULES.md. Test FAIL nếu form sửa không gửi đúng tham số id
 * (packages.jsp đặt tên trường ẩn là "packageId" còn PackageServlet đọc "id") - BUG-03.
 */
@DisplayName("TC_SE_09 - Cập nhật gói spa")
class TC_SE_09_UpdatePackageSeleniumTest extends SeleniumBase {

    @Test
    @DisplayName("Sửa gói: đổi tên và giá -> thông báo cập nhật, không sinh dòng trùng mã")
    void capNhatGoi() {
        String code = TestData.packageCode();
        PackagePage page = loginAs("admin", "Admin123");
        page.addPackage(code, "Tên cũ " + code, "100000", "10", "Chó Nhỏ");
        int id = page.getRowId(code);
        int rowsBefore = page.getRowCount();

        page.clickEdit(id);
        shot("buoc1-form-sua-da-nap");
        assertEquals(String.valueOf(id), page.getFormPackageId(), "Nút Sửa phải nạp id vào #package-id");
        assertEquals(code, page.getFormCode());

        page.setName("Tên mới " + code).setBasePrice("175000").clickSave();
        shot("buoc2-sau-khi-luu");

        assertEquals("Cập nhật gói chăm sóc thành công", page.getSuccessMessage(), "Lỗi hiển thị: " + page.getErrorMessage());
        assertEquals("Tên mới " + code, page.getRowName(code));
        assertEquals(175000.0, page.getRowBasePrice(code));
        assertEquals(id, page.getRowId(code), "Bản ghi giữ nguyên id");
        assertEquals(1, page.countRowsWithCode(code), "Không được có dòng trùng mã");
        assertEquals(rowsBefore, page.getRowCount(), "Sửa không làm tăng số dòng");
    }
}
