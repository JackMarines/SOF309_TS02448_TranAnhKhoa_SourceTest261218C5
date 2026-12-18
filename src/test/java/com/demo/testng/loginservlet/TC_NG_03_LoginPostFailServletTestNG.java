package com.demo.testng.loginservlet;

import com.demo.servlet.LoginServlet;
import com.demo.testng.BaseServletTestNG;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.testng.Assert.assertTrue;

/**
 * TC_NG_03 - LoginServlet.doPost sai thông tin / tài khoản bị khóa -> gán error và forward lại login.jsp (BR-AUTH-04.2).
 * Loại: Negative. Group: regression.
 */
public class TC_NG_03_LoginPostFailServletTestNG extends BaseServletTestNG {

    @DataProvider(name = "invalidLogins")
    public Object[][] invalidLogins() {
        return new Object[][]{
                // label, username, password, expectedErrorFragment
                {"(a) sai mật khẩu", "admin", "Sai12345", "không đúng"},
                {"(b) username không tồn tại", "ghost_user", "Admin123", "không đúng"},
                {"(c) username rỗng", "", "Admin123", "không đúng"},
                {"(d) password null", "admin", null, "không đúng"},
                {"(e) tài khoản bị khóa + đúng mật khẩu", "locked", "Locked123", "khóa"}
        };
    }

    @Test(dataProvider = "invalidLogins", groups = {"regression"},
            description = "TC_NG_03 - LoginServlet.doPost thất bại -> error + forward login.jsp")
    public void doPostThatBai(String label, String username, String password, String errorFragment) throws Exception {
        param("username", username);
        param("password", password);

        new LoginServlet().doPost(req, resp);

        String error = (String) requestAttr("error");
        assertTrue(error.contains(errorFragment), "Thông báo lỗi '" + error + "' phải chứa '" + errorFragment + "'");
        assertForwardedTo("/WEB-INF/views/login.jsp");
        assertNotRedirected();
        verify(session, never()).setAttribute(eq("currentUser"), any());
    }
}
