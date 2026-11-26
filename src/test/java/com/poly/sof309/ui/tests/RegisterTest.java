package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.LoginPage;
import com.poly.sof309.ui.pages.RegisterPage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * =========================================================================
 * [Y4 - Tuần 3 & 4] KỊCH BẢN KIỂM THỬ ĐĂNG KÝ THÀNH VIÊN (POM + DATA-DRIVEN)
 * Phân nhóm: groups = {"regression", "auth"}
 * =========================================================================
 */
public class RegisterTest extends BaseUiTest {

    @DataProvider(name = "registerTestData")
    public Object[][] getRegisterData() {
        return new Object[][] {
                {"Nguyễn Văn A", "090123456",  "a1@teapos.vn",        "Pass@1234", "Pass@1234", false, "10 đến 11 chữ số"},
                {"Nguyễn Văn B", "0912223344", "b2@teapos.vn",        "Pass@1234", "Pass@9999", false, "không khớp"},
                {"Nguyễn Văn C", "0912223355", "c3@teapos.vn",        "123456",    "123456",    false, "tối thiểu 8 ký tự"},
                {"Nguyễn Nam",   "0918889999", "nam_test@teapos.vn",  "Pass@1234", "Pass@1234", true,  "/customer/login"}
        };
    }

    @Test(
            dataProvider = "registerTestData",
            groups = {"regression", "auth"},
            description = "Kiểm thử validation và đăng ký thành viên TEA POS qua @DataProvider"
    )
    public void testRegisterValidationDataDriven(String fullName, String phone, String email,
                                                 String password, String confirmPassword,
                                                 boolean expectedSuccess, String expectedMarker) {
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(baseUrl);
        registerPage.register(fullName, phone, email, password, confirmPassword, true);

        if (expectedSuccess) {
            Assert.assertTrue(registerPage.waitUrlContains(expectedMarker),
                    "Đăng ký thành công phải chuyển hướng sang trang đăng nhập khách hàng");
            LoginPage loginPage = new LoginPage(driver);
            Assert.assertTrue(loginPage.getSuccessMessage().contains("thành công"),
                    "Trang đăng nhập phải hiển thị thông báo đăng ký thành công");
        } else {
            Assert.assertTrue(registerPage.isAlertDisplayed(),
                    "Dữ liệu không hợp lệ phải hiển thị cảnh báo SweetAlert2");
            Assert.assertTrue(registerPage.getAlertMessage().contains(expectedMarker),
                    "Thông báo lỗi phải chứa '" + expectedMarker + "' nhưng nhận: " + registerPage.getAlertMessage());
        }
    }
}
