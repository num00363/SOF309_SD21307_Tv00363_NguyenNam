package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.LoginPage;
import com.poly.sof309.ui.pages.ProductPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * =========================================================================
 * [Y4 - Tuần 3 & 4] KỊCH BẢN KIỂM THỬ CRUD SẢN PHẨM ADMIN (POM + TESTNG)
 * Danh sách mã Test Case (xem docs/TEST_CASES.md - Mục 7):
 *   - UI_CRUD_01: testAdminLoginAndViewProducts (smoke)
 *   - UI_CRUD_02: testCreateProductSuccess      (smoke, dependsOn UI_CRUD_01)
 *   - UI_CRUD_03: testSearchAndEditProduct      (regression, dependsOn UI_CRUD_02)
 *   - UI_CRUD_04: testDeleteProduct             (regression, dependsOn UI_CRUD_03)
 * Tương thích cả phân trang 10 dòng/trang trên Tomcat thật lẫn TestWebServer.
 * =========================================================================
 */
public class CrudTest extends BaseUiTest {

    private static final String SUFFIX = String.valueOf(System.currentTimeMillis() % 10000);
    private static final String CREATED_PRODUCT = "Trà Sữa Matcha Auto " + SUFFIX;
    private static final String UPDATED_PRODUCT = "Trà Sữa Matcha Updated " + SUFFIX;

    private ProductPage loginAsAdminAndOpenProductList() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.openAdminLogin(baseUrl);
        loginPage.login("admin", "12345678");
        Assert.assertTrue(loginPage.waitUrlContains("/admin/dashboard"),
                "Admin phải đăng nhập thành công trước khi quản lý sản phẩm");

        ProductPage productPage = new ProductPage(driver);
        productPage.openList(baseUrl);
        return productPage;
    }

    // [UI_CRUD_01]
    @Test(
            groups = {"smoke", "crud"},
            description = "UI_CRUD_01: Admin đăng nhập và xem danh sách sản phẩm TEA POS"
    )
    public void testAdminLoginAndViewProducts() {
        ProductPage productPage = loginAsAdminAndOpenProductList();
        Assert.assertTrue(productPage.getVisibleProductCount() >= 2,
                "Bảng quản lý sản phẩm phải hiển thị ít nhất 2 sản phẩm mẫu");
        productPage.searchProduct("Trà Sữa Trân Châu Hoàng Gia");
        Assert.assertTrue(productPage.isProductDisplayed("Trà Sữa Trân Châu Hoàng Gia"),
                "Sản phẩm mẫu Trà Sữa Trân Châu Hoàng Gia phải hiển thị khi tra cứu");
    }

    // [UI_CRUD_02]
    @Test(
            groups = {"smoke", "crud"},
            dependsOnMethods = {"testAdminLoginAndViewProducts"},
            description = "UI_CRUD_02: Thêm mới một sản phẩm đồ uống hợp lệ và xác nhận hiển thị trong danh sách"
    )
    public void testCreateProductSuccess() {
        ProductPage productPage = loginAsAdminAndOpenProductList();
        productPage.clickCreateNew();
        productPage.createProduct(CREATED_PRODUCT, "DM00001", 45000, "500ml", "Vị matcha Nhật Bản kèm kem cheese");

        Assert.assertTrue(productPage.waitUrlContains("msg=createsuccess"),
                "Sau khi thêm mới phải chuyển về danh sách kèm msg=createsuccess");
        Assert.assertTrue(productPage.getToastText().contains("thành công"),
                "Thông báo toast phải xác nhận thêm mới thành công");
        productPage.searchProduct(CREATED_PRODUCT);
        Assert.assertTrue(productPage.isProductDisplayed(CREATED_PRODUCT),
                "Sản phẩm vừa tạo phải xuất hiện trong bảng dữ liệu");
    }

    // [UI_CRUD_03]
    @Test(
            groups = {"regression", "crud"},
            dependsOnMethods = {"testCreateProductSuccess"},
            description = "UI_CRUD_03: Tìm kiếm sản phẩm vừa tạo và cập nhật tên + giá bán"
    )
    public void testSearchAndEditProduct() {
        ProductPage productPage = loginAsAdminAndOpenProductList();
        productPage.searchProduct(CREATED_PRODUCT);
        Assert.assertEquals(productPage.getVisibleProductCount(), 1,
                "Tìm kiếm chính xác tên sản phẩm phải lọc ra đúng 1 dòng");

        productPage.clickEditProduct(CREATED_PRODUCT);
        productPage.updateProductNameAndPrice(UPDATED_PRODUCT, 49000);

        Assert.assertTrue(productPage.waitUrlContains("msg=updatesuccess"),
                "Cập nhật sản phẩm phải chuyển hướng kèm msg=updatesuccess");
        productPage.searchProduct(UPDATED_PRODUCT);
        Assert.assertTrue(productPage.isProductDisplayed(UPDATED_PRODUCT),
                "Tên sản phẩm sau khi cập nhật phải hiển thị trên bảng");
    }

    // [UI_CRUD_04]
    @Test(
            groups = {"regression", "crud"},
            dependsOnMethods = {"testSearchAndEditProduct"},
            description = "UI_CRUD_04: Xóa sản phẩm đã kiểm thử và xác nhận biến mất khỏi danh sách"
    )
    public void testDeleteProduct() {
        ProductPage productPage = loginAsAdminAndOpenProductList();
        productPage.searchProduct(UPDATED_PRODUCT);
        productPage.deleteProduct(UPDATED_PRODUCT);

        Assert.assertTrue(productPage.waitUrlContains("msg=harddeletesuccess"),
                "Xóa sản phẩm chưa có đơn hàng phải trả về msg=harddeletesuccess");
        productPage.searchProduct(UPDATED_PRODUCT);
        Assert.assertFalse(productPage.isProductDisplayed(UPDATED_PRODUCT),
                "Sản phẩm sau khi xóa phải biến mất khỏi bảng danh sách");
    }
}
