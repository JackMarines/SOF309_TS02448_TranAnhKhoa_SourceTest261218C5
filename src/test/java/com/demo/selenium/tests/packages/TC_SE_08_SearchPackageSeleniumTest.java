package com.demo.selenium.tests.packages;

import com.demo.selenium.base.SeleniumBase;
import com.demo.selenium.base.TestData;
import com.demo.selenium.pages.PackagePage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TC_SE_08 - Tìm kiếm theo mã, tên, loại thú cưng (không phân biệt hoa/thường), không có kết quả, từ khóa rỗng (BR-PKG-07). Loại: Positive. */
@DisplayName("TC_SE_08 - Tìm kiếm gói spa")
class TC_SE_08_SearchPackageSeleniumTest extends SeleniumBase {

    @Test
    @DisplayName("Tìm theo mã / tên / loại thú cưng, không có kết quả, từ khóa rỗng")
    void timKiem() {
        String code = TestData.packageCode();
        String name = "Kiểm tra " + code;
        PackagePage page = loginAs("admin", "Admin123");
        page.addPackage(code, name, "200000", "5", "Thú lạ " + code);

        // (a) theo mã, viết thường: đúng 1 dòng
        page.search(code.toLowerCase());
        shot("buoc-a-tim-theo-ma");
        assertEquals(1, page.getRowCount(), "Tìm theo mã " + code);
        assertTrue(page.hasRow(code));

        // (b) theo tên, viết hoa
        page.search(name.toUpperCase());
        assertTrue(page.hasRow(code), "Tìm theo tên viết hoa");
        assertEquals(1, page.getRowCount());

        // (c) theo loại thú cưng
        page.search("thú lạ " + code.toLowerCase());
        assertTrue(page.hasRow(code), "Tìm theo loại thú cưng");

        // (d) không có kết quả
        page.search("zzz-khong-co-goi-nay");
        shot("buoc-d-khong-co-ket-qua");
        assertEquals(0, page.getRowCount(), "Từ khóa không khớp phải cho bảng rỗng");

        // (e) từ khóa rỗng: trả toàn bộ, gồm 5 gói gốc và gói vừa thêm
        page.search("");
        assertTrue(page.getRowCount() >= 6, "Số dòng: " + page.getRowCount());
        assertTrue(page.hasRow("PK-001") && page.hasRow(code));
    }
}
