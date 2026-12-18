package com.demo.testng.logoutservlet;

import com.demo.servlet.LogoutServlet;
import com.demo.testng.BaseServletTestNG;
import org.testng.annotations.Test;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/**
 * TC_NG_07 - LogoutServlet.doGet: có session -> invalidate() rồi redirect /login; không có session -> vẫn redirect /login (BR-AUTH-04.5).
 * Loại: Positive. Group: regression.
 */
public class TC_NG_07_LogoutServletTestNG extends BaseServletTestNG {

    @Test(groups = {"regression"}, description = "TC_NG_07a - LogoutServlet có session -> invalidate + redirect /login")
    public void logoutCoSession() throws Exception {
        loggedIn();

        new LogoutServlet().doGet(req, resp);

        verify(session).invalidate();
        assertRedirectedTo("/login");
    }

    @Test(groups = {"regression"}, description = "TC_NG_07b - LogoutServlet không có session -> redirect /login, không lỗi")
    public void logoutKhongCoSession() throws Exception {
        noSession();

        new LogoutServlet().doGet(req, resp);

        verify(session, never()).invalidate();
        assertRedirectedTo("/login");
    }
}
