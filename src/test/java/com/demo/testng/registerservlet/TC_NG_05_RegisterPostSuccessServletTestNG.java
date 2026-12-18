package com.demo.testng.registerservlet;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.servlet.RegisterServlet;
import com.demo.testng.BaseServletTestNG;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

/**
 * TC_NG_05 - RegisterServlet.doPost hợp lệ -> lưu tài khoản và redirect /login?registered=true (BR-AUTH-04.4).
 * Loại: Positive. Group: smoke, regression.
 */
public class TC_NG_05_RegisterPostSuccessServletTestNG extends BaseServletTestNG {

    @DataProvider(name = "validRegistrations")
    public Object[][] validRegistrations() {
        return new Object[][]{
                // username, email, password
                {"newuser_01", "new01@petspa.vn", "Abc123"},
                {"abc", "abc@petspa.vn", "Pass1234"}
        };
    }

    @Test(dataProvider = "validRegistrations", groups = {"smoke", "regression"},
            description = "TC_NG_05 - RegisterServlet.doPost hợp lệ -> redirect /login?registered=true")
    public void doPostHopLe(String username, String email, String password) throws Exception {
        param("username", username);
        param("email", email);
        param("password", password);
        param("confirmPassword", password);

        new RegisterServlet().doPost(req, resp);

        assertRedirectedTo("/login?registered=true");
        assertNotForwarded();
        assertRequestAttrNotSet("error");

        User saved = DataStore.getInstance().findUserByUsername(username);
        assertNotNull(saved, "Tài khoản phải được lưu vào DataStore");
        assertEquals(saved.getRole(), "USER");
        assertTrue(saved.isActive());
    }
}
