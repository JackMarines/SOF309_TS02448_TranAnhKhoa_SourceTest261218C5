package com.demo.testng.packageservlet;

import com.demo.repository.DataStore;
import com.demo.servlet.PackageServlet;
import com.demo.testng.BaseServletTestNG;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNull;

/**
 * TC_NG_08 - Truy cập /packages khi chưa đăng nhập phải bị chặn, cả GET lẫn POST (BR-PKG-01).
 * Loại: Negative. Group: regression.
 *
 * Expected suy ra từ BUSINESS_RULES.md. Các dòng doPost (b), (d) sẽ FAIL nếu PackageServlet.doPost
 * không kiểm tra đăng nhập (BUG-02).
 */
public class TC_NG_08_AuthGuardServletTestNG extends BaseServletTestNG {

    @DataProvider(name = "unauthenticatedRequests")
    public Object[][] unauthenticatedRequests() {
        return new Object[][]{
                // label, method, sessionKind
                {"(a) doGet, getSession(false) == null", "GET", "NO_SESSION"},
                {"(b) doPost, getSession(false) == null, dữ liệu hợp lệ", "POST", "NO_SESSION"},
                {"(c) doGet, session tồn tại nhưng currentUser == null", "GET", "NO_USER"},
                {"(d) doPost, session tồn tại nhưng currentUser == null", "POST", "NO_USER"}
        };
    }

    @Test(dataProvider = "unauthenticatedRequests", groups = {"regression"},
            description = "TC_NG_08 - PackageServlet chặn truy cập khi chưa đăng nhập")
    public void chanKhiChuaDangNhap(String label, String method, String sessionKind) throws Exception {
        if ("NO_SESSION".equals(sessionKind)) {
            noSession();
        } else {
            sessionWithoutUser();
        }

        PackageServlet servlet = new PackageServlet();
        if ("POST".equals(method)) {
            param("action", "save");
            param("code", "PK-100");
            param("name", "Gói trái phép");
            param("basePrice", "100000");
            param("dailySlots", "10");
            param("petType", "Chó Nhỏ");
            servlet.doPost(req, resp);
        } else {
            servlet.doGet(req, resp);
        }

        assertRedirectedTo("/login");
        assertNotForwarded();

        assertEquals(DataStore.getInstance().findAllPackages().size(), 5, "Số gói phải giữ nguyên");
        assertNull(DataStore.getInstance().findPackageByCode("PK-100"), "PK-100 không được thêm khi chưa đăng nhập");
    }
}
