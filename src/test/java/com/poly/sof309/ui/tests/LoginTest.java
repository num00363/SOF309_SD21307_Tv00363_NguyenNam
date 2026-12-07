package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * =========================================================================
 * [Y4 - Tuần 3 & 4] KỊCH BẢN KIỂM THỬ ĐĂNG NHẬP VỚI SELENIUM POM + TESTNG
 * Danh sách mã Test Case (xem docs/TEST_CASES.md - Mục 7):
 *   - UI_LOGIN_01..UI_LOGIN_05: testAdminStaffLoginDataDriven (@DataProvider)
 *   - UI_LOGIN_06:               testCustomerPortalLoginSuccess
 * Áp dụng: Page Object Model (LoginPage), Groups (smoke, auth), @DataProvider
 * =========================================================================
 */
public class LoginTest extends BaseUiTest {

    @DataProvider(name = "loginAccounts")
    public Object[][] getLoginAccounts() {
        return new Object[][] {
                {"admin",      "12345678", true,  "/admin/dashboard"},             // UI_LOGIN_01
                {"staff",      "12345678", true,  "/pos"},                         // UI_LOGIN_02
                {"admin",      "wrongPass", false, "không chính xác"},             // UI_LOGIN_03
                {"lockedUser", "12345678", false, "khóa tạm thời|không chính xác"},// UI_LOGIN_04
                {"unknownAcc", "12345678", false, "không chính xác"}               // UI_LOGIN_05
        };
    }

    // [UI_LOGIN_01 .. UI_LOGIN_05]
    @Test(
            dataProvider = "loginAccounts",
            groups = {"smoke", "auth"},
            description = "UI_LOGIN_01..05: Kiểm thử đăng nhập Admin/Staff bằng @DataProvider với nhiều bộ tài khoản"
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

    // [UI_LOGIN_06]
    @Test(
            groups = {"smoke", "auth"},
            description = "UI_LOGIN_06: Kiểm thử đăng nhập Portal Khách hàng VIP thành công"
    )
    public void testCustomerPortalLoginSuccess() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.openCustomerLogin(baseUrl);
        loginPage.login("khach_vip@gmail.com", "12345678");

        Assert.assertTrue(loginPage.waitUrlContains("/home"),
                "Khách hàng VIP đăng nhập đúng phải chuyển hướng tới /home");
    }
}
