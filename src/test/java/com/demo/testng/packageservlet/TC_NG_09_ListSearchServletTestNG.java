package com.demo.testng.packageservlet;

import com.demo.model.PetPackage;
import com.demo.servlet.PackageServlet;
import com.demo.testng.BaseServletTestNG;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.assertEquals;

/**
 * TC_NG_09 - PackageServlet.doGet khi đã đăng nhập: liệt kê / tìm kiếm rồi forward packages.jsp (BR-PKG-01, BR-PKG-07).
 * Loại: Positive. Group: smoke, regression.
 */
public class TC_NG_09_ListSearchServletTestNG extends BaseServletTestNG {

    @DataProvider(name = "keywords")
    public Object[][] keywords() {
        return new Object[][]{
                // label, keyword, expectedCount
                {"(a) không có keyword -> toàn bộ", null, 5},
                {"(b) keyword rỗng -> toàn bộ", "", 5},
                {"(c) keyword 'pk-001' (không phân biệt hoa/thường)", "pk-001", 1},
                {"(d) keyword 'CHÓ' khớp theo loại thú cưng", "CHÓ", 3},
                {"(e) keyword không khớp -> danh sách rỗng", "zzz-khong-co", 0}
        };
    }

    @Test(dataProvider = "keywords", groups = {"smoke", "regression"},
            description = "TC_NG_09 - PackageServlet.doGet đã đăng nhập -> packages + forward packages.jsp")
    @SuppressWarnings("unchecked")
    public void doGetLietKeTimKiem(String label, String keyword, int expectedCount) throws Exception {
        loggedIn();
        param("keyword", keyword);

        new PackageServlet().doGet(req, resp);

        List<PetPackage> packages = (List<PetPackage>) requestAttr("packages");
        assertEquals(packages.size(), expectedCount);
        assertForwardedTo("/WEB-INF/views/packages.jsp");
        assertNotRedirected();
    }
}
