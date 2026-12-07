# SLIDE THUYẾT TRÌNH & KỊCH BẢN BẢO VỆ ASSIGNMENT SOF309
**Môn học:** SOF309 - Kiểm Thử Nâng Cao Cùng AI  
**Sinh viên:** Nguyễn Nam | **MSSV:** TV00363 | **Lớp:** SD21307  
**Giảng viên hướng dẫn:** ThS. Trần Quang Bình (binhtq7 - Thầy Mười Giáo)  
**Đề tài:** Hệ Thống Quản Lý & Bán Hàng Trà Sữa / Cà Phê **TEA POS**  
**Tệp trình chiếu PowerPoint đi kèm:** `TV00363_NguyenNam_SOF309_Slide_BaoVe.pptx` (10 Slides)

---

## 📊 NỘI DUNG CHI TIẾT 10 SLIDE BẢO VỆ (3 - 5 PHÚT)

### Slide 1: Trang Bìa (Title Slide)
- **Tiêu đề:** BÁO CÁO ĐỒ ÁN MÔN HỌC SOF309 — KIỂM THỬ NÂNG CAO CÙNG AI
- **Đề tài Web cá nhân:** TEA POS (O2O Customer Portal + Retail POS + HQ Admin)
- **Sinh viên thực hiện:** Nguyễn Nam — MSSV: `TV00363` — Lớp: `SD21307`
- **Giảng viên hướng dẫn:** ThS. Trần Quang Bình
- **Repository:** `https://github.com/num00363/SOF309_SD21307_Tv00363_NguyenNam`

### Slide 2: Tổng Quan Hệ Thống TEA POS & Kiến Trúc Kiểm Thử
- **Web TEA POS (Java EE / Jakarta Servlet 6.0 + JSP + SQL Server + HikariCP):**
  - **Customer Portal:** Đặt nước Click & Collect, tùy biến size/đá/đường/topping, thanh toán VietQR.
  - **Quầy Thu Ngân POS:** Chốt đơn tốc độ cao, tra cứu hội viên CRM, điều phối đơn online.
  - **Admin Dashboard:** Báo cáo doanh thu, CRUD thực đơn/danh mục/voucher, hộp đen Audit Trail.
- **Kiến trúc Kiểm thử 4 tầng:**
  1. **Y2 (AI RAG Design):** `SPECIFICATIONS.md`, `TEST_PLAN.md`, `TEST_CASES.md`.
  2. **Y3 (Unit Test):** JUnit 5 (`@ParameterizedTest`, `assertThrows`, `@Timeout`).
  3. **Y4 (UI Automation):** Selenium WebDriver 4 + Page Object Model + TestNG (`@DataProvider`, `groups`, `dependsOnMethods`, `ITestListener`).
  4. **Y5 & Y6 (CI/CD & AI):** GitHub Actions Headless Chrome + 6/6 file `docs/ai-logs/`.

### Slide 3: Kế Hoạch Kiểm Thử & Ma Trận 124 Test Cases (Y2)
- **Chuẩn áp dụng:** IEEE 829 & CWE / OWASP Top 10.
- **Kỹ thuật thiết kế:** Phân vùng tương đương (EP) & Phân tích giá trị biên (BVA).
- **Quy mô bộ Test Case (`docs/TEST_CASES.md`):**
  - **27 ca Kiểm thử Nghiệp vụ & Audit:** SQL (6), Backend (8), UI/UX (7), Security (4), Unit Audit (2).
  - **83 ca Unit Test JUnit 5:** Phủ 5 lớp Controller/Service.
  - **14 ca Selenium UI TestNG:** Phủ Login, Register, Admin Product CRUD.
  - **Đặc biệt:** Có bảng ánh xạ **100% số file + số dòng trong IntelliJ** và **bảng Locator giao diện** trong `SPECIFICATIONS.md`.

| Báo Cáo / Trình Bày | JUnit | TestNG | Selenium |
| :--- | :--- | :--- | :--- |
| **Testcase** | **83 ca** (`TC_AUTH_*`, `TC_PROD_*`, `TC_CART_*`, `TC_VOUCHER_*`, `TC_AUTH_01..02`) | **14 ca** (`smoke`: 8 ca `UI_LOGIN_01..06`, `UI_CRUD_01..02`; `regression`: 6 ca `UI_REG_01..04`, `UI_CRUD_03..04`; `@DataProvider`, `dependsOnMethods`) | **14 kịch bản UI Chrome** (Đăng nhập Admin/Staff/Customer, Đăng ký biên, CRUD Sản phẩm View → Create → Edit → Delete) |
| **Các class đã code** | **5 class** (`src/test/java/com/poly/sof309/controllers/`): `AuthControllerTest.java` (26), `ProductControllerTest.java` (25), `CartControllerTest.java` (16), `VoucherControllerTest.java` (14), `SampleControllerTest.java` (2) | **5 class + `testng.xml`** (`src/test/java/com/poly/sof309/ui/`): `BaseUiTest.java`, `LoginTest.java`, `RegisterTest.java`, `CrudTest.java`, `TestListener.java` | **6 class POM & hạ tầng** (`ui/pages/` & `ui/utils/`): `BasePage.java`, `LoginPage.java`, `RegisterPage.java`, `ProductPage.java`, `DriverManager.java`, `TestWebServer.java` |
| **Kết Quả** | **83/83 PASS (100%)** (`mvn test -Dtest=*ControllerTest` → `BUILD SUCCESS`) | **14/14 PASS (100%)** (`Smoke: 8/8`, `Full: 14/14`, tự chụp ảnh lỗi vào `screenshots/`) | **14/14 PASS (100%)** (chạy ổn định cả Chrome UI & Headless CI/CD, 0 `Thread.sleep()`) |

### Slide 4: Kết Quả Phát Hiện & Vá Lỗi Hệ Thống (17/19 Bug ID Đã Fix)
- **CRITICAL (5/5 đã fix):**
  - `BUG-SQL-01`: Lệch tên DB (`QuanLyQuanCafehetcuu1` → `QuanLyQuanCafehetcuu`).
  - `BUG-SQL-02`: Seed password SHA-256 thiếu muối → cập nhật Salted SHA-256 chuẩn.
  - `BUG-CODE-01`: Đơn VietQR chỉ lưu RAM → luôn lưu SQL Server trước khi nạp cache.
  - `BUG-CODE-02`: Lỗ hổng thao túng giá tại quầy POS → tính lại toàn bộ giá tại server (`BanHangPOSController:427`).
  - `BUG-CODE-03`: Path Traversal trong `ImageServlet` → chặn bằng `getCanonicalFile()`.
- **HIGH / MEDIUM / LOW (12/14 đã fix, 2 Backlog kiến trúc `BUG-CODE-06`, `BUG-UI-04`):**
  - `BUG-SQL-03` (tràn Sequence > 99.999), `BUG-SQL-04` (xóa liên đới giỏ hàng), `BUG-CODE-04` (`sepay.bypass=false`), `BUG-CODE-05` (rollback điểm/voucher), `BUG-CODE-07` (whitelist ảnh), `BUG-CODE-08` (`SecureRandom` OTP), `BUG-UI-01..03, 05`, `BUG-TEST-01..02`.

### Slide 5: Kết Quả Unit Test JUnit 5 Nâng Cao (Y3 — 83/83 PASS)
- **Lệnh thực thi:** `mvn test -Dtest=*ControllerTest` → **83/83 PASS (0 Failures, 0 Errors)**.
- **Phân bổ theo file:**
  - `AuthControllerTest` (26 ca): Validation đăng nhập/đăng ký, Salted SHA-256, khóa tài khoản 5 lần sai.
  - `ProductControllerTest` (25 ca): Biên giá `1.000đ–20.000.000đ`, tồn kho, xung đột FK giỏ hàng (`BUG-SQL-04`).
  - `CartControllerTest` (16 ca): Biên số lượng `1–99`, công thức topping/size, ném `SecurityException` chống Price Tampering (`BUG-CODE-02`).
  - `VoucherControllerTest` (14 ca): Giảm `%` chặn trần Max Cap, đơn tối thiểu, hết hạn/hết lượt.
  - `SampleControllerTest` (2 ca): Test mẫu chuẩn quy tắc mật khẩu >= 6 ký tự.

### Slide 6: Kiến Trúc Selenium Page Object Model (Y4 - P1)
- **Tách biệt hoàn toàn Locator (`ui/pages/`) và Kịch bản Test (`ui/tests/`):**
  - `BasePage.java`: Khởi tạo `WebDriverWait(10s)`, tập trung SweetAlert2 Locators, `scrollIntoView()`, hỗ trợ chế độ Demo chậm `-DslowMoMs` bằng `Actions.pause()` (**0 lệnh `Thread.sleep()`**).
  - `LoginPage.java`: `By.name("username")`, `By.name("password")`, `button[@type='submit']`.
  - `RegisterPage.java`: `#tenKh`, `#soDienThoai`, `#email`, `#password`, `#confirmPassword`, `#dongYDieuKhoan`.
  - `ProductPage.java`: `#productSearchInput`, `#tenSp`, `#maDm`, `#size_active_1`, `#size_price_1`, helper `productRowActionLocator()`.
- **Hỗ trợ 2 chế độ:** Chạy độc lập bằng `TestWebServer` (CI/CD) hoặc chạy trực tiếp lên **Tomcat `http://localhost:8080`** với SQL Server thật.

### Slide 7: Nâng Cấp TestNG Framework Chuyên Nghiệp (Y4 - P2 — 14/14 PASS)
- **Điều phối qua `testng.xml`** (`mvn test -Ptestng` hoặc `mvn test -Dgroups=smoke`):
  - **Groups:** Phân tách `smoke` (8 ca trọng tâm: Login + View/Create Product) và `regression` (6 ca mở rộng: Register biên + Edit/Delete Product).
  - **Data-Driven (`@DataProvider`):** Quét 5 bộ tài khoản đăng nhập (`LoginTest`) và 4 bộ dữ liệu biên đăng ký (`RegisterTest`).
  - **Phụ thuộc nghiệp vụ (`dependsOnMethods`):** `View` → `Create` → `Edit` → `Delete` trong `CrudTest`.
  - **`TestListener implements ITestListener`:** Tự động chụp ảnh màn hình vào `screenshots/` khi có test fail.

### Slide 8: Tự Động Hóa CI/CD Với GitHub Actions (Y5)
- **Workflow `.github/workflows/test.yml`** kích hoạt tự động khi `push` / `pull_request` / `workflow_dispatch`:
  1. Runner `ubuntu-latest`, JDK 17 (`temurin`), cache Maven, kiểm tra Google Chrome.
  2. Chạy Unit Test JUnit 5: `mvn -B clean test -Dtest=*ControllerTest`.
  3. Chạy Selenium TestNG Smoke (`CI=true`, Chrome Headless `--headless=new`): `mvn -B test -Dgroups=smoke`.
  4. Chạy Full TestNG Regression Suite: `mvn -B test -Ptestng`.
  5. Upload Artifact `test-execution-results` (`target/surefire-reports/` + `screenshots/`) với `if: always()`.

### Slide 9: Minh Chứng Làm Việc Với AI & Điểm AI Sai Đã Sửa (Y6 - Điểm A)
- **Đầy đủ 6/6 file nhật ký trong `docs/ai-logs/`:**
  1. `01_test_design_ai.md` (AI RAG sinh Test Plan & 27 Test Cases)
  2. `02_junit_script_ai.md` (Sinh 83 Unit Test JUnit 5)
  3. `03_selenium_pom_ai.md` (Sinh POM & TestNG)
  4. `04_debug_logs_ai.md` (Phân tích Stack Trace & ảnh chụp lỗi)
  5. `05_github_actions_ai.md` (Thiết kế CI/CD Workflow)
  6. `06_code_review_ai.md` (AI Code Review & Refactor loại bỏ trùng lặp Locator)
- **Các điểm AI làm sai / thiếu đã tự tay chỉnh sửa:**
  1. AI xếp đầu số SĐT `0801234567` là sai → sửa thành `0101234567` (đầu số `08x` hợp lệ tại VN).
  2. AI giữ `LoginPage` dùng `By.id("username")` không khớp JSP thật (`name="username"`) → sửa sang `By.name("username")` & SweetAlert2 `.swal2-html-container`.
  3. AI đặt ca confirm password trên dòng SĐT rỗng (`BUG-TEST-01`) & dùng `"123"` 3 ký tự (`BUG-TEST-02`) → sửa `'N/A'` và `"123456"`.
  4. AI cấu hình Surefire mặc định bị xung đột JUnit 5 vs TestNG → tách profile `testng` riêng trong `pom.xml`.

### Slide 10: Kịch Bản Demo & Tổng Kết
- **Kịch bản Demo trực tiếp (3 phút):**
  1. Chạy `mvn test -Dtest=*ControllerTest` → **83/83 PASS** trong ~4 giây.
  2. Chạy cấu hình `TestNG - Demo Chậm (Chrome UI)` (hoặc `TestNG - Chạy Web Thật (Tomcat localhost:8080)`) → Chrome tự động thực thi **14/14 PASS**.
  3. Mở tab **GitHub Actions** → Pipeline báo **Xanh (Pass)** và tải Artifact `test-execution-results`.
- **Cảm ơn Giảng viên đã lắng nghe — Sẵn sàng trả lời vấn đáp!**

---

## 🎤 BỘ CÂU HỎI VẤN ĐÁP TRỌNG TÂM & GỢI Ý TRẢ LỜI

1. **Cách phân tích giá trị biên trong Test Case của bạn:**
   - Áp dụng cho **Độ dài SĐT** (9, 10, 11, 12 ký tự), **Mật khẩu** (5, 6, 8 ký tự), **Đơn giá sản phẩm** (`-1`, `0`, `1.000đ`, `20.000.000đ`, `50.000.000đ`), **Số lượng giỏ hàng** (`0`, `1`, `99`, `100`), và **Đơn tối thiểu Voucher** (`99.000đ`, `100.000đ`, `101.000đ`) thông qua `@ParameterizedTest` + `@CsvSource` và `@DataProvider`.
2. **Giải thích cấu trúc Page Object Model và cách tổ chức Locator:**
   - Mỗi màn hình là 1 class trong `ui/pages/` kế thừa `BasePage` (chứa `WebDriverWait` & SweetAlert2 Locators dùng chung). Test class trong `ui/tests/` không bao giờ chứa `By.id`/`By.xpath`, chỉ gọi hàm nghiệp vụ như `loginPage.login(...)`, giúp khi JSP đổi HTML chỉ cần sửa tại 1 chỗ duy nhất trong Page Class.
3. **Chỉ ra điểm nào AI làm sai mà bạn đã tự tay chỉnh sửa lại:**
   - Nêu 4 điểm cụ thể ở Slide 9: đầu số `08` Việt Nam trong `AuthControllerTest:74`, Locator `By.id("username")` lệch với `login_admin.jsp` trong `LoginPage`, dữ liệu gây hiểu nhầm `BUG-TEST-01` & `"123"` `BUG-TEST-02`, và tách profile `surefire-testng` trong `pom.xml` để chạy song song JUnit 5 + TestNG.
