# SOF309: KIỂM THỬ NÂNG CAO CÙNG AI
> **Master Template Assignment dành cho Sinh viên FPT Polytechnic**  
> **Sinh viên thực hiện:** Nguyễn Nam | **MSSV:** TV00363 | **Lớp:** SD21307  
> **Dự án Web cá nhân:** TEA POS - Quản Lý & Bán Hàng Trà Sữa / Cà Phê  
> **Giảng viên hướng dẫn:** ThS. Trần Quang Bình (binhtq7 - Thầy Mười Giáo)  
> 📖 [Xem Cẩm nang hướng dẫn chi tiết từng tuần (Tuần 1 đến Tuần 6)](./docs/HUONG_DAN_CHI_TIET_6_TUAN.md)

---

## 📌 PHẦN I. SƠ ĐỒ LUỒNG THỰC HIỆN (TIMELINE FLOW)

```mermaid
flowchart LR
    A["1. Use this template\n(Tạo Repo cá nhân)"] --> B["2. Clone & Copy Web cũ\n(Dán vào src/main)"]
    B --> C["3. Đặc tả & Sinh Test Case\n(Docs & AI RAG - Y2)"]
    C --> D["4. Lập trình Test\n(JUnit Y3 & Selenium Y4)"]
    D --> E["5. CI/CD & AI Logs\n(Actions Y5 & Minh chứng Y6)"]
```

---

## 📅 PHẦN II. LỘ TRÌNH 6 TUẦN THỰC HIỆN ASSIGNMENT & CHECKLIST NỘP BÀI
> *Định hướng Assignment-Centric: Kế thừa toàn bộ kỹ thuật kiểm thử cốt lõi (Parameterized, Exception, Groups, DataProvider, Screenshot on Failure) vào dự án Web thực tế.*

| Tuần & Buổi gặp GV | Trọng tâm kỹ thuật thực hiện | Sản phẩm nghiệm thu trên GitHub | Trạng thái & Hạn nộp Google Classroom |
| :---: | :--- | :--- | :--- |
| **Tuần 1**<br>*(02/11 - 08/11)*<br>**Gặp Buổi 1** | • Khởi tạo Repo từ Template của Thầy.<br>• Đưa Web cá nhân vào `src/main/` và chạy mượt local (**Xong Y1**).<br>• Điền đặc tả `SPECIFICATIONS.md`, nạp AI RAG sinh **Test Plan** & **Test Case** (**Xong Y2**). | • Repo chuẩn tên `SOF309_SD21307_Tv00363_NguyenNam`.<br>• Web TEA POS chạy được local (`localhost:8080`).<br>• File `TEST_PLAN.md`, `TEST_CASES.md`, `BUG_REPORT.md`, `FIXED_BUGS.md`. | ✅ **Đã hoàn thành**<br>**Chủ Nhật (08/11)** — Đã nộp link Repo cá nhân. |
| **Tuần 2**<br>*(09/11 - 15/11)*<br>**Gặp Buổi 2** | • Viết Unit Test cho Controller trong `controllers/` (**Xong Y3**).<br>• **`@ParameterizedTest`** + `@CsvSource` kiểm tra biên Form.<br>• **`assertThrows()`** kiểm thử ngoại lệ bắt lỗi nghiệp vụ & `@Timeout`. | • Thư mục `src/test/java/com/poly/sof309/controllers/` (5 class test).<br>• Lệnh `mvn test -Dtest=*ControllerTest` đạt **83/83 Pass (100%)**.<br>• File `docs/ai-logs/01_test_design_ai.md` & `02_junit_script_ai.md`. | ✅ **Đã hoàn thành**<br>**Chủ Nhật (15/11)** — Đã nộp link commit Unit Test. |
| **Tuần 3**<br>*(16/11 - 22/11)*<br>**Gặp Buổi 3** | • Thiết kế khung **Selenium Page Object Model (POM)** (**Y4 - P1**).<br>• Xây dựng các Page Classes (`BasePage`, `LoginPage`, `RegisterPage`, `ProductPage`).<br>• Sử dụng `WebDriverWait` xử lý bất đồng bộ, tương tác DOM. | • Thư mục `src/test/java/com/poly/sof309/ui/pages/` & `ui/utils/`.<br>• Kịch bản Selenium mở Chrome chạy mượt mà ở local. | ✅ **Đã hoàn thành**<br>**Chủ Nhật (22/11)** — Kịch bản Selenium POM sẵn sàng. |
| **Tuần 4**<br>*(23/11 - 29/11)*<br>**Gặp Buổi 4** | • Nâng cấp **TestNG Framework** chuyên nghiệp (**Y4 - P2**).<br>• Gắn nhãn **`groups = "smoke"`** / `"regression"` và ràng buộc `dependsOnMethods`.<br>• **`@DataProvider`** tự động test lặp nhiều tài khoản.<br>• **`ITestListener`** tự động chụp ảnh màn hình khi test fail. | • File cấu hình `testng.xml`, `TestListener.java`.<br>• Bộ TestNG `LoginTest`, `RegisterTest`, `CrudTest` + `screenshots/`.<br>• File `docs/ai-logs/03_selenium_pom_ai.md`. | ✅ **Đã hoàn thành**<br>**Chủ Nhật (29/11)** — TestNG & Data-Driven chạy Pass 100%. |
| **Tuần 5**<br>*(30/11 - 06/12)*<br>**Gặp Buổi 5** | • Cấu hình CI/CD với **GitHub Actions** (`.github/workflows/test.yml`) (**Xong Y5**).<br>• Chạy test chế độ Chrome Headless trên Ubuntu.<br>• Upload báo cáo kiểm thử & ảnh chụp lỗi lên tab **Artifacts**.<br>• Đưa stack trace lỗi cho AI phân tích debug (Y6). | • Tab **Actions** trên GitHub chạy JUnit 5 + TestNG Headless.<br>• Artifact `test-execution-results` (`surefire-reports/` & `screenshots/`).<br>• File `docs/ai-logs/04_debug_logs_ai.md` & `05_github_actions_ai.md`. | ✅ **Đã hoàn thành**<br>**Chủ Nhật (06/12)** — Sẵn sàng chạy GitHub Actions Xanh. |
| **Tuần 6**<br>*(07/12)*<br>**Gặp Buổi 6 (Tổng kết)** | • Nhờ AI code review và tối ưu mã nguồn test (Y6).<br>• Rà soát đủ các file trong thư mục `docs/ai-logs/` để **đạt điểm A**.<br>• Chuẩn bị Slide thuyết trình bảo vệ (PowerPoint/PDF). | • Đầy đủ 6/6 file trong `docs/ai-logs/` (`06_code_review_ai.md`).<br>• File nén `.zip` nộp bài lưu trữ (`TV00363_NguyenNam_SOF309_Assignment.zip`).<br>• Slide thuyết trình sẵn sàng bảo vệ (`SLIDE_BAO_VE_SOF309.md` / `.pptx`). | ✅ **Đã hoàn thành**<br>**Thứ 4 (09/12)** — Sẵn sàng nộp file zip và Slide bảo vệ. |
| **Tuần 7**<br>*(11/12, 14/12, 16/12)* | **BẢO VỆ ASSIGNMENT CHÍNH THỨC TRƯỚC GIẢNG VIÊN** | • Thuyết trình Slide (3 phút).<br>• Demo test chạy tự động (3 phút).<br>• Vấn đáp trực tiếp với Giảng viên. | ⏳ **Bảo vệ tại lớp** |

---

## 🏆 BÁO CÁO NGHIỆM THU CHI TIẾT CÁ NHÂN (TUẦN 1 - TUẦN 6)

- **Tuần 1 (Y1 & Y2):** Đã tích hợp toàn bộ Web TEA POS vào `src/main/`, biên soạn [SPECIFICATIONS.md](./docs/SPECIFICATIONS.md) (kèm bảng Locator UI), [TEST_PLAN.md](./docs/TEST_PLAN.md), [TEST_CASES.md](./docs/TEST_CASES.md) (27 ca nghiệp vụ + 83 Unit Test + 14 UI Test kèm cột File & Dòng trong IntelliJ), [BUG_REPORT.md](./docs/BUG_REPORT.md), [FIXED_BUGS.md](./docs/FIXED_BUGS.md) (17/19 Bug ID đã sửa, 2 hạng mục Backlog), [CSDL.sql](./CSDL.sql), [ACTIVITY_LOG.md](./docs/ACTIVITY_LOG.md) và [01_test_design_ai.md](./docs/ai-logs/01_test_design_ai.md).
- **Tuần 2 (Y3):** Đã hoàn thiện 5 class Unit Test JUnit 5 trong `src/test/java/com/poly/sof309/controllers/` (`AuthControllerTest`, `ProductControllerTest`, `CartControllerTest`, `VoucherControllerTest`, `SampleControllerTest`) áp dụng `@ParameterizedTest`, `assertThrows()`, `@Timeout`; lệnh `mvn test -Dtest=*ControllerTest` đạt **83/83 Pass**; nhật ký AI tại [02_junit_script_ai.md](./docs/ai-logs/02_junit_script_ai.md).
- **Tuần 3 (Y4 - P1):** Đã xây dựng khung Selenium Page Object Model chuẩn trong `src/test/java/com/poly/sof309/ui/pages/` (`BasePage`, `LoginPage`, `RegisterPage`, `ProductPage`) và `ui/utils/` (`DriverManager`, `TestWebServer`), sử dụng hoàn toàn `WebDriverWait`.
- **Tuần 4 (Y4 - P2):** Đã nâng cấp lên TestNG (`testng.xml`), phân nhóm `groups = "smoke"` / `"regression"`, ràng buộc `dependsOnMethods` (`CrudTest`: View → Create → Edit → Delete), kiểm thử lặp `@DataProvider` (`LoginTest`, `RegisterTest`), tự động chụp ảnh lỗi `ITestListener` (`TestListener.java` → `screenshots/`), đạt **14/14 Pass**; nhật ký AI tại [03_selenium_pom_ai.md](./docs/ai-logs/03_selenium_pom_ai.md).
- **Tuần 5 (Y5 & Y6):** Đã cấu hình `.github/workflows/test.yml` chạy JUnit 5 + Selenium TestNG Headless Chrome trên Ubuntu (`CI=true`), upload `target/surefire-reports/` & `screenshots/` lên Artifacts; lưu nhật ký debug & CI/CD tại [04_debug_logs_ai.md](./docs/ai-logs/04_debug_logs_ai.md) và [05_github_actions_ai.md](./docs/ai-logs/05_github_actions_ai.md).
- **Tuần 6 (Y6 - Điểm A):** Đã thực hiện AI Code Review & Refactor POM (`BasePage`, `LoginPage`, `RegisterPage`, `ProductPage`), hoàn tất đủ **6/6 file minh chứng AI** với [06_code_review_ai.md](./docs/ai-logs/06_code_review_ai.md), chuẩn bị kịch bản & Slide thuyết trình tại [SLIDE_BAO_VE_SOF309.md](./docs/SLIDE_BAO_VE_SOF309.md) (kèm `.pptx`), tổng hợp bảng đối chiếu tại [BAO_CAO_TONG_HOP_KIEM_THU.md](./docs/BAO_CAO_TONG_HOP_KIEM_THU.md) và đóng gói `.zip` sẵn sàng bảo vệ Tuần 7.

### 📊 Bảng Tổng Hợp Kết Quả Kiểm Thử (JUnit - TestNG - Selenium)

| Báo Cáo / Trình Bày | JUnit | TestNG | Selenium |
| :--- | :--- | :--- | :--- |
| **Testcase** | **83 ca** (`TC_AUTH_*`, `TC_PROD_*`, `TC_CART_*`, `TC_VOUCHER_*`, `TC_AUTH_01..02`) | **14 ca** (`smoke`: 8 ca `UI_LOGIN_01..06`, `UI_CRUD_01..02`; `regression`: 6 ca `UI_REG_01..04`, `UI_CRUD_03..04`; `@DataProvider`, `dependsOnMethods`) | **14 kịch bản UI Chrome** (Đăng nhập Admin/Staff/Customer, Đăng ký biên, CRUD Sản phẩm View → Create → Edit → Delete) |
| **Các class đã code** | **5 class** (`src/test/java/com/poly/sof309/controllers/`): `AuthControllerTest.java` (26), `ProductControllerTest.java` (25), `CartControllerTest.java` (16), `VoucherControllerTest.java` (14), `SampleControllerTest.java` (2) | **5 class + `testng.xml`** (`src/test/java/com/poly/sof309/ui/`): `BaseUiTest.java`, `LoginTest.java`, `RegisterTest.java`, `CrudTest.java`, `TestListener.java` | **6 class POM & hạ tầng** (`ui/pages/` & `ui/utils/`): `BasePage.java`, `LoginPage.java`, `RegisterPage.java`, `ProductPage.java`, `DriverManager.java`, `TestWebServer.java` |
| **Kết Quả** | **83/83 PASS (100%)** (`mvn test -Dtest=*ControllerTest` → `BUILD SUCCESS`) | **14/14 PASS (100%)** (`Smoke: 8/8`, `Full: 14/14`, tự chụp ảnh lỗi vào `screenshots/`) | **14/14 PASS (100%)** (chạy ổn định cả Chrome UI & Headless CI/CD, 0 `Thread.sleep()`) |

> Chi tiết đầy đủ từng class và lệnh chạy xem tại [BAO_CAO_TONG_HOP_KIEM_THU.md](./docs/BAO_CAO_TONG_HOP_KIEM_THU.md).

---

## 🚀 PHẦN III. HƯỚNG DẪN 5 BƯỚC TÍCH HỢP WEB CÓ SẴN VÀO REPO

### 🔹 Bước 1: Khởi tạo Repo cá nhân từ Template
1. Tại **góc trên bên phải màn hình** trang này, nhấn nút xanh **Use this template** $\rightarrow$ chọn **Create a new repository**.
2. Điền thông tin biểu mẫu theo quy chuẩn:
   * **Repository name:** `SOF309_<MÃ_LỚP>_<MSSV>_<HọVàTên>` *(Ví dụ: `SOF309_SD21307_PD12345_NguyenVanA`)*
   * **Visibility:** Chọn **Public** (Bắt buộc để Giảng viên truy cập chấm bài).
3. Nhấn nút xanh **Create repository** ở đáy biểu mẫu.

![Hình 1: Nhấn 'Use this template' ở góc trên bên phải](image-1.png)  
*Hình 1: Nhấn nút xanh 'Use this template' ở góc trên bên phải trang GitHub của Thầy.*

---

### 🔹 Bước 2: Clone về máy tính & Chạy thử
1. Tại trang Repo cá nhân vừa tạo, nhấn nút xanh **Code** $\rightarrow$ chọn tab **HTTPS** hoặc **SSH** $\rightarrow$ bấm biểu tượng sao chép URL.

![Hình 2: Chọn tài khoản và đặt tên Repository chuẩn](image-2.png)  
*Hình 2: Chọn tài khoản cá nhân và đặt tên Repository đúng quy chuẩn.*

![Hình 3: Sao chép URL để clone về máy](image-3.png)  
*Hình 3: Nhấn nút 'Code' và sao chép đường dẫn Git clone.*

2. Mở Terminal / Git Bash trên máy tính, di chuyển đến thư mục học tập và gõ lệnh:
```bash
git clone https://github.com/<tai-khoan-cua-ban>/SOF309_<MÃ_LỚP>_<MSSV>_<HoTen>.git
```
> 💡 **Repo mẫu thực tế của Thầy để tham khảo:** [https://github.com/tqbinh1268/SOF309_SD21301_PS12345_TranQuangBinh.git](https://github.com/tqbinh1268/SOF309_SD21301_PS12345_TranQuangBinh.git)

---

### 🔹 Bước 3: Đưa Source Web cũ vào dự án
1. Mở thư mục dự án vừa clone bằng IntelliJ IDEA hoặc VS Code.
2. **Copy toàn bộ mã nguồn Web cũ** của bạn (các package Controllers, Services, Models, HTML/JSP...) dán vào thư mục `src/main/java/` và `src/main/resources/`.
3. Mở file `pom.xml`, dán thêm các thư viện cần thiết của web cũ (Jakarta Servlet, JSTL, MSSQL JDBC, HikariCP...) vào mục `<dependencies>`. File `pom.xml` đã cấu hình sẵn **JUnit 5**, **TestNG** và **Selenium WebDriver 4**.
4. Khởi động Web và kiểm tra tại `http://localhost:8080` để đảm bảo hệ thống chạy tốt (**Xong Y1**).

---

### 🔹 Bước 4: Viết Test Script & Tài liệu
1. **[Y2] Kế hoạch & Kịch bản Test:** Mở thư mục `docs/` để điền đặc tả `SPECIFICATIONS.md`, kế hoạch `TEST_PLAN.md` và bảng `TEST_CASES.md`.
2. **[Y3] Viết JUnit Test:** Viết các class test cho Controller trong `src/test/java/com/poly/sof309/controllers/`.
3. **[Y4] Viết Selenium UI Test:** Viết các class Page Object trong `src/test/java/com/poly/sof309/ui/pages/` và kịch bản TestNG trong `src/test/java/com/poly/sof309/ui/tests/`.
4. **[Y6] Lưu minh chứng AI (Điểm A):** Ghi chép câu lệnh (prompt), code AI sinh và code bạn tự sửa vào các file trong thư mục `docs/ai-logs/`.

---

### 🔹 Bước 5: Đẩy bài lên GitHub & Nộp link
```bash
# Chạy Unit Test JUnit 5 (Tuần 2)
mvn test -Dtest=*ControllerTest

# Chạy Selenium POM + TestNG Smoke Suite (Tuần 3-4-5)
mvn test -Dgroups=smoke -Dheadless=true

# Chạy toàn bộ TestNG Suite (Smoke + Regression)
mvn test -Ptestng -Dheadless=true

# Đẩy code lên GitHub
git add .
git commit -m "feat: complete week 3-5 selenium pom, testng and ci/cd"
git push origin main
```
* **Kiểm tra kết quả:** Truy cập tab **Actions** trên GitHub. Workflow tự động chạy và hiển thị dấu tích **Xanh lá cây (Pass)** (**Xong Y5**).
* **Nộp bài:** Sao chép đường link GitHub Repo của bạn nộp vào **Google Classroom** của lớp.

---

## 📁 PHẦN IV. CẤU TRÚC THƯ MỤC QUY CHUẨN CỦA DỰ ÁN

```text
SOF309_SD21307_Tv00363_NguyenNam/
├── pom.xml                               # Đã tích hợp JUnit 5, TestNG & Selenium 4
├── testng.xml                            # File điều phối chạy Suite, Groups & Listeners
├── CSDL.sql                              # Script khởi tạo SQL Server & Seed Data TEA POS
├── .github/
│   └── workflows/
│       └── test.yml                     # [Y5] Tự động chạy JUnit + Selenium Headless trên CI
├── docs/                                # [Y2 & Y6] Tài liệu & Minh chứng AI
│   ├── HUONG_DAN_CHI_TIET_6_TUAN.md     # Cẩm nang hướng dẫn chi tiết từng tuần
│   ├── SPECIFICATIONS.md                # [Y1] Đặc tả nghiệp vụ Web TEA POS
│   ├── TEST_PLAN.md                     # [Y2] Kế hoạch kiểm thử (IEEE 829)
│   ├── TEST_CASES.md                    # [Y2-Y4] Bộ 124 Test Case kèm file & dòng IntelliJ
│   ├── BUG_REPORT.md                    # Báo cáo 19 lỗi & bảng truy vết chi tiết
│   ├── FIXED_BUGS.md                    # Báo cáo 17 lỗi đã sửa
│   ├── ACTIVITY_LOG.md                  # Nhật ký hoạt động SDLC
│   ├── SLIDE_BAO_VE_SOF309.md           # [Tuần 6] Nội dung 10 Slide & Kịch bản bảo vệ
│   ├── BAO_CAO_TONG_HOP_KIEM_THU.md     # Bảng tổng hợp báo cáo JUnit / TestNG / Selenium
│   └── ai-logs/                         # [Y6] Minh chứng tương tác AI (Điểm A - 6/6)
│       ├── README.md
│       ├── 01_test_design_ai.md
│       ├── 02_junit_script_ai.md
│       ├── 03_selenium_pom_ai.md
│       ├── 04_debug_logs_ai.md
│       ├── 05_github_actions_ai.md
│       └── 06_code_review_ai.md
├── src/
│   ├── main/                            # [Y1] Mã nguồn Web TEA POS (Java Servlet, JSP, Resources)
│   │   ├── java/
│   │   ├── resources/
│   │   └── webapp/
│   └── test/java/com/poly/sof309/
│       ├── controllers/                 # [Y3] Unit Test JUnit 5 (Parameterized, Exception, Timeout)
│       │   ├── AuthControllerTest.java
│       │   ├── CartControllerTest.java
│       │   ├── ProductControllerTest.java
│       │   ├── SampleControllerTest.java
│       │   └── VoucherControllerTest.java
│       └── ui/                          # [Y4] Selenium UI Test (POM + TestNG)
│           ├── utils/
│           │   ├── DriverManager.java
│           │   └── TestWebServer.java
│           ├── listeners/
│           │   └── TestListener.java
│           ├── pages/
│           │   ├── BasePage.java
│           │   ├── LoginPage.java
│           │   ├── RegisterPage.java
│           │   └── ProductPage.java
│           └── tests/
│               ├── BaseUiTest.java
│               ├── LoginTest.java
│               ├── RegisterTest.java
│               └── CrudTest.java
├── screenshots/                         # [Y4 & Y5] Tự động lưu ảnh chụp khi test fail
├── .gitignore
└── README.md
```

---

## 🎯 PHẦN V. BẢNG TIÊU CHÍ ĐÁNH GIÁ (RUBRIC Y1 - Y6)

| Hạng điểm | Yêu cầu hoàn thành | Chi tiết nghiệm thu |
| :---: | :--- | :--- |
| **A (8.0 - 10.0)** | **Y1 đến Y6** | • Hoàn thành toàn bộ test JUnit và Selenium.<br>• Pipeline GitHub Actions báo xanh.<br>• **Bắt buộc:** Đầy đủ các file minh chứng trong `docs/ai-logs/` và vấn đáp bảo vệ tốt. |
| **B (7.0 - 7.9)** | **Y1 đến Y5** | • Web chạy tốt, có kịch bản test, JUnit, Selenium và CI/CD Actions chạy pass (thiếu hoặc chưa hoàn chỉnh minh chứng AI Y6). |
| **C (5.0 - 6.9)** | **Y1 đến Y3** | • Web chạy được, có Test Plan/Test Case và chạy được Unit test JUnit (chưa làm Selenium UI và CI/CD). |
| **D (< 5.0)** | **Dưới 3 yêu cầu** | • Không hoàn thành đủ các yêu cầu cơ bản $\rightarrow$ **Học lại**. |
