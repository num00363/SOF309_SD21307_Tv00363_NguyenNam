# BÁO CÁO TỔNG HỢP KIỂM THỨ (JUNIT 5 - TESTNG - SELENIUM)

**Môn học:** SOF309 - Kiểm thử tự động (Automation Testing)  
**Sinh viên thực hiện:** Nguyễn Nam (`TV00363`) — Lớp `SD21307`  
**Dự án:** Web TEA POS (`SOF309_SD21307_Tv00363_NguyenNam`)

---

## 1. Bảng Tổng Hợp Báo Cáo / Trình Bày

| Báo Cáo / Trình Bày | JUnit | TestNG | Selenium |
| :--- | :--- | :--- | :--- |
| **Testcase** | **83 ca** (`TC_AUTH_*`, `TC_PROD_*`, `TC_CART_*`, `TC_VOUCHER_*`, `TC_AUTH_01..02`) | **14 ca** (`smoke`: 8 ca `UI_LOGIN_01..06`, `UI_CRUD_01..02`; `regression`: 6 ca `UI_REG_01..04`, `UI_CRUD_03..04`; `@DataProvider`, `dependsOnMethods`) | **14 kịch bản UI Chrome** (Đăng nhập Admin/Staff/Customer, Đăng ký biên, CRUD Sản phẩm View → Create → Edit → Delete) |
| **Các class đã code** | **5 class** (`src/test/java/com/poly/sof309/controllers/`): `AuthControllerTest.java` (26), `ProductControllerTest.java` (25), `CartControllerTest.java` (16), `VoucherControllerTest.java` (14), `SampleControllerTest.java` (2) | **5 class + `testng.xml`** (`src/test/java/com/poly/sof309/ui/`): `BaseUiTest.java`, `LoginTest.java`, `RegisterTest.java`, `CrudTest.java`, `TestListener.java` | **6 class POM & hạ tầng** (`ui/pages/` & `ui/utils/`): `BasePage.java`, `LoginPage.java`, `RegisterPage.java`, `ProductPage.java`, `DriverManager.java`, `TestWebServer.java` |
| **Kết Quả** | **83/83 PASS (100%)** (`mvn test -Dtest=*ControllerTest` → `BUILD SUCCESS`) | **14/14 PASS (100%)** (`Smoke: 8/8`, `Full: 14/14`, tự chụp ảnh lỗi vào `screenshots/`) | **14/14 PASS (100%)** (chạy ổn định cả Chrome UI & Headless CI/CD, 0 `Thread.sleep()`) |

---

## 2. Chi Tiết Từng Công Cụ

### 2.1. JUnit 5 (Unit Test Backend)
- **Vị trí trong IntelliJ:** `src/test/java/com/poly/sof309/controllers/`
- **Lệnh chạy Maven:** `mvn clean test -Dtest=*ControllerTest`

| STT | Class đã code | Số Testcase | Nhóm mã Testcase | Kết quả |
| :---: | :--- | :---: | :--- | :---: |
| 1 | `AuthControllerTest.java` | 26 | `TC_AUTH_*` | PASS (26/26) |
| 2 | `ProductControllerTest.java` | 25 | `TC_PROD_*` | PASS (25/25) |
| 3 | `CartControllerTest.java` | 16 | `TC_CART_*` | PASS (16/16) |
| 4 | `VoucherControllerTest.java` | 14 | `TC_VOUCHER_*` | PASS (14/14) |
| 5 | `SampleControllerTest.java` | 2 | `TC_AUTH_01..02` | PASS (2/2) |
| **Tổng** | **5 class** | **83 ca** | — | **83/83 PASS** |

### 2.2. TestNG (Điều Phối & Phân Nhóm Kiểm Thử UI)
- **Vị trí trong IntelliJ:** `testng.xml` và `src/test/java/com/poly/sof309/ui/`
- **Lệnh chạy Maven:** `mvn test -Ptestng -Dheadless=true` (hoặc `-Dgroups=smoke`)

| STT | Thành phần / Class | Vai trò | Số Testcase / Tính năng TestNG | Kết quả |
| :---: | :--- | :--- | :--- | :---: |
| 1 | `testng.xml` | Cấu hình Suite, nhóm `smoke` & `regression`, gắn Listener | Điều phối chạy `LoginTest`, `RegisterTest`, `CrudTest` | PASS |
| 2 | `BaseUiTest.java` | Base class khởi tạo/đóng driver theo lifecycle TestNG | `@BeforeClass`, `@AfterClass` | — |
| 3 | `LoginTest.java` | Kiểm thử đăng nhập nhiều vai trò & dữ liệu sai | 6 ca (`UI_LOGIN_01..06`, nhóm `smoke`, `@DataProvider`) | PASS (6/6) |
| 4 | `RegisterTest.java` | Kiểm thử đăng ký & dữ liệu biên | 4 ca (`UI_REG_01..04`, nhóm `regression`, `@DataProvider`) | PASS (4/4) |
| 5 | `CrudTest.java` | Kiểm thử luồng CRUD sản phẩm Admin | 4 ca (`UI_CRUD_01..04`, nhóm `smoke`/`regression`, `dependsOnMethods`) | PASS (4/4) |
| 6 | `TestListener.java` | Listener bắt sự kiện Pass/Fail | Triển khai `ITestListener`, tự lưu ảnh lỗi vào `screenshots/` | Hoạt động tốt |

### 2.3. Selenium WebDriver 4 + Page Object Model (POM)
- **Vị trí trong IntelliJ:** `src/test/java/com/poly/sof309/ui/pages/` và `src/test/java/com/poly/sof309/ui/utils/`
- **Đặc điểm kỹ thuật:** Không dùng `Thread.sleep()`, sử dụng `WebDriverWait` tường minh trong `BasePage.java`, hỗ trợ chạy Chrome có giao diện cục bộ và Headless trên GitHub Actions (`CI=true`).

| STT | Class đã code | Package | Nhiệm vụ chính |
| :---: | :--- | :--- | :--- |
| 1 | `BasePage.java` | `ui.pages` | Lớp cha dùng chung `WebDriver`, `WebDriverWait`, `type()`, `click()`, `textOf()` |
| 2 | `LoginPage.java` | `ui.pages` | Page Object màn hình đăng nhập (Admin / Staff / Customer) |
| 3 | `RegisterPage.java` | `ui.pages` | Page Object màn hình đăng ký tài khoản |
| 4 | `ProductPage.java` | `ui.pages` | Page Object màn hình quản lý CRUD sản phẩm |
| 5 | `DriverManager.java` | `ui.utils` | Khởi tạo ChromeDriver (UI / Headless Chrome tự động theo cờ) |
| 6 | `TestWebServer.java` | `ui.utils` | Khởi chạy nhúng server Web TEA POS phục vụ kiểm thử UI |

---

> Chi tiết ánh xạ từng mã Test Case tới số dòng cụ thể trong IntelliJ xem tại [TEST_CASES.md](./TEST_CASES.md).
