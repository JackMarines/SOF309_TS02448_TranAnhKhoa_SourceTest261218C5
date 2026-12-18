package com.demo.testng.loginservlet;

import com.demo.servlet.LoginServlet;
import com.demo.testng.BaseServletTestNG;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.assertNotNull;

/**
 * TC_NG_01 - LoginServlet.doGet khi chưa đăng nhập -> forward login.jsp (BR-AUTH-04.1).
 * Loại: Positive. Group: smoke, regression.
 */
public class TC_NG_01_LoginGetServletTestNG extends BaseServletTestNG {

    @DataProvider(name = "notLoggedIn")
    public Object[][] notLoggedIn() {
        return new Object[][]{
                // label, sessionKind, registeredParam
                {"(a) getSession(false) == null", "NO_SESSION", null},
                {"(b) session tồn tại nhưng currentUser == null", "NO_USER", null},
                {"(c) có ?registered=true -> hiển thị thông báo thành công", "NO_SESSION", "true"}
        };
    }

    @Test(dataProvider = "notLoggedIn", groups = {"smoke", "regression"},
            description = "TC_NG_01 - LoginServlet.doGet chưa đăng nhập -> forward login.jsp")
    public void doGetChuaDangNhap(String label, String sessionKind, String registered) throws Exception {
        if ("NO_SESSION".equals(sessionKind)) {
            noSession();
        } else {
            sessionWithoutUser();
        }
        param("registered", registered);

        new LoginServlet().doGet(req, resp);

        assertForwardedTo("/WEB-INF/views/login.jsp");
        assertNotRedirected();
        if ("true".equals(registered)) {
            assertNotNull(requestAttr("success"), "Phải có thông báo đăng ký thành công");
        } else {
            assertRequestAttrNotSet("success");
        }
    }
}
