package com.demo.testng;

import com.demo.model.User;
import com.demo.repository.DataStore;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Lớp dùng chung cho các test Servlet (TestNG + Mockito).
 * Trước MỖI lần chạy (kể cả mỗi dòng @DataProvider): reset DataStore và tạo lại các mock.
 * getContextPath() trả về "" nên sendRedirect("/packages") là chuỗi đầy đủ.
 */
@Listeners(ExtentTestNGListener.class)
public abstract class BaseServletTestNG {

    protected HttpServletRequest req;
    protected HttpServletResponse resp;
    protected HttpSession session;
    protected RequestDispatcher dispatcher;

    // alwaysRun = true: vẫn chạy khi lọc theo group (ví dụ -Dgroups=smoke)
    @BeforeMethod(alwaysRun = true)
    public void baseSetUp() {
        DataStore.getInstance().reset();

        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(req.getContextPath()).thenReturn("");
        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
        when(req.getSession(true)).thenReturn(session);
        when(req.getSession()).thenReturn(session);
    }

    // ---------- Chuẩn bị dữ liệu / session ----------

    protected void param(String name, String value) {
        when(req.getParameter(name)).thenReturn(value);
    }

    /** Session tồn tại và đã đăng nhập (currentUser = admin). */
    protected void loggedIn() {
        User admin = DataStore.getInstance().findUserByUsername("admin");
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(admin);
    }

    /** req.getSession(false) trả về null (chưa có session). */
    protected void noSession() {
        when(req.getSession(false)).thenReturn(null);
    }

    /** Session tồn tại nhưng chưa có currentUser. */
    protected void sessionWithoutUser() {
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(null);
    }

    // ---------- Kiểm tra kết quả ----------

    /** Lấy giá trị servlet đã req.setAttribute(name, ...) (phải được gọi đúng 1 lần). */
    protected Object requestAttr(String name) {
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(req).setAttribute(eq(name), captor.capture());
        return captor.getValue();
    }

    protected void assertRequestAttrNotSet(String name) {
        verify(req, never()).setAttribute(eq(name), any());
    }

    protected void assertForwardedTo(String path) throws Exception {
        verify(req).getRequestDispatcher(path);
        verify(dispatcher).forward(req, resp);
    }

    protected void assertNotForwarded() throws Exception {
        verify(req, never()).getRequestDispatcher(anyString());
        verify(dispatcher, never()).forward(any(), any());
    }

    protected void assertRedirectedTo(String url) throws Exception {
        verify(resp).sendRedirect(url);
    }

    protected void assertNotRedirected() throws Exception {
        verify(resp, never()).sendRedirect(anyString());
    }
}
