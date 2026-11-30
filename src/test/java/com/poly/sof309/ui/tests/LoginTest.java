package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * =========================================================================
 * [Y4 - Tuần 3 & 4] KỊCH BẢN KIỂM THỬ ĐĂNG NHẬP VỚI SELENIUM POM + TESTNG
 * Áp dụng:
 *   - Page Object Model (LoginPage)
 *   - TestNG Groups (groups = {"smoke", "auth"})
 *   - Data-Driven Testing (@DataProvider)
 * =========================================================================
 */
public class LoginTest extends BaseUiTest {

    @DataProvider(name = "loginAccounts")
    public Object[][] getLoginAccounts() {
        return new Object[][] {
                {"admin",      "12345678", true,  "/admin/dashboard"},
                {"staff",      "12345678", true,  "/pos"},
                {"admin",      "wrongPass", false, "không chính xác"},
                {"lockedUser", "12345678", false, "khóa tạm thời|không chính xác"},
                {"unknownAcc", "12345678", false, "không chính xác"}
        };
    }

    @Test(
            dataProvider = "loginAccounts",
            groups = {"smoke", "auth"},
            description = "Kiểm thử đăng nhập Admin/Staff bằng @DataProvider với nhiều bộ tài khoản"
    )
    public void testAdminStaffLoginDataDriven(String username, String password,
                                              boolean expectedSuccess, String expectedMarker) {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.openAdminLogin(baseUrl);
        loginPage.login(username, password);

        if (expectedSuccess) {
            Assert.assertTrue(loginPage.waitUrlContains(expectedMarker),
                    "Đăng nhập hợp lệ phải điều hướng tới URL chứa: " + expectedMarker);
        } else {
            Assert.assertTrue(loginPage.isErrorDisplayed(),
                    "Đăng nhập thất bại phải hiển thị popup lỗi SweetAlert2");
            String actualError = loginPage.getErrorMessage();
            boolean matched = false;
            for (String candidate : expectedMarker.split("\\|")) {
                if (actualError.contains(candidate)) {
                    matched = true;
                    break;
                }
            }
            Assert.assertTrue(matched,
                    "Nội dung lỗi phải khớp '" + expectedMarker + "' nhưng nhận được: " + actualError);
        }
    }

    @Test(
            groups = {"smoke", "auth"},
            description = "Kiểm thử đăng nhập Portal Khách hàng VIP thành công"
    )
    public void testCustomerPortalLoginSuccess() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.openCustomerLogin(baseUrl);
        loginPage.login("khach_vip@gmail.com", "12345678");

        Assert.assertTrue(loginPage.waitUrlContains("/home"),
                "Khách hàng VIP đăng nhập đúng phải chuyển hướng tới /home");
    }
}
