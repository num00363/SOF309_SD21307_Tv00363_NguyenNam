package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

/**
 * =========================================================================
 * [Y4 - Tuần 3] PAGE OBJECT MODEL (POM) CHO QUẢN LÝ SẢN PHẨM ADMIN
 * Locator khớp chính xác với views/admin/san_pham.jsp và views/admin/sanpham-form.jsp.
 * =========================================================================
 */
public class ProductPage extends BasePage {

    // Danh sách sản phẩm (san_pham.jsp)
    private final By txtSearch = By.id("productSearchInput");
    private final By tableBody = By.id("productTableBody");
    private final By productRows = By.cssSelector("#productTableBody .product-row");
    private final By btnCreateNew = By.cssSelector("a[href*='action=create']");
    private final By toastMessage = By.id("toastMessage");
    private final By swalToastTitle = By.cssSelector(".swal2-title");
    private final By swalConfirmBtn = By.cssSelector(".swal2-confirm");

    // Biểu mẫu thêm / sửa sản phẩm (sanpham-form.jsp)
    private final By txtTenSp = By.id("tenSp");
    private final By ddlCategory = By.id("maDm");
    private final By txtDisplayOrder = By.id("thuTuHienThi");
    private final By txtDescription = By.id("moTa");
    private final By chkSizeM = By.id("size_active_1");
    private final By txtSizeMPrice = By.id("size_price_1");
    private final By txtSizeMVolume = By.id("size_volume_1");
    private final By btnSubmitForm = By.xpath("//button[@type='submit']");

    public ProductPage(WebDriver driver) {
        super(driver);
    }

    public void openList(String baseUrl) {
        driver.get(baseUrl + "/admin/sanpham");
        waitVisible(tableBody);
    }

    public void clickCreateNew() {
        click(btnCreateNew);
        waitVisible(txtTenSp);
    }

    public void searchProduct(String keyword) {
        type(txtSearch, keyword);
    }

    public int getVisibleProductCount() {
        waitVisible(tableBody);
        List<WebElement> rows = driver.findElements(productRows);
        int count = 0;
        for (WebElement row : rows) {
            if (row.isDisplayed()) {
                count++;
            }
        }
        return count;
    }

    public boolean isProductDisplayed(String productName) {
        waitVisible(tableBody);
        List<WebElement> rows = driver.findElements(productRows);
        for (WebElement row : rows) {
            if (row.isDisplayed() && row.getText().contains(productName)) {
                return true;
            }
        }
        return false;
    }

    public void createProduct(String name, String categoryValue, int price, String volume, String description) {
        type(txtTenSp, name);
        WebElement catDropdown = waitVisible(ddlCategory);
        scrollIntoView(catDropdown);
        new Select(catDropdown).selectByValue(categoryValue);
        type(txtDisplayOrder, "1");
        type(txtDescription, description);

        WebElement sizeCheckbox = waitClickable(chkSizeM);
        scrollIntoView(sizeCheckbox);
        if (!sizeCheckbox.isSelected()) {
            sizeCheckbox.click();
            pauseForDemo();
        }
        waitClickable(txtSizeMPrice);
        type(txtSizeMPrice, String.valueOf(price));
        type(txtSizeMVolume, volume);
        click(btnSubmitForm);
    }

    public void clickEditProduct(String productName) {
        By editLink = By.xpath("//tr[contains(@class,'product-row') and contains(.,'" + productName + "')]//a[contains(@class,'btn-action-edit')]");
        click(editLink);
        waitVisible(txtTenSp);
    }

    public void updateProductNameAndPrice(String newName, int newPrice) {
        type(txtTenSp, newName);
        waitClickable(txtSizeMPrice);
        type(txtSizeMPrice, String.valueOf(newPrice));
        click(btnSubmitForm);
    }

    public void deleteProduct(String productName) {
        By deleteBtn = By.xpath("//tr[contains(@class,'product-row') and contains(.,'" + productName + "')]//button[contains(@class,'btn-action-delete')]");
        click(deleteBtn);
        click(swalConfirmBtn);
    }

    public String getToastText() {
        if (!driver.findElements(toastMessage).isEmpty()) {
            String text = getText(toastMessage);
            if (!text.isEmpty()) {
                return text;
            }
        }
        return getText(swalToastTitle);
    }
}
