# TÀI LIỆU ĐẶC TẢ SẢN PHẨM PHẦN MỀM (PRODUCT SPECIFICATIONS)
**Dự án:** Hệ Thống Quản Lý Quán Trà Sữa & Bán Hàng Trực Tuyến TEA POS  
**Đơn vị phát triển:** Nhóm Kỹ Sư Phần Mềm CodeDevSquad  
**Tiêu chuẩn tài liệu:** Software Requirements Specification (SRS) - IEEE Std 830-1998  
**Phiên bản:** 2.0.0 (Bản hoàn thiện tốt nghiệp)  
**Ngày cập nhật:** 09/11/2026  

---

## 1. GIỚI THIỆU TỔNG QUAN HỆ THỐNG (PRODUCT OVERVIEW)

### 1.1. Mục tiêu và sứ mệnh sản phẩm
TEA POS là hệ sinh thái phần mềm quản lý và bán lẻ chuyên biệt dành cho các thương hiệu F&B (Trà sữa, Cà phê, Trà hoa quả, Đồ uống pha chế). Hệ thống kết hợp hài hòa giữa hai mô hình:
1. **O2O (Online-to-Offline / Click & Collect):** Cho phép khách hàng đặt đồ uống từ xa qua Web Portal, tùy biến đá/đường/toppings, hẹn giờ đến quán lấy nước, tích điểm CRM và thanh toán chuyển khoản tự động qua mã VietQR.
2. **In-Store POS (Point-of-Sale):** Màn hình cảm ứng bán lẻ tại quầy với tốc độ cao, hỗ trợ thu ngân chốt đơn trong vòng 5 giây, tra cứu lịch sử mua sắm của hội viên và tiếp nhận - điều phối đơn đặt online tức thì.
3. **HQ Admin (Headquarters Management):** Bảng điều khiển trung tâm giúp chủ quán giám sát doanh thu theo thời gian thực, điều hành kho đồ uống, phân quyền nhân sự và kiểm soát gian lận qua nhật ký hộp đen (Audit Trail).

```
┌────────────────────────────────────────────────────────────────────────┐
│                    KIẾN TRÚC TỔNG THỂ HỆ THỐNG TEA POS                 │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │
    ┌───────────────────────────────┼───────────────────────────────┐
    ▼                               ▼                               ▼
[CUSTOMER PORTAL]              [RETAIL POS]                 [CENTRAL ADMIN]
• Xem Menu & Giá Size          • Màn hình bán hàng nhanh     • Báo cáo doanh thu KPI
• Tùy biến Đá / Đường / Topping• Tìm kiếm đồ uống tức thì    • Quản trị thực đơn & Size
• Giỏ hàng & Voucher VIP       • Tạo nhanh hội viên POS      • Quản trị Voucher & Khuyến mãi
• Đặt hàng hẹn giờ lấy nước    • Điều phối đơn Online        • Phân quyền & Quản lý nhân sự
• Cổng thanh toán VietQR       • In hóa đơn & Chốt ca        • Hộp đen kiểm toán (Audit Trail)
```

---

## 2. CHÂN DUNG NGƯỜI DÙNG & VAI TRÒ HỆ THỐNG (USER PERSONAS & ROLES)

| Vai Trò (Role) | Mã VT | Định Danh Hệ Thống | Mô Tả Trách Nhiệm & Quyền Hạn |
|:---|:---:|:---|:---|
| **Khách Hàng Vãng Lai** | - | Guest Customer | Xem thực đơn, tìm kiếm đồ uống, thêm vào giỏ hàng tạm tính, đăng ký tài khoản mới. |
| **Khách Hàng Thành Viên** | - | Registered Member | Đặt hàng Click & Collect, áp dụng mã giảm giá cá nhân, tích lũy điểm CRM, xem lịch sử đơn hàng, thanh toán VietQR. |
| **Nhân Viên Thu Ngân** | 2 | Staff / Cashier | Đăng nhập hệ thống POS, order đồ uống tại quầy, áp voucher/điểm cho khách, nhận đơn online, đổi mật khẩu ca trực. |
| **Quản Trị Viên** | 1 | System Administrator | Toàn quyền quản trị hệ thống: Quản lý danh mục, sản phẩm, toppings, nhân viên, voucher, xem báo cáo doanh thu và nhật ký hệ thống. |

---

## 3. ĐẶC TẢ TÍNH NĂNG CHI TIẾT (FUNCTIONAL SPECIFICATIONS)

### 3.1. Phân hệ Khách hàng (Customer Web Portal)
- **UC-C01: Khám phá Thực đơn & Tìm kiếm Đồ uống:**
  - Hiển thị danh sách đồ uống phân chia theo nhóm danh mục: Trà sữa truyền thống, Trà trái cây, Cà phê đậm đà, Bánh ngọt ăn kèm.
  - Bộ lọc nhanh theo nhãn sản phẩm: `Mới ✨` (is_new = 1) và `Bán chạy 🔥` (is_bestseller = 1).
  - Tìm kiếm sản phẩm theo tên theo thời gian thực.
- **UC-C02: Tùy biến Đồ uống Cá nhân hóa (Customization):**
  - Lựa chọn kích cỡ ly: Size S, Size M, Size L (giá tự động cập nhật theo size).
  - Tùy chỉnh mức đá: 0%, 30%, 50%, 70%, 100% (bảo vệ bằng cờ `cho_phep_doi_da`).
  - Tùy chỉnh mức đường: 0%, 30%, 50%, 70%, 100% (bảo vệ bằng cờ `cho_phep_doi_duong`).
  - Chọn danh sách Toppings ăn kèm: Trân châu hoàng kim, Kem cheese phô mai, Thạch dừa, Pudding trứng (tổng tiền món tự động cộng dồn).
  - Nhập ghi chú đặc biệt cho thợ pha chế (Barista Note).
- **UC-C03: Quản lý Giỏ hàng Thông minh (Smart Cart):**
  - Cập nhật số lượng đồ uống realtime qua AJAX không cần reload trang.
  - Tính năng Checkbox chọn mua từng món (Partial Selection Checkout).
  - Xóa từng món hoặc dọn sạch toàn bộ giỏ hàng.
- **UC-C04: Quy trình Đặt hàng & Hẹn giờ Lấy nước (Click & Collect Checkout):**
  - Yêu cầu bắt buộc chọn giờ hẹn nhận nước tại quán (cách thời điểm hiện tại tối thiểu 15 phút, hỗ trợ chọn giờ vượt nửa đêm / qua ngày mới).
  - Áp dụng mã Voucher: Tự động tải kho voucher khả dụng dựa trên giá trị đơn hàng tối thiểu (`don_toi_thieu`) và hạng thành viên.
  - Trừ điểm tích lũy CRM: Quy đổi 1 điểm = 1.000đ trừ trực tiếp vào hóa đơn.
  - Tính thuế VAT tự động (8%) trên tổng tiền sau chiết khấu.
- **UC-C05: Thanh toán Chuyển khoản VietQR Tự động:**
  - Phát sinh mã QR VietQR chuẩn ngân hàng với số tiền chính xác và nội dung chuyển khoản là mã đơn hàng (`TEA-YYYYMMDD-XXXXX`).
  - Đồng hồ đếm ngược 10 phút.
  - Cơ chế Polling tự động kiểm tra trạng thái thanh toán qua API `/api/check-payment`.
  - Tự động chuyển hướng sang trang chi tiết đơn hàng khi nhận tín hiệu chuyển tiền thành công từ cổng Webhook SePay.

---

### 3.2. Phân hệ Bán lẻ tại Quầy (Point of Sale - POS)
- **UC-P01: Giao diện Bán hàng Cảm ứng Tốc độ cao:**
  - Lưới hiển thị đồ uống theo danh mục dạng thẻ trực quan.
  - Modal tùy biến size/đá/đường/toppings hiển thị ngay trên màn hình thu ngân.
  - Bảng hóa đơn tạm tính bên phải cho phép sửa số lượng, đổi ghi chú nhanh.
- **UC-P02: Tra cứu & Tạo nhanh Thành viên tại Quầy:**
  - Tra cứu khách hàng theo số điện thoại: Trả về tên, hạng hội viên, điểm tích lũy hiện có và danh sách voucher sở hữu.
  - Thêm nhanh khách hàng mới ngay tại quầy thu ngân chỉ với Tên + SĐT + Email.
- **UC-P03: Chốt Giao dịch & Bảo vệ Tính toàn vẹn Giá (Price Tampering Defense):**
  - Hỗ trợ thanh toán Tiền mặt (hoàn thành đơn ngay lập tức) hoặc Chuyển khoản VietQR tại quầy.
  - Phía máy chủ tự động tính toán lại toàn bộ đơn giá, toppings, chiết khấu và điểm thưởng, ngăn chặn tuyệt đối can thiệp sửa đổi giá từ trình duyệt.
  - Tự động cộng điểm tích lũy cho khách hàng: 10.000đ = 1 điểm.
  - Tự động kích hoạt cơ chế thăng hạng hội viên CRM (Đồng -> Bạc -> Vàng -> Kim Cương).
- **UC-P04: Tiếp nhận & Điều phối Đơn hàng Trực tuyến (Online Order Dispatcher):**
  - Quản lý luồng vòng đời đơn hàng: Chờ xác nhận (0) -> Đã xác nhận (1) -> Đang pha chế (2) -> Sẵn sàng giao khách (3) -> Hoàn tất (4) -> Đã hủy (5).
  - Tính năng hoàn tiền (Refund Operation) cho các đơn hàng chuyển khoản online bị hủy.

---

### 3.3. Phân hệ Quản trị Trung tâm (Admin Dashboard)
- **UC-A01: Báo cáo Doanh thu & Thống kê Thời gian thực:**
  - Thẻ chỉ số KPI: Tổng doanh thu hôm nay, số lượng đơn hoàn thành, số cốc nước đã bán, tổng số thành viên mới.
  - Biểu đồ đường doanh thu 7 ngày gần nhất và biểu đồ cột doanh thu 12 tháng.
  - Bảng xếp hạng Top 5 Sản phẩm bán chạy nhất và Top Nhân viên thu ngân xuất sắc nhất.
- **UC-A02: Quản trị Thực đơn Đồ uống & Kích cỡ Ly:**
  - Thêm mới, cập nhật, xóa mềm (Soft Delete) và xóa cứng (Hard Delete) sản phẩm.
  - Thiết lập giá bán độc lập theo từng kích cỡ ly (Size S/M/L) cho mỗi món.
  - Tải lên hình ảnh sản phẩm được kiểm tra an toàn định dạng (Whitelist: jpg, png, webp).
- **UC-A03: Quản trị Chương trình Khuyến mãi Voucher:**
  - Thiết lập mã Code, loại giảm giá (Giảm theo % hoặc Giảm tiền trực tiếp), mức giảm tối đa, giá trị đơn tối thiểu.
  - Giới hạn lượt sử dụng cá nhân và thời hạn hiệu lực của voucher.
- **UC-A04: Quản lý Nhân sự & Phân quyền:**
  - Quản lý danh sách nhân viên: Họ tên, SĐT, Email, Tên đăng nhập, Vai trò (Quản lý / Thu ngân).
  - Tự động khóa tài khoản sau 5 lần đăng nhập thất bại liên tiếp (chống tấn công Brute-force).
  - Reset mật khẩu nhân viên với mật khẩu mới được băm kèm muối Salted SHA-256 chuẩn xác.
- **UC-A05: Nhật ký Hộp đen Kiểm toán (Audit Trail):**
  - Ghi nhận tự động mọi thao tác nhạy cảm: Đăng nhập, Đăng xuất, Thêm/Sửa/Xóa sản phẩm, Đổi trạng thái đơn hàng, Hoàn tiền.
  - Lưu trữ địa chỉ IP máy khách, thời gian chính xác, dữ liệu trước và sau khi thay đổi (JSON Snapshot).

---

## 4. ĐẶC TẢ KIẾN TRÚC VÀ CƠ SỞ DỮ LIỆU (DATABASE SPECIFICATIONS)

### 4.1. Danh mục 19 Bảng Dữ liệu Vật lý
1. `VAI_TRO`: Lưu trữ danh mục quyền hạn nhân sự (1: Quản lý, 2: Thu ngân).
2. `HANG_THANH_VIEN`: Bảng cấu hình các mốc điểm xếp hạng CRM (Đồng, Bạc, Vàng, Kim Cương).
3. `KICH_CO`: Bảng master kích thước cốc nước (Size S, Size M, Size L).
4. `PHUONG_THUC_THANH_TOAN`: Danh mục hình thức chi trả (1: Tiền mặt, 2: Chuyển khoản QR).
5. `DANH_MUC`: Phân loại nhóm đồ uống (Mã tự sinh dạng `DM00001`).
6. `SAN_PHAM`: Thực đơn đồ uống mẹ (Mã tự sinh dạng `SP00001`).
7. `SAN_PHAM_KICH_CO`: Bản đồ giá bán và định lượng theo kích cỡ của sản phẩm.
8. `TOPPING`: Danh sách các loại topping ăn kèm (Mã tự sinh dạng `TP00001`).
9. `NHAN_VIEN`: Hồ sơ tài khoản nhân viên và thông tin bảo mật (Mã `NV00001`).
10. `KHACH_HANG`: Hồ sơ khách hàng, ví tích điểm và phân hạng hội viên (Mã `KH00001`).
11. `GIO_HANG`: Bảng giỏ hàng đại diện cho mỗi khách hàng thành viên.
12. `CHI_TIET_GIO_HANG`: Danh sách các cốc nước trong giỏ hàng.
13. `CHI_TIET_TOPPING_GIO_HANG`: Danh sách topping đi kèm cốc nước trong giỏ.
14. `CHUONG_TRINH_KHUYEN_MAI`: Bảng voucher giảm giá (Mã `KM00001`).
15. `DON_HANG`: Bảng hóa đơn chính (Mã tự sinh định dạng `TEA-YYYYMMDD-XXXXX`).
16. `CHI_TIET_DON_HANG`: Các cốc nước chốt mua trong hóa đơn.
17. `CHI_TIET_TOPPING`: Danh sách topping đi kèm từng cốc nước trong hóa đơn.
18. `NHAT_KY_HOAT_DONG`: Hộp đen ghi vết kiểm toán toàn diện hệ thống.
19. `THONG_KE_NGAY`: Bảng kết chuyển dữ liệu gộp phục vụ báo cáo phân tích nhanh.

---

## 5. ĐẶC TẢ PHI CHỨC NĂNG (NON-FUNCTIONAL SPECIFICATIONS)

### 5.1. Hiệu năng & Khả năng tải (Performance & Scalability)
- **Connection Pool:** HikariCP duy trì tối thiểu 5 kết nối nhàn rỗi và tối đa 20 kết nối đồng thời, thời gian timeout fail-fast 20 giây.
- **Thời gian phản hồi:**
  - Thao tác bán hàng POS: Dưới 200ms cho mỗi lượt thêm món / áp voucher.
  - Tải trang danh mục sản phẩm: Dưới 500ms khi có trên 1.000 sản phẩm trong CSDL.
  - Polling kiểm tra trạng thái chuyển khoản: Tần suất 3 giây/lần không làm quá tải CPU máy chủ.

### 5.2. An toàn thông tin & Bảo mật (Security Specifications)
- **Mã hóa Mật khẩu:** Thuật toán Salted SHA-256 độc bản: `SHA256(password + "[$tea_pos_salt_key$]" + salt)` với salt là tên đăng nhập hoặc email người dùng.
- **Chống SQL Injection:** 100% câu truy vấn dữ liệu động phải sử dụng đối tượng tham số hóa `PreparedStatement` hoặc Stored Procedure.
- **Chống Path Traversal:** Chuẩn hóa đường dẫn tập tin tệp ảnh bằng `getCanonicalPath()` trước khi đọc từ ổ đĩa.
- **Kiểm soát Tải tệp (File Upload Validation):** Chỉ chấp nhận định dạng ảnh trong danh sách an toàn (`.jpg`, `.jpeg`, `.png`, `.webp`, `.gif`), sinh tên ngẫu nhiên kết hợp Timestamp và UUID.
- **Chống Brute-force:** Tự động khóa tài khoản tạm thời 5 phút sau 5 lần nhập sai mật khẩu liên tiếp.
- **Tạo mã OTP an toàn:** Sử dụng thuật toán `java.security.SecureRandom` tạo mã OTP 6 chữ số ngẫu nhiên không thể dự đoán.

---

## 6. ĐẶC TẢ MÀN HÌNH, ĐƯỜNG DẪN & BẢNG PHẦN TỬ GIAO DIỆN (UI LOCATORS FOR AUTOMATION TESTING)

> *Tài liệu ánh xạ trực tiếp từ mã nguồn JSP (`src/main/webapp/views/`) sang các lớp Selenium Page Object (`src/test/java/com/poly/sof309/ui/pages/`). Selenium xác định vị trí nút/ô nhập liệu theo thứ tự ưu tiên: `By.id` → `By.name` → `By.cssSelector` → `By.xpath`.*

### 6.0. Bảng Tổng Hợp URL & Thứ Tự Điều Phối Trong `testng.xml`

| URL Màn Hình | Tệp JSP Giao Diện | Page Object Class | TestNG Test Class | Nhóm (`groups`) | Thứ Tự Thực Thi (`testng.xml` / `dependsOnMethods`) |
|:---|:---|:---|:---|:---|:---|
| `/login`, `/customer/login` | `views/auth/login_admin.jsp`<br>`views/auth/login_customer.jsp` | `LoginPage.java` | `LoginTest.java` | `smoke`, `auth` | Chạy tuần tự 5 bộ `@DataProvider("loginAccounts")` + 1 ca Portal VIP |
| `/register` | `views/auth/register.jsp` | `RegisterPage.java` | `RegisterTest.java` | `regression`, `auth` | Chạy tuần tự 4 bộ `@DataProvider("registerTestData")` |
| `/admin/sanpham` | `views/admin/san_pham.jsp`<br>`views/admin/sanpham-form.jsp` | `ProductPage.java` | `CrudTest.java` | `smoke`, `regression`, `crud` | Tuần tự theo chuỗi: `View` (`smoke`) → `Create` (`smoke`) → `Edit` (`regression`) → `Delete` (`regression`) |
| `/pos` | `views/pos/ban_hang.jsp` | *(Quầy POS)* | — | — | Kiểm thử nghiệp vụ thanh toán & bảo vệ giá (`BUG-CODE-02`) |
| `/checkout` | `views/portal/thanh_toan.jsp` | *(Thanh toán Portal)* | — | — | Kiểm thử hẹn giờ qua nửa đêm (`BUG-UI-03`) & đơn VietQR (`BUG-CODE-01`) |

---

### 6.1. Màn Hình Đăng Nhập Quản Trị / POS (`/login`) & Khách Hàng (`/customer/login`)

| ID / Locator Trong JSP | Loại Phần Tử | Thuộc Tính Định Danh (`LoginPage.java`) | Vai Trò & Công Dụng | Quy Tắc Validation / Phản Hồi |
|:---|:---|:---|:---|:---|
| `name="username"` *(chưa đặt `id`)* | `<input type="text">` | `By.name("username")` | Ô nhập Tên đăng nhập nhân viên (Admin/Staff) hoặc Email/SĐT khách hàng | Bắt buộc (`required`), không được rỗng; từ 3–30 ký tự đối với nhân sự |
| `name="password"` *(chưa đặt `id`)* | `<input type="password">` | `By.name("password")` | Ô nhập Mật khẩu đăng nhập | Bắt buộc (`required`), tối thiểu 6 ký tự; sai 5 lần liên tiếp khóa 5 phút (300s) |
| `button[type='submit']` | `<button type="submit">` | `By.xpath("//button[@type='submit']")` | Nút **"VÀO CA LÀM VIỆC"** (`/login`) hoặc **"ĐĂNG NHẬP THÀNH VIÊN"** (`/customer/login`) | Submit `POST`; Admin (`maVt=1`) → `/admin/dashboard`, Staff (`maVt=2`) → `/pos`, Customer → `/home` |
| `.alert.alert-success` | `<div>` | `By.cssSelector(".alert-success")` | Khung thông báo xanh hiển thị trạng thái thành công (vd: sau khi đăng ký xong) | Hiển thị khi có `requestScope.success` |
| `.swal2-title` / `.swal2-html-container` | Popup SweetAlert2 | `By.cssSelector(".swal2-title")`<br>`By.cssSelector(".swal2-html-container")` | Hộp thoại báo lỗi đăng nhập sai mật khẩu, tài khoản bị khóa hoặc chưa kích hoạt OTP | Hiển thị tự động khi `requestScope.error` khác rỗng; nút xác nhận `.swal2-confirm` |

---

### 6.2. Màn Hình Đăng Ký Thành Viên (`/register` — `views/auth/register.jsp`)

| ID / Locator Trong JSP | Loại Phần Tử | Thuộc Tính Định Danh (`RegisterPage.java`) | Vai Trò & Công Dụng | Quy Tắc Validation / Phản Hồi |
|:---|:---|:---|:---|:---|
| `#registerForm` | `<form method="POST">` | `id="registerForm"` | Form đăng ký tài khoản khách hàng CRM gửi về `/register` | Chặn submit phía client nếu vi phạm SĐT / Mật khẩu |
| `#tenKh` | `<input type="text">` | `By.id("tenKh")` | Ô nhập Họ và tên đầy đủ của khách hàng | Bắt buộc (`required`), không được để trống |
| `#soDienThoai` | `<input type="text">` | `By.id("soDienThoai")` | Ô nhập Số điện thoại di động (khóa định danh CRM & nhận OTP) | Tự lọc bỏ ký tự không phải số; phải đủ 10–11 chữ số chuẩn VN (`^0[35789][0-9]{8}$`), không trùng DB |
| `#email` | `<input type="email">` | `By.id("email")` | Ô nhập Địa chỉ Email cá nhân để nhận mã kích hoạt OTP | Bắt buộc đúng định dạng email (`type="email"`, `required`) |
| `#password` | `<input type="password">` | `By.id("password")` | Ô nhập Mật khẩu đăng nhập mới | Bắt buộc dài **tối thiểu 8 ký tự** (nếu `< 8` → hiện SweetAlert2 cảnh báo) |
| `#confirmPassword` | `<input type="password">` | `By.id("confirmPassword")` | Ô nhập lại Mật khẩu để xác nhận | Phải khớp chính xác 100% với giá trị của `#password` |
| `#dongYDieuKhoan` | `<input type="checkbox">` | `By.id("dongYDieuKhoan")` | Ô tích đồng ý Điều khoản sử dụng & Chính sách bảo mật | Bắt buộc tick (`required`, `value="1"`) trước khi submit |
| `button[type='submit']` | `<button type="submit">` | `By.xpath("//button[@type='submit']")` | Nút **"Đăng ký thành viên"** | Hợp lệ → chuyển sang `/customer/login?registered=true` hoặc bước xác thực OTP |
| `.swal2-title` / `.swal2-html-container` | Popup SweetAlert2 | `By.cssSelector(".swal2-html-container")` | Hiển thị cảnh báo sai SĐT, mật khẩu `< 8` ký tự, confirm không khớp hoặc SĐT đã tồn tại | Đóng bằng nút `.swal2-confirm` |

---

### 6.3. Màn Hình Quản Lý Sản Phẩm Admin (`/admin/sanpham` — `san_pham.jsp` & `sanpham-form.jsp`)

| ID / Locator Trong JSP | Loại Phần Tử | Thuộc Tính Định Danh (`ProductPage.java`) | Vai Trò & Công Dụng | Quy Tắc Validation / Phản Hồi |
|:---|:---|:---|:---|:---|
| `#productSearchInput` | `<input type="text">` | `By.id("productSearchInput")` | Ô tra cứu nhanh đồ uống theo tên hoặc mã sản phẩm (`onkeyup`) | Lọc realtime các dòng `.product-row` trong `#productTableBody` |
| `#filterCategory`, `#filterStatus`, `#filterNew`, `#filterHot` | `<select>` | `id="filterCategory"`, `id="filterStatus"`... | Bộ lọc danh sách theo Danh mục, Trạng thái bán, Nhãn Mới (`NEW`), Bán chạy (`HOT`) | Kết hợp đa điều kiện lọc và phân trang lại bảng |
| `a[href*='action=create']` | `<a>` Button | `By.cssSelector("a[href*='action=create']")` | Nút **"THÊM SẢN PHẨM MỚI"** trên đầu trang danh sách | Mở màn hình biểu mẫu `/admin/sanpham?action=create` |
| `#productTable` / `#productTableBody` / `.product-row` | `<table>` / `<tbody>` / `<tr>` | `By.id("productTableBody")`<br>`By.cssSelector("#productTableBody .product-row")` | Bảng hiển thị danh sách món uống kèm thuộc tính `data-masp`, `data-tensp`, `data-madm` | Mỗi dòng chứa nút Sửa (`.btn-action-edit`) và nút Xóa (`.btn-action-delete`) |
| `.btn-action-edit` | `<a>` Button | `By.xpath("//tr[...]/a[contains(@class,'btn-action-edit')]")` | Nút **"Sửa"** trên từng dòng sản phẩm | Mở form `/admin/sanpham?action=edit&id=<maSp>` |
| `.btn-action-delete` | `<button>` | `By.xpath("//tr[...]/button[contains(@class,'btn-action-delete')]")` | Nút **"Xóa"** trên từng dòng sản phẩm | Bật popup xác nhận SweetAlert2 (`.swal2-confirm`); có hóa đơn → Soft Delete, chưa có → Hard Delete (`BUG-SQL-04`) |
| `#productForm`, `#formAction`, `#formMaSp` | `<form>` / `<input hidden>` | `id="productForm"`, `id="formAction"`, `id="formMaSp"` | Form thêm mới/cập nhật đồ uống (`enctype="multipart/form-data"`) | Phân biệt luồng `create` vs `edit` qua `#formAction` |
| `#tenSp` | `<input type="text">` | `By.id("tenSp")` | Ô nhập Tên đồ uống | Bắt buộc (`required`), không được rỗng |
| `#maDm` | `<select>` | `By.id("maDm")` | Dropdown chọn Nhóm Danh Mục (vd: `DM00001`, `DM00002`) | Bắt buộc chọn 1 danh mục hợp lệ (`required`) |
| `#thuTuHienThi` | `<input type="number">` | `By.id("thuTuHienThi")` | Ô nhập Thứ tự hiển thị ưu tiên trên thực đơn | Số nguyên `>= 0` (`min="0"`, `required`) |
| `#moTa` | `<textarea>` | `By.id("moTa")` | Ô nhập Mô tả chi tiết hương vị đồ uống | Tùy chọn (nhận chuỗi mô tả) |
| `#size_active_<maSize>` | `<input type="checkbox">` | `By.id("size_active_1")` | Checkbox kích hoạt cấu hình giá cho từng kích cỡ ly (Size M/L...) | Bắt buộc chọn ít nhất 1 size mở bán trước khi lưu |
| `#size_price_<maSize>` | `<input type="number">` | `By.id("size_price_1")` | Ô nhập Đơn giá bán (VNĐ) theo từng size | Bắt buộc khi size được tick; `min="1000"`, `step="1000"` |
| `#size_volume_<maSize>` | `<input type="text">` | `By.id("size_volume_1")` | Ô nhập Định lượng thể tích cốc (vd: `350ml`, `500ml`) | Tự động bật/tắt đồng bộ theo `#size_active_<maSize>` |
| `button[type='submit']` | `<button type="submit">` | `By.xpath("//button[@type='submit']")` | Nút **"LƯU SẢN PHẨM"** cuối biểu mẫu | Redirect về `/admin/sanpham?msg=createsuccess` hoặc `updatesuccess` |

---

### 6.4. Màn Hình Quầy Thu Ngân POS (`/pos` — `views/pos/ban_hang.jsp`)

| ID / Locator Trong JSP | Loại Phần Tử | Vai Trò & Công Dụng | Ràng Buộc Nghiệp Vụ & Bảo Mật |
|:---|:---|:---|:---|
| `#posSearchProductInput` | `<input type="text">` | Ô tìm kiếm món nhanh theo tên hoặc mã sản phẩm tại quầy POS | Lọc tức thì lưới món `#posProductGrid` |
| `#btn_cat_all`, `#btn_cat_<maDm>`, `#f_all`, `#f_new`, `#f_hot` | `<button>` | Bộ lọc nhanh theo danh mục và nhãn `Mới ✨` / `Bán chạy 🔥` | Cập nhật trạng thái active và lọc thẻ món |
| `#posCartItems` | `<div>` | Danh sách các cốc nước đã thêm vào hóa đơn tạm tính bên phải | Hiển thị tên, size, đá/đường, toppings và số lượng |
| `#customerPhoneSearch` | `<input type="text">` | Ô nhập SĐT tra cứu nhanh thành viên CRM tại quầy | Chỉ nhận số; trả về `#customerNameResult` và `#customerPoints` |
| `#manualVoucherInput` | `<input type="text">` | Ô nhập mã Voucher khuyến mãi áp dụng cho hóa đơn | Kiểm tra đơn tối thiểu (`don_toi_thieu`) và hạn dùng |
| `#totalRawPrice`, `#totalDiscountPrice`, `#totalPointsPrice`, `#totalTaxPrice`, `#totalPayablePrice` | `<strong>` / `<span>` | Hiển thị tạm tính: Tiền hàng, Giảm Voucher, Trừ điểm CRM, VAT (8%), Tổng phải trả | Tự động cập nhật realtime khi thêm/sửa món |
| `#inputCustomerCash`, `#txtCashRefund` | `<input type="number">` / `<span>` | Ô nhập tiền khách đưa và tự tính tiền thừa trả khách | Hiển thị khi chọn phương thức tiền mặt (`#pt_cash`) |
| `#pt_cash`, `#pt_qr` | `<input type="radio">` | Radio chọn phương thức thanh toán: `1` (Tiền mặt) hoặc `2` (VietQR) | Đồng bộ giá trị vào `#submit_maPt` của `#posOrderForm` |
| `#posOrderForm`, `#submit_tongPhaiTra` | `<form>` / `<input hidden>` | Form ẩn gửi dữ liệu hóa đơn `POST /pos/checkout` | Server (`BanHangPOSController.java:427-480`) **tính lại toàn bộ giá** chống Price Tampering (`BUG-CODE-02`) |
| `#posQrModal`, `#posQrImage`, `#posQrCountdownText` | Modal Bootstrap | Popup hiển thị mã VietQR động và đồng hồ đếm ngược 120s | Polling tự động đối soát thanh toán SePay |

---

### 6.5. Màn Hình Thanh Toán Khách Hàng Portal (`/checkout` — `views/portal/thanh_toan.jsp`)

| ID / Locator Trong JSP | Loại Phần Tử | Vai Trò & Công Dụng | Ràng Buộc Nghiệp Vụ & Bảo Mật |
|:---|:---|:---|:---|
| `#checkoutForm` | `<form method="POST">` | Form đặt hàng Click & Collect gửi về `/checkout/place` | Gắn kèm `checkoutToken` chống double-submit |
| `#thoiGianHenLay` | `<select name="thoiGianHenLay">` | Dropdown chọn giờ hẹn khách đến quán lấy nước | Cách hiện tại tối thiểu 15 phút; hỗ trợ hẹn qua nửa đêm (`BUG-UI-03`) |
| `#ghiChuDon` | `<textarea name="ghiChuDon">` | Ghi chú chung cho toàn bộ đơn hàng | Tùy chọn gửi kèm đơn hàng cho quầy pha chế |
| `#pt_cash`, `#pt_qr` | `<input type="radio" name="maPt">` | Chọn thanh toán khi nhận tại quán (`1`) hoặc Chuyển khoản VietQR (`2`) | Chọn `2` → lưu DB trước (`BUG-CODE-01`) rồi chuyển tới trang quét QR |
| `#selectVoucher`, `#inputRedeemPoints` | `<select>` / `<input type="number">` | Chọn Voucher khả dụng của thành viên & nhập số điểm CRM muốn quy đổi | Giới hạn không vượt quá `diemTichLuy` hiện có (`1 điểm = 1.000đ`) |
| `#display_rawPrice`, `#display_discount`, `#display_pointsDiscount`, `#display_vat`, `#display_finalPrice` | `<strong>` / `<span>` | Bảng tóm tắt chi tiết tiền hàng, khấu trừ voucher/điểm, VAT 8% và tổng thanh toán | Backend (`PortalCheckoutController`) tính lại độc lập để đối chiếu trước khi lưu đơn |

