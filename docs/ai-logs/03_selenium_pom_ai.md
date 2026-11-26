# Nhật ký AI: Thiết Kế Selenium POM, TestNG Data-Driven, Groups & Listener (Tuần 3 & Tuần 4 - Y4)

- **Môn học:** SOF309 - Kiểm thử nâng cao cùng AI
- **Giảng viên hướng dẫn:** ThS. Trần Quang Bình (binhtq7 - Thầy Mười Giáo)
- **Sinh viên thực hiện:** Nguyễn Nam
- **Mã số sinh viên (MSSV):** TV00363
- **Lớp:** SD21307
- **Dự án Web cá nhân:** TEA POS - Hệ thống Quản Lý & Bán Hàng Trà Sữa / Cà Phê
- **Thời gian thực hiện:** Tuần 3 - Tuần 4 (16/11 - 29/11/2026)
- **Hệ thống AI sử dụng:** **Gemini 4 Neon** / **Gemini 3.8 Flash** (Google DeepMind)

---

## 1. Ngữ cảnh & Mục tiêu

* **Mục tiêu Tuần 3 (Y4 - Phần 1):**
  1. Xây dựng khung kiểm thử giao diện theo chuẩn **Page Object Model (POM)**: tách biệt hoàn toàn lớp quản lý Locator (`ui/pages/`) khỏi lớp kịch bản kiểm thử (`ui/tests/`).
  2. Triển khai `BasePage`, `LoginPage`, `RegisterPage`, `ProductPage` với cơ chế **`WebDriverWait`** (Explicit Wait), tuyệt đối không dùng `Thread.sleep()`.
  3. Tạo `DriverManager` sử dụng `ThreadLocal<WebDriver>` và hỗ trợ tự động bật Chrome Headless khi chạy CI.

* **Mục tiêu Tuần 4 (Y4 - Phần 2):**
  1. Nâng cấp toàn bộ UI Test từ JUnit 5 sang **TestNG Framework** và điều phối bằng `testng.xml`.
  2. Phân nhóm **`groups = "smoke"`**, **`groups = "regression"`** và thiết lập ràng buộc phụ thuộc **`dependsOnMethods`** (Create → Edit → Delete).
  3. Áp dụng **`@DataProvider`** để kiểm thử lặp đa tài khoản đăng nhập (`LoginTest`) và dữ liệu biên đăng ký (`RegisterTest`).
  4. Triển khai **`TestListener implements ITestListener`** tự động chụp ảnh màn hình vào `screenshots/` khi test thất bại.

---

## 2. Câu lệnh đã gửi cho AI (Prompt)

```text
Bạn là Senior QA Automation Engineer. Dựa trên các file JSP thực tế của dự án TEA POS (login_admin.jsp, login_customer.jsp, register.jsp, san_pham.jsp, sanpham-form.jsp), hãy:
1. Thiết kế bộ Selenium Page Object Model gồm BasePage, LoginPage, RegisterPage, ProductPage sử dụng WebDriverWait, không dùng Thread.sleep().
2. Thiết kế DriverManager hỗ trợ chạy Chrome có giao diện ở local và Chrome Headless trên GitHub Actions.
3. Nâng cấp sang TestNG với @DataProvider, groups = {"smoke", "regression"}, dependsOnMethods cho luồng CRUD sản phẩm, và TestListener implements ITestListener tự động chụp ảnh màn hình vào screenshots/ khi test fail.
4. Cấu hình testng.xml và pom.xml để chạy song song được cả Unit Test JUnit 5 (Tuần 2) lẫn TestNG Selenium (Tuần 3-4-5).
```

---

## 3. Kết quả do AI sinh ra (Raw Output)

1. **Lớp hạ tầng & POM (`src/test/java/com/poly/sof309/ui/`):**
   - `utils/DriverManager.java`: Quản lý `ChromeDriver` với `ThreadLocal`, tự nhận biến môi trường `CI` hoặc `-Dheadless=true`.
   - `utils/TestWebServer.java`: Embedded HTTP Harness nội bộ mô phỏng chính xác DOM, SweetAlert2 và nghiệp vụ TEA POS giúp bộ test chạy độc lập cả khi không bật SQL Server/Tomcat (và hỗ trợ `-DbaseUrl=...` trỏ thẳng Tomcat thật).
   - `pages/BasePage.java`, `LoginPage.java`, `RegisterPage.java`, `ProductPage.java`: Quản lý toàn bộ Locator và thao tác nghiệp vụ bằng `WebDriverWait`.
2. **TestNG Suite & Listener:**
   - `listeners/TestListener.java`: Tự động chụp ảnh vào `screenshots/<method>_<timestamp>.png` tại `onTestFailure`.
   - `tests/LoginTest.java`: 5 bộ dữ liệu `@DataProvider("loginAccounts")` + test đăng nhập Portal VIP (`groups = "smoke"`).
   - `tests/RegisterTest.java`: 4 bộ dữ liệu biên `@DataProvider("registerTestData")` (`groups = "regression"`).
   - `tests/CrudTest.java`: 4 bước View → Create (`smoke`) → Search & Edit → Delete (`regression`, nối tiếp bằng `dependsOnMethods`).
   - `testng.xml`: Khai báo Listener và bộ class kiểm thử.

---

## 4. Chỉnh sửa của Sinh viên & Bảng Truy Vết Lỗi POM (Tuần 3 - Tuần 4)

| Mã Vấn Đề | File Sửa Lỗi | Dòng Gây Lỗi | Vai Trò Đảm Nhận | Phần Cốt Lõi Gây Bug | Đã Fix Ở Dòng & Cách Fix |
|:---|:---|:---:|:---|:---|:---|
| **POM-FIX-01** | `src/test/java/com/poly/sof309/ui/pages/LoginPage.java` | Dòng 16-19 (template cũ) | Quản lý Locator trang Đăng nhập Admin & Customer | Template mẫu cũ dùng `By.id("username")`, `By.id("password")`, `By.id("error-message")`, trong khi JSP thực tế chỉ có `name="username"`, `name="password"` và popup SweetAlert2 `.swal2-html-container` | **Dòng 14-20:** Sửa thành `By.name("username")`, `By.name("password")`, `By.cssSelector(".swal2-html-container")` và kế thừa `BasePage` dùng `WebDriverWait` |
| **POM-FIX-02** | `src/test/java/com/poly/sof309/ui/tests/LoginTest.java` | Dòng 32 & 49 (template cũ) | Chạy kịch bản test UI đăng nhập | File mẫu dùng `implicitlyWait` + JUnit 5 `@Disabled` + mật khẩu `"123"` sai quy tắc | **Dòng 18-62:** Chuyển sang TestNG `@Test(groups = "smoke")`, `@DataProvider`, bỏ `@Disabled`, dùng mật khẩu chuẩn `"12345678"` |
| **POM-FIX-03** | `pom.xml` | Dòng 114-120 (cũ) | Cấu hình `maven-surefire-plugin` chạy Test | Khi thêm cả `junit-jupiter` và `testng`, Surefire mặc định ưu tiên JUnit Platform và bỏ qua `testng.xml` khi chạy `-Dgroups=smoke` | **Dòng 116-156:** Tách `surefire` mặc định chạy `**/controllers/*Test.java` (JUnit 5) và tạo profile `testng` (tự kích hoạt khi truyền `-Dgroups` hoặc `-Ptestng`) dùng `surefire-testng` + `testng.xml` |
