package com.demo.testng.registerservlet;

import com.demo.repository.DataStore;
import com.demo.servlet.RegisterServlet;
import com.demo.testng.BaseServletTestNG;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertNull;

/**
 * TC_NG_06 - RegisterServlet: doGet forward register.jsp; doPost không hợp lệ -> gán error + forward lại register.jsp (BR-AUTH-04.3, 04.4).
 * Loại: Positive (doGet) + Negative (doPost). Group: regression.
 */
public class TC_NG_06_RegisterFailAndGetServletTestNG extends BaseServletTestNG {

    @DataProvider(name = "invalidRegistrations")
    public Object[][] invalidRegistrations() {
        return new Object[][]{
                // label, username, email, password, confirm
                {"(a) username quá ngắn", "ab", "t1@petspa.vn", "Abc123", "Abc123"},
                {"(b) email sai định dạng", "testuser1", "abc@fpt", "Abc123", "Abc123"},
                {"(c) mật khẩu thiếu chữ số", "testuser1", "t1@petspa.vn", "abcdef", "abcdef"},
                {"(d) xác nhận mật khẩu không khớp", "testuser1", "t1@petspa.vn", "Abc123", "Abc124"},
                {"(e) trùng username admin", "admin", "t1@petspa.vn", "Abc123", "Abc123"},
                {"(f) trùng email staff@petspa.vn", "testuser1", "staff@petspa.vn", "Abc123", "Abc123"}
        };
    }

    @Test(groups = {"regression"}, description = "TC_NG_06a - RegisterServlet.doGet -> forward register.jsp")
    public void doGetHienForm() throws Exception {
        new RegisterServlet().doGet(req, resp);

        assertForwardedTo("/WEB-INF/views/register.jsp");
        assertNotRedirected();
    }

    @Test(dataProvider = "invalidRegistrations", groups = {"regression"},
            description = "TC_NG_06b - RegisterServlet.doPost không hợp lệ -> error + forward register.jsp")
    public void doPostKhongHopLe(String label, String username, String email, String password, String confirm) throws Exception {
        param("username", username);
        param("email", email);
        param("password", password);
        param("confirmPassword", confirm);

        new RegisterServlet().doPost(req, resp);

        assertNotNull(requestAttr("error"), "Phải có thông báo lỗi");
        assertForwardedTo("/WEB-INF/views/register.jsp");
        assertNotRedirected();
        assertNull(DataStore.getInstance().findUserByUsername("testuser1"), "Không được lưu tài khoản mới");
    }
}
