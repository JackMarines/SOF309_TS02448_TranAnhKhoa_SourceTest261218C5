package com.demo.testng.packageservlet;

import com.demo.model.PetPackage;
import com.demo.repository.DataStore;
import com.demo.servlet.PackageServlet;
import com.demo.testng.BaseServletTestNG;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;

/**
 * TC_NG_10 - PackageServlet.doPost (đã đăng nhập): thêm / sửa / xóa thành công và các trường hợp lỗi (BR-PKG-02..07).
 * Loại: Positive + Negative. Group: regression.
 */
public class TC_NG_10_CrudServletTestNG extends BaseServletTestNG {

    @DataProvider(name = "crudRequests")
    public Object[][] crudRequests() {
        return new Object[][]{
                // label, action, id, code, name, basePrice, dailySlots, petType, expectedAttr, expectedFragment, expectedSize
                {"(a) thêm mới hợp lệ", "save", null, "PK-100", "Chải Lông Dưỡng Ẩm", "300000", "12", "Chó & Mèo", "success", "Thêm", 6},
                {"(b) sửa hợp lệ (id=1, giữ nguyên mã)", "save", "1", "PK-001", "Tắm Sấy Thơm Mát V2", "270000", "18", "Chó Nhỏ", "success", "Cập nhật", 5},
                {"(c) xóa id=2", "delete", "2", null, null, null, null, null, "success", "xóa", 4},
                {"(d) thêm: giá = 0 (sai biên)", "save", null, "PK-101", "Gói Lỗi", "0", "10", "Mèo", "error", "Giá gói", 5},
                {"(e) thêm: giá không phải số", "save", null, "PK-102", "Gói Lỗi", "abc", "10", "Mèo", "error", "số hợp lệ", 5},
                {"(f) thêm: trùng mã PK-001 (khác hoa/thường)", "save", null, "pk-001", "Gói Lỗi", "100000", "10", "Mèo", "error", "đã tồn tại", 5},
                {"(g) sửa: id không tồn tại", "save", "999", "PK-999", "Gói Không Có", "100000", "10", "Mèo", "error", "Không tìm thấy", 5},
                {"(h) xóa: id không tồn tại", "delete", "999", null, null, null, null, null, "error", "Không tìm thấy", 5}
        };
    }

    @Test(dataProvider = "crudRequests", groups = {"regression"},
            description = "TC_NG_10 - PackageServlet.doPost thêm / sửa / xóa")
    public void doPostCrud(String label, String action, String id, String code, String name, String basePrice,
                           String dailySlots, String petType, String expectedAttr, String expectedFragment,
                           int expectedSize) throws Exception {
        loggedIn();
        param("action", action);
        param("id", id);
        param("code", code);
        param("name", name);
        param("basePrice", basePrice);
        param("dailySlots", dailySlots);
        param("petType", petType);

        new PackageServlet().doPost(req, resp);

        String message = (String) requestAttr(expectedAttr);
        assertTrue(message.contains(expectedFragment), "Thông báo '" + message + "' phải chứa '" + expectedFragment + "'");
        assertRequestAttrNotSet("success".equals(expectedAttr) ? "error" : "success");
        assertForwardedTo("/WEB-INF/views/packages.jsp");
        assertEquals(DataStore.getInstance().findAllPackages().size(), expectedSize, "Số gói sau thao tác");

        if (label.startsWith("(a)")) {
            assertNotNull(DataStore.getInstance().findPackageByCode("PK-100"));
        }
        if (label.startsWith("(b)")) {
            PetPackage updated = DataStore.getInstance().findPackageById(1);
            assertEquals(updated.getName(), "Tắm Sấy Thơm Mát V2");
            assertEquals(updated.getBasePrice(), 270000.0);
            assertEquals(updated.getDailySlots(), 18);
        }
        if (label.startsWith("(c)")) {
            assertNull(DataStore.getInstance().findPackageById(2));
        }
    }
}
