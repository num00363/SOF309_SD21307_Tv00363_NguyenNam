package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.RegisterPage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * =========================================================================
 * [Y4 - Tuần 3 & 4] KỊCH BẢN KIỂM THỬ ĐĂNG KÝ THÀNH VIÊN (POM + DATA-DRIVEN)
 * Danh sách mã Test Case (xem docs/TEST_CASES.md - Mục 7):
 *   - UI_REG_01..UI_REG_04: testRegisterValidationDataDriven (@DataProvider)
 * Phân nhóm: groups = {"regression", "auth"}
 * Sinh SĐT & Email duy nhất theo thời gian cho ca hợp lệ để chạy lặp lại được
 * nhiều lần trên cả SQL Server thật (Tomcat localhost:8080) lẫn TestWebServer.
 * =========================================================================
 */
public class RegisterTest extends BaseUiTest {

    @DataProvider(name = "registerTestData")
    public Object[][] getRegisterData() {
        String uniqueSuffix = String.valueOf(System.currentTimeMillis() % 100000000L);
        while (uniqueSuffix.length() < 8) {
            uniqueSuffix = "0" + uniqueSuffix;
        }
        String uniquePhone = "09" + uniqueSuffix;
        String uniqueEmail = "nam_auto_" + uniqueSuffix + "@teapos.vn";

        return new Object[][] {
                {"Nguyễn Văn A", "090123456",  "a1@teapos.vn", "Pass@1234", "Pass@1234", false, "10 đến 11 chữ số"},  // UI_REG_01
                {"Nguyễn Văn B", "0912223344", "b2@teapos.vn", "Pass@1234", "Pass@9999", false, "không khớp"},        // UI_REG_02
                {"Nguyễn Văn C", "0912223355", "c3@teapos.vn", "123456",    "123456",    false, "tối thiểu 8 ký tự"}, // UI_REG_03
                {"Nguyễn Nam",   uniquePhone,  uniqueEmail,    "Pass@1234", "Pass@1234", true,  "/verify-otp"}        // UI_REG_04
        };
    }

    // [UI_REG_01 .. UI_REG_04]
    @Test(
            dataProvider = "registerTestData",
            groups = {"regression", "auth"},
            description = "UI_REG_01..04: Kiểm thử validation và đăng ký thành viên TEA POS qua @DataProvider"
    )
    public void testRegisterValidationDataDriven(String fullName, String phone, String email,
                                                 String password, String confirmPassword,
                                                 boolean expectedSuccess, String expectedMarker) {
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(baseUrl);
        registerPage.register(fullName, phone, email, password, confirmPassword, true);

        if (expectedSuccess) {
            Assert.assertTrue(registerPage.waitUrlContains(expectedMarker),
                    "Đăng ký thành công phải chuyển hướng tới trang xác thực OTP (/verify-otp)");
        } else {
            Assert.assertTrue(registerPage.isAlertDisplayed(),
                    "Dữ liệu không hợp lệ phải hiển thị cảnh báo SweetAlert2");
            Assert.assertTrue(registerPage.getAlertMessage().contains(expectedMarker),
                    "Thông báo lỗi phải chứa '" + expectedMarker + "' nhưng nhận: " + registerPage.getAlertMessage());
        }
    }
}
