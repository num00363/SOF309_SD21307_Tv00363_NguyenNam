package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * =========================================================================
 * [Y4 - Tuần 3] PAGE OBJECT MODEL (POM) CHO MÀN HÌNH ĐĂNG KÝ THÀNH VIÊN
 * Locator khớp chính xác với views/auth/register.jsp (/register).
 * =========================================================================
 */
public class RegisterPage extends BasePage {

    private final By txtFullName = By.id("tenKh");
    private final By txtPhone = By.id("soDienThoai");
    private final By txtEmail = By.id("email");
    private final By txtPassword = By.id("password");
    private final By txtConfirmPassword = By.id("confirmPassword");
    private final By chkTerms = By.id("dongYDieuKhoan");
    private final By btnRegister = By.xpath("//button[@type='submit']");
    private final By swalTitle = By.cssSelector(".swal2-title");
    private final By swalMessage = By.cssSelector(".swal2-html-container");
    private final By swalConfirmBtn = By.cssSelector(".swal2-confirm");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public void open(String baseUrl) {
        driver.get(baseUrl + "/register");
        waitVisible(txtFullName);
    }

    public void register(String fullName, String phone, String email,
                         String password, String confirmPassword, boolean agreeTerms) {
        type(txtFullName, fullName);
        type(txtPhone, phone);
        type(txtEmail, email);
        type(txtPassword, password);
        type(txtConfirmPassword, confirmPassword);

        WebElement termsCheckbox = waitClickable(chkTerms);
        if (agreeTerms && !termsCheckbox.isSelected()) {
            termsCheckbox.click();
        }
        click(btnRegister);
    }

    public boolean isAlertDisplayed() {
        return isDisplayed(swalMessage);
    }

    public String getAlertTitle() {
        return getText(swalTitle);
    }

    public String getAlertMessage() {
        return getText(swalMessage);
    }

    public void dismissAlert() {
        click(swalConfirmBtn);
    }
}
