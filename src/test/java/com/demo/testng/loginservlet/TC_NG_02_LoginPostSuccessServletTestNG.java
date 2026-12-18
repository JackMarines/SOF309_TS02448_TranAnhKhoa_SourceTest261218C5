package com.demo.testng.loginservlet;

import com.demo.model.User;
import com.demo.servlet.LoginServlet;
import com.demo.testng.BaseServletTestNG;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * TC_NG_02 - LoginServlet.doPost đăng nhập hợp lệ -> lưu currentUser và redirect /packages (BR-AUTH-04.2).
 * Loại: Positive. Group: smoke, regression.
 */
public class TC_NG_02_LoginPostSuccessServletTestNG extends BaseServletTestNG {

    @DataProvider(name = "validLogins")
    public Object[][] validLogins() {
        return new Object[][]{
                // username, password, expectedRole
                {"admin", "Admin123", "ADMIN"},
                {"staff", "Staff123", "USER"}
        };
    }

    @Test(dataProvider = "validLogins", groups = {"smoke", "regression"},
            description = "TC_NG_02 - LoginServlet.doPost hợp lệ -> redirect /packages")
    public void doPostHopLe(String username, String password, String expectedRole) throws Exception {
        param("username", username);
        param("password", password);

        new LoginServlet().doPost(req, resp);

        ArgumentCaptor<Object> userCaptor = ArgumentCaptor.forClass(Object.class);
        verify(session).setAttribute(eq("currentUser"), userCaptor.capture());
        User saved = (User) userCaptor.getValue();
        assertEquals(saved.getUsername(), username);
        assertEquals(saved.getRole(), expectedRole);
        assertTrue(saved.isActive());

        assertRedirectedTo("/packages");
        assertNotForwarded();
    }
}
