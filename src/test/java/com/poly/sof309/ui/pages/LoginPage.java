package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * =========================================================================
 * [Y4 - Tuần 3] PAGE OBJECT MODEL (POM) CHO MÀN HÌNH ĐĂNG NHẬP TEA POS
 * Locator khớp chính xác với views/auth/login_admin.jsp (/login)
 * và views/auth/login_customer.jsp (/customer/login).
 * =========================================================================
 */
public class LoginPage extends BasePage {

    private final By txtUsername = By.name("username");
    private final By txtPassword = By.name("password");
    private final By btnLogin = By.xpath("//button[@type='submit']");
    private final By swalTitle = By.cssSelector(".swal2-title");
    private final By swalErrorMessage = By.cssSelector(".swal2-html-container");
    private final By swalConfirmBtn = By.cssSelector(".swal2-confirm");
    private final By alertSuccess = By.cssSelector(".alert-success");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void openAdminLogin(String baseUrl) {
        driver.get(baseUrl + "/login");
        waitVisible(txtUsername);
    }

    public void openCustomerLogin(String baseUrl) {
        driver.get(baseUrl + "/customer/login");
        waitVisible(txtUsername);
    }

    public void enterUsername(String username) {
        type(txtUsername, username);
    }

    public void enterPassword(String password) {
        type(txtPassword, password);
    }

    public void clickLogin() {
        click(btnLogin);
    }

    public void login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(swalErrorMessage);
    }

    public String getErrorTitle() {
        return getText(swalTitle);
    }

    public String getErrorMessage() {
        return getText(swalErrorMessage);
    }

    public void dismissAlert() {
        click(swalConfirmBtn);
    }

    public String getSuccessMessage() {
        return getText(alertSuccess);
    }
}
