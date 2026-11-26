# Nhật ký AI: Phân Tích Stack Trace & Debug Lỗi Automation (Tuần 5 - Y5 & Y6)

- **Môn học:** SOF309 - Kiểm thử nâng cao cùng AI
- **Giảng viên hướng dẫn:** ThS. Trần Quang Bình (binhtq7 - Thầy Mười Giáo)
- **Sinh viên thực hiện:** Nguyễn Nam
- **Mã số sinh viên (MSSV):** TV00363
- **Lớp:** SD21307
- **Dự án Web cá nhân:** TEA POS - Hệ thống Quản Lý & Bán Hàng Trà Sữa / Cà Phê
- **Thời gian thực hiện:** Tuần 5 (30/11 - 06/12/2026)
- **Hệ thống AI sử dụng:** **Gemini 4 Neon** (Google DeepMind)

---

## 1. Ngữ cảnh & Mục tiêu

* **Mục tiêu Tuần 5 (Debug Logs - Y6):**
  1. Thu thập các lỗi và Stack Trace phát sinh khi tích hợp Selenium POM + TestNG + Maven Surefire + Chrome Headless trên CI/CD.
  2. Đưa log lỗi cho AI phân tích nguyên nhân gốc rễ (Root Cause Analysis), áp dụng bản vá chính xác và lưu vết rõ file sửa, dòng lỗi, vai trò và cách khắc phục.

---

## 2. Câu lệnh đã gửi cho AI (Prompt)

```text
Tôi gặp 3 lỗi sau khi ghép JUnit 5 (Tuần 2) với TestNG + Selenium 4 (Tuần 3-4) và chạy Headless trên CI/CD:
1. Chạy `mvn test -Dgroups=smoke` nhưng Surefire vẫn gọi JUnitPlatformProvider, báo "No tests were executed" và bỏ qua testng.xml.
2. Selenium bấm nút đăng nhập tại LoginPage bị NoSuchElementException trên `By.id("username")`, và khi chạy trên Ubuntu headless bị lỗi `DevToolsActivePort file doesn't exist` nếu thiếu cờ sandbox.
3. Khi test fail, `@AfterMethod` đóng WebDriver trước hoặc không đồng bộ khiến `ITestListener.onTestFailure` có thể lấy nhầm driver null.
Hãy phân tích từng stack trace và đưa ra phương án sửa triệt để.
```

---

## 3. Phân tích của AI & Bảng Truy Vết Debug Chi Tiết

| Mã Debug | File Sửa Lỗi | Dòng Gây Lỗi | Vai Trò Đảm Nhận | Phần Cốt Lõi Gây Nên Bug / Exception | Đã Fix Ở Dòng & Cách Fix |
|:---|:---|:---:|:---|:---|:---|
| **DBG-CI-01** | `pom.xml` | Dòng 114-120 (cũ) | Điều phối `maven-surefire-plugin` giữa JUnit 5 và TestNG | Khi cùng tồn tại `junit-jupiter` và `testng` trong `<dependencies>`, Surefire mặc định chọn `surefire-junit-platform` nên bỏ qua `testng.xml` và các `@Test` của TestNG | **Dòng 116-156:** Tách `<includes>**/controllers/*Test.java</includes>` cho JUnit 5 mặc định, và tạo `<profile id="testng">` kích hoạt tự động khi có `-Dgroups` hoặc `-Ptestng` sử dụng `surefire-testng:3.2.5` + `testng.xml` |
| **DBG-UI-01** | `src/test/java/com/poly/sof309/ui/pages/LoginPage.java` | Dòng 16-19 (cũ) | Định nghĩa Locator tương tác form Đăng nhập | `NoSuchElementException: Unable to locate element: {"method":"css selector","selector":"#username"}` do JSP thực tế (`login_admin.jsp:34`, `login_customer.jsp:34`) chỉ có thuộc tính `name="username"`, không có `id="username"` | **Dòng 14-20:** Sửa toàn bộ sang `By.name("username")`, `By.name("password")`, `By.cssSelector(".swal2-html-container")` và kế thừa `BasePage` dùng `WebDriverWait` |
| **DBG-CI-02** | `src/test/java/com/poly/sof309/ui/utils/DriverManager.java` | Khởi tạo `ChromeDriver` (cũ) | Thiết lập `ChromeOptions` chạy trình duyệt cho cả Local & CI Ubuntu | Thiếu các cờ `--headless=new`, `--no-sandbox`, `--disable-dev-shm-usage` trên container Linux khiến Chrome crash khi chạy không có X11 Display | **Dòng 22-31:** Kiểm tra `System.getenv("CI")` hoặc `-Dheadless=true` để tự động nạp đủ `--headless=new`, `--no-sandbox`, `--disable-dev-shm-usage`, `--disable-gpu`, `--window-size=1920,1080` |
| **DBG-LST-01** | `src/test/java/com/poly/sof309/ui/tests/BaseUiTest.java` & `TestListener.java` | Chu kỳ `@AfterMethod` vs `onTestFailure` | Chụp ảnh màn hình đúng khoảnh khắc lỗi rồi mới dọn WebDriver | Nếu đóng `driver` sai thời điểm hoặc dùng biến `static WebDriver` không an toàn luồng, `TakesScreenshot` có thể nhận `null` | **BaseUiTest Dòng 28-39 & TestListener Dòng 33-41:** Dùng `ThreadLocal<WebDriver>` trong `DriverManager`, chụp ảnh trong `onTestFailure` trước khi `@AfterMethod` gọi `DriverManager.quitDriver()` |
| **DBG-UI-02** | `src/test/java/com/poly/sof309/ui/tests/LoginTest.java` | Dòng 25 | Dữ liệu kỳ vọng `@DataProvider("loginAccounts")` ca `lockedUser` | AssertionError thực tế (đã chụp bằng chứng `screenshots/testAdminStaffLoginDataDriven_20261126_224323.png`): kỳ vọng `'tạm khóa'` trong khi thông báo chuẩn của `LoginController` là `'khóa tạm thời 5 phút'` | **Dòng 25:** Cập nhật `expectedMarker` từ `"tạm khóa"` → `"khóa tạm thời"` khớp đúng `LoginController.java:122` |
