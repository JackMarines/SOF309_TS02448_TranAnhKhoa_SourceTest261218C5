package com.demo.testng.loginservlet;

import com.demo.servlet.LoginServlet;
import com.demo.testng.BaseServletTestNG;
import org.testng.annotations.Test;

/**
 * TC_NG_04 - LoginServlet.doGet khi ĐÃ đăng nhập -> redirect /packages, không hiện lại form (BR-AUTH-04.1).
 * Loại: Positive. Group: regression.
 */
public class TC_NG_04_LoginGetLoggedInServletTestNG extends BaseServletTestNG {

    @Test(groups = {"regression"}, description = "TC_NG_04 - LoginServlet.doGet đã đăng nhập -> redirect /packages")
    public void doGetDaDangNhap() throws Exception {
        loggedIn();

        new LoginServlet().doGet(req, resp);

        assertRedirectedTo("/packages");
        assertNotForwarded();
    }
}
