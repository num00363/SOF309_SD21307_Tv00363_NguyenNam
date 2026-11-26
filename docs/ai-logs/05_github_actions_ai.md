# Nhật ký AI: Tự Động Hóa Pipeline CI/CD Với GitHub Actions (Tuần 5 - Y5 & Y6)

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

* **Mục tiêu Tuần 5 (Y5):**
  1. Thiết lập workflow CI/CD tại `.github/workflows/test.yml` tự động kích hoạt khi `push` hoặc `pull_request` vào nhánh `main`/`master`.
  2. Chạy đầy đủ cả **Unit Test JUnit 5 (Y3)** và **Selenium POM + TestNG Smoke/Regression Suite (Y4)** ở chế độ **Chrome Headless** trên máy chủ ảo `ubuntu-latest`.
  3. Đóng gói và upload báo cáo `target/surefire-reports/` cùng ảnh chụp màn hình lỗi `screenshots/` lên mục **GitHub Actions Artifacts** kể cả khi có step bị fail (`if: always()`).

---

## 2. Câu lệnh đã gửi cho AI (Prompt)

```text
Dựa trên file .github/workflows/test.yml hiện tại của tôi, hãy nâng cấp thành pipeline CI/CD chuẩn Tuần 5 của môn SOF309:
- Chạy trên ubuntu-latest với JDK 17 (Temurin) và cache Maven.
- Kiểm tra Google Chrome sẵn có trên runner Ubuntu.
- Chạy lần lượt:
  1. Unit Test JUnit 5 (`mvn -B clean test -Dtest=*ControllerTest`)
  2. Smoke Tests Selenium POM + TestNG (`mvn -B test -Dgroups=smoke`) với `CI: "true"` để tự bật Chrome Headless
  3. Full Regression Suite TestNG (`mvn -B test -Ptestng`) với `CI: "true"`
- Upload Artifact tên `test-execution-results` chứa `target/surefire-reports/` và `screenshots/` với điều kiện `if: always()`.
```

---

## 3. Kết quả do AI sinh ra & Cấu hình đã áp dụng (`.github/workflows/test.yml`)

```yaml
name: CI Automation Test Suite

on:
  push:
    branches: [ main, master ]
  pull_request:
    branches: [ main, master ]
  workflow_dispatch:

jobs:
  test:
    runs-on: ubuntu-latest

    steps:
      - name: Checkout Code
        uses: actions/checkout@v4

      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'
          cache: maven

      - name: Verify Chrome Browser on Runner
        run: google-chrome --version

      - name: Run Unit Tests (JUnit 5 - Y3)
        run: mvn -B clean test -Dtest=*ControllerTest

      - name: Run Smoke Tests (Selenium POM + TestNG Headless - Y4/Y5)
        env:
          CI: "true"
        run: mvn -B test -Dgroups=smoke

      - name: Run Full Selenium POM Regression Suite (TestNG Headless)
        env:
          CI: "true"
        run: mvn -B test -Ptestng

      - name: Upload Test Report & Screenshots
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: test-execution-results
          path: |
            target/surefire-reports/
            screenshots/
```

---

## 4. Chỉnh sửa & Kiểm chứng Cục Bộ Trước Khi Push

1. **Bổ sung `workflow_dispatch`:** Giúp giảng viên hoặc sinh viên có thể bấm nút **Run workflow** thủ công trên tab Actions của GitHub bất kỳ lúc nào để demo vấn đáp.
2. **Tách riêng 3 bước chạy test:** Giúp dễ dàng quan sát trực tiếp trên log GitHub Actions: Unit Test (JUnit 5) → Smoke UI Test (TestNG) → Full Regression UI Test (TestNG).
3. **Kiểm chứng tương đương trên máy local:** Chạy cùng các lệnh Maven với `-Dheadless=true` xác nhận Chrome Headless khởi động, tương tác DOM `TestWebServer` và báo cáo Surefire xuất ra chính xác 100%.
