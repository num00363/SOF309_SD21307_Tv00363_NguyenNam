# Nhật ký AI: Code Review & Tối Ưu Mã Nguồn Kiểm Thử (Tuần 6 - Y6 Điểm A)

- **Môn học:** SOF309 - Kiểm thử nâng cao cùng AI
- **Giảng viên hướng dẫn:** ThS. Trần Quang Bình (binhtq7 - Thầy Mười Giáo)
- **Sinh viên thực hiện:** Nguyễn Nam
- **Mã số sinh viên (MSSV):** TV00363
- **Lớp:** SD21307
- **Dự án Web cá nhân:** TEA POS - Hệ thống Quản Lý & Bán Hàng Trà Sữa / Cà Phê
- **Thời gian thực hiện:** Tuần 6 (07/12/2026)
- **Hệ thống AI sử dụng:** **Gemini 4 Neon** (Google DeepMind)

---

## 1. Ngữ cảnh & Mục tiêu

* **Mục tiêu Tuần 6 (Hoàn thiện hồ sơ Điểm A - Y6):**
  1. Đưa toàn bộ mã nguồn kiểm thử (5 class JUnit 5 `controllers/`, 4 Page Objects `ui/pages/`, 3 class TestNG `ui/tests/`, `TestListener`, `DriverManager`, `pom.xml`, `testng.xml`) cho AI thực hiện **Code Review** chuyên sâu.
  2. Loại bỏ code trùng lặp (DRY - *Don't Repeat Yourself*), tập trung hóa các Locator dùng chung và xác nhận không có `Thread.sleep()` gây đơ luồng.
  3. Hoàn thiện đủ **6/6 file minh chứng AI** trong `docs/ai-logs/` để đạt trọn vẹn tiêu chí **Hạng A (8.0 - 10.0)**.

---

## 2. Câu lệnh đã gửi cho AI (Prompt)

```text
Bạn là Principal QA Automation Architect. Hãy Code Review toàn bộ mã nguồn test của dự án TEA POS (controllers/*Test.java, ui/pages/*.java, ui/tests/*.java, ui/listeners/TestListener.java, ui/utils/DriverManager.java):
1. Chỉ ra các đoạn Locator bị khai báo lặp lại hoặc XPath dễ gãy giữa LoginPage, RegisterPage và ProductPage.
2. Kiểm tra chuẩn POM: tuyệt đối không đặt Locator trực tiếp trong ui/tests/, không dùng Thread.sleep().
3. Đề xuất refactor để code gọn sạch hơn nhưng vẫn giữ nguyên 100% pass cho 83 JUnit 5 và 14 Selenium TestNG.
```

---

## 3. Kết quả đánh giá từ AI (Raw Output)

1. **Điểm đạt chuẩn cao:**
   - Tách lớp chuẩn **Page Object Model**: 100% Locator nằm trong `ui/pages/`, `ui/tests/` chỉ gọi hành động nghiệp vụ (`loginPage.login(...)`, `productPage.createProduct(...)`).
   - Sử dụng `WebDriverWait` + `Actions.pause()` cho SlowMo demo, **0 lệnh `Thread.sleep()`** trong toàn bộ `src/test/`.
   - `DriverManager` quản lý `ThreadLocal<WebDriver>` an toàn luồng và tự động bật Headless Chrome khi `CI=true`.
   - `pom.xml` tách biệt rạch ròi `surefire-junit-platform` (83 Unit Test) và `surefire-testng` (14 UI Test).
2. **Điểm cần tối ưu (Refactor):**
   - Bộ 3 Locator SweetAlert2 (`.swal2-title`, `.swal2-html-container`, `.swal2-confirm`) đang bị khai báo lặp lại ở cả `LoginPage`, `RegisterPage` và `ProductPage`.
   - Trong `ProductPage`, mẫu XPath động tìm dòng sản phẩm theo tên bị viết lặp lại ở 2 hàm `clickEditProduct()` và `deleteProduct()`.
   - `RegisterPage` thiếu `scrollIntoView` + `pauseForDemo()` khi tick checkbox `#dongYDieuKhoan` so với `ProductPage`.

---

## 4. Chỉnh sửa của Sinh viên & Bảng Truy Vết Refactor (Tuần 6)

| Mã Review | File Tối Ưu | Dòng Trước Sửa | Vai Trò Đảm Nhận | Vấn Đề Cần Cải Thiện | Đã Refactor Ở Dòng & Cách Tối Ưu |
|:---|:---|:---:|:---|:---|:---|
| **CR-POM-01** | `src/test/java/com/poly/sof309/ui/pages/BasePage.java` | Dòng 16-24 (cũ) | Lớp nền tảng Page Object Model dùng chung cho mọi màn hình | Thiếu hằng số Locator và helper xử lý popup SweetAlert2 dùng chung toàn hệ thống | **Dòng 18-20 & 89-103:** Tập trung hóa `SWAL_TITLE`, `SWAL_MESSAGE`, `SWAL_CONFIRM` và 4 hàm `isSwalMessageDisplayed()`, `getSwalTitle()`, `getSwalMessage()`, `clickSwalConfirm()` |
| **CR-POM-02** | `src/test/java/com/poly/sof309/ui/pages/LoginPage.java` | Dòng 16-21 & 49-67 (cũ) | Quản lý Locator & thao tác đăng nhập Admin/Customer | Khai báo trùng 3 Locator SweetAlert2 đã có ở `BasePage` | **Dòng 49-67:** Gỡ bỏ Locator thừa, gọi trực tiếp `isSwalMessageDisplayed()`, `getSwalTitle()`, `getSwalMessage()`, `clickSwalConfirm()` |
| **CR-POM-03** | `src/test/java/com/poly/sof309/ui/pages/RegisterPage.java` | Dòng 21-24 & 45-68 (cũ) | Quản lý Locator & thao tác form Đăng ký thành viên | Trùng 3 Locator SweetAlert2 và thiếu `scrollIntoView`/`pauseForDemo` khi tick điều khoản | **Dòng 43-66:** Dùng helper SweetAlert2 từ `BasePage` và bổ sung `scrollIntoView(termsCheckbox)` + `pauseForDemo()` |
| **CR-POM-04** | `src/test/java/com/poly/sof309/ui/pages/ProductPage.java` | Dòng 22-23 & 94-116 (cũ) | Quản lý Locator & thao tác CRUD sản phẩm Admin | Lặp XPath tìm dòng sản phẩm theo tên ở `clickEditProduct()` và `deleteProduct()`, lặp `.swal2-title`/`.swal2-confirm` | **Dòng 40-42 & 88-112:** Tách helper `productRowActionLocator(productName, actionSubXpath)` dùng chung và gọi `clickSwalConfirm()`, `getSwalTitle()` từ `BasePage` |

---

## 5. Checklist Hồ Sơ Minh Chứng AI Điểm A (`docs/ai-logs/` — 6/6 Hoàn Tất)

| STT | Tên File Minh Chứng | Giai Đoạn | Trạng Thái |
|:---:|:---|:---|:---:|
| 1 | `01_test_design_ai.md` | Tuần 1 — Thiết kế Đặc tả, Test Plan & Test Cases bằng AI RAG | ✅ Hoàn thành |
| 2 | `02_junit_script_ai.md` | Tuần 2 — Viết 83 Unit Test JUnit 5 (`@ParameterizedTest`, `assertThrows`, `@Timeout`) | ✅ Hoàn thành |
| 3 | `03_selenium_pom_ai.md` | Tuần 3–4 — Xây dựng Selenium POM & TestNG (`@DataProvider`, `groups`, `ITestListener`) | ✅ Hoàn thành |
| 4 | `04_debug_logs_ai.md` | Tuần 5 — Phân tích Stack Trace & Debug lỗi Automation/Headless | ✅ Hoàn thành |
| 5 | `05_github_actions_ai.md` | Tuần 5 — Tự động hóa CI/CD GitHub Actions & Artifacts | ✅ Hoàn thành |
| 6 | `06_code_review_ai.md` | Tuần 6 — AI Code Review, Refactor POM & Chốt hồ sơ điểm A | ✅ Hoàn thành |
