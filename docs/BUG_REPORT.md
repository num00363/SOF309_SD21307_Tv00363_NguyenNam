# BÁO CÁO DANH MỤC LỖI & TRUY VẾT KHẮC PHỤC (BUG REPORT)
**Dự án:** TEA POS - Hệ Thống Quản Lý & Bán Hàng Trà Sữa / Cà Phê  
**Sinh viên:** Nguyễn Nam | **MSSV:** TV00363 | **Lớp:** SD21307  
**Tổng hợp:** **19 mã lỗi** (**17 Đã Fix** | **2 Backlog khuyến nghị**)

| Mức Độ | Số Lượng | Danh Sách Mã Lỗi |
|:---:|:---:|:---|
| **CRITICAL** | 5 | `BUG-SQL-01`, `BUG-SQL-02`, `BUG-CODE-01`, `BUG-CODE-02`, `BUG-CODE-03` |
| **HIGH** | 5 | `BUG-SQL-03`, `BUG-SQL-04`, `BUG-CODE-04`, `BUG-CODE-05`, `BUG-UI-01` |
| **MEDIUM** | 6 | `BUG-CODE-06` *(Backlog)*, `BUG-CODE-07`, `BUG-UI-02`, `BUG-UI-03`, `BUG-UI-04` *(Backlog)*, `BUG-UI-05` |
| **LOW** | 3 | `BUG-CODE-08`, `BUG-TEST-01`, `BUG-TEST-02` |

---

## 1. PHÂN HỆ CƠ SỞ DỮ LIỆU & SQL

| Mã Lỗi (Mức Độ) | File Sửa / Gây Lỗi | Bắt Đầu Từ Dòng | Ảnh Hưởng Chức Năng Web (Vai Trò) | Nguyên Nhân Cốt Lõi | Cách Sửa (Fix Ra Sao) | Trạng Thái |
|:---|:---|:---:|:---|:---|:---|:---:|
| **BUG-SQL-01**<br>*(CRITICAL)* | `src/main/resources/application.properties` | **Dòng 2** | **Toàn bộ hệ thống (Khởi động & DBConnect):** `DBConnect` đọc chuỗi JDBC để tạo HikariCP pool kết nối SQL Server. | `db.url` khai báo `databaseName=QuanLyQuanCafehetcuu1` (dư số `1`), sai lệch với tên DB trong `CSDL.sql` nên ứng dụng không mở được kết nối. | **Từ dòng 2:** Đổi `databaseName=QuanLyQuanCafehetcuu1` thành `databaseName=QuanLyQuanCafehetcuu` khớp 100% với `CSDL.sql`. | **Đã Fix** |
| **BUG-SQL-02**<br>*(CRITICAL)* | `CSDL.sql` | **Dòng 618** *(618, 622, 629)* | **Đăng nhập Admin, POS & Portal:** Khởi tạo 3 tài khoản mẫu `admin`, `staff`, `khach_vip@gmail.com`. | Seed data lưu mã băm SHA-256 không muối (`ef797c81...`), lệch với hàm `SecurityUtil.hashWithSalt()` (có muối `[$tea_pos_salt_key$]`). | **Từ dòng 618 (618, 622, 629):** Cập nhật 3 chuỗi băm Salted SHA-256 chuẩn cho mật khẩu `12345678` (`3db8fe20...`, `14afe2e9...`, `bf4e4a16...`). | **Đã Fix** |
| **BUG-SQL-03**<br>*(HIGH)* | `CSDL.sql` | **Dòng 320** *(320, 339, 369, 390, 410, 431)* | **Thêm mới Danh mục, Sản phẩm, Voucher, NV, KH, Topping:** 6 Stored Procedures tự sinh mã `DM`, `SP`, `KM`, `NV`, `KH`, `TP`. | Dùng `RIGHT('00000' + CAST(@val AS VARCHAR(10)), 5)` khiến khi sequence đạt `>= 100000` bị cắt thành `'00000'`, gây trùng khóa chính. | **Từ dòng 320 (và 339, 369, 390, 410, 431):** Thêm điều kiện `CASE WHEN @val <= 99999` để giữ nguyên toàn bộ chữ số khi vượt `99999`. | **Đã Fix** |
| **BUG-SQL-04**<br>*(HIGH)* | `src/main/java/controller/admin/SanPhamController.java` | **Dòng 208** *(208–226)* | **Xóa sản phẩm Admin (`/admin/sanpham`):** Chức năng xóa cứng (`performDelete`) các món chưa có hóa đơn bán. | Chỉ xóa `SAN_PHAM_KICH_CO` & `SAN_PHAM`, bỏ sót bản ghi tham chiếu ở `CHI_TIET_TOPPING_GIO_HANG` và `CHI_TIET_GIO_HANG`, gây lỗi khóa ngoại FK. | **Từ dòng 208 (208–226):** Thêm `deleteCartTopSql` và `deleteCartSql` vào cùng Transaction `setAutoCommit(false)` trước khi xóa giá & sản phẩm. | **Đã Fix** |

---

## 2. PHÂN HỆ BACKEND & BẢO MẬT

| Mã Lỗi (Mức Độ) | File Sửa / Gây Lỗi | Bắt Đầu Từ Dòng | Ảnh Hưởng Chức Năng Web (Vai Trò) | Nguyên Nhân Cốt Lõi | Cách Sửa (Fix Ra Sao) | Trạng Thái |
|:---|:---|:---:|:---|:---|:---|:---:|
| **BUG-CODE-01**<br>*(CRITICAL)* | `src/main/java/service/impl/DonHangServiceImpl.java` | **Dòng 98 & 145** *(98–113, 145–152)* | **Đặt hàng & Thanh toán VietQR (`/checkout`, `/pos`):** Lưu đơn hàng và theo dõi lịch sử `/profile/orders`. | Nhánh `maPt == 2` (VietQR) chỉ đẩy đơn vào RAM `PaymentStore.pendingOrders` mà không gọi `donHangRepository.add()`, khiến mất đơn khi restart Tomcat hoặc mở trang lịch sử. | **Từ dòng 98 (POS) & dòng 145 (Online):** Luôn gọi `donHangRepository.add(donHang)` lưu vào CSDL trước khi đưa vào cache `PaymentStore`. | **Đã Fix** |
| **BUG-CODE-02**<br>*(CRITICAL)* | `src/main/java/controller/pos/BanHangPOSController.java` | **Dòng 427** *(427–480)* | **Thanh toán tại quầy thu ngân POS (`/pos`):** Chốt hóa đơn, tính tiền hàng, giảm giá voucher và trừ điểm CRM. | Controller lấy thẳng `tongTienHang`, `tienGiamGia`, `tongPhaiTra` từ tham số HTTP client gửi lên, cho phép sửa DOM/request thành `0đ`. | **Từ dòng 427 (427–480):** Tính lại toàn bộ giá size (`sanPhamService`), topping (`toppingService`), voucher và điểm CRM ngay tại server. | **Đã Fix** |
| **BUG-CODE-03**<br>*(CRITICAL)* | `src/main/java/controller/ImageServlet.java` | **Dòng 49** *(49–74)* | **Hiển thị ảnh sản phẩm (`/assets/images/*`):** Đọc file ảnh từ thư mục upload trả về trình duyệt. | Nối trực tiếp `request.getPathInfo()` vào `new File(uploadDir, pathInfo)` không lọc `../`, tạo lỗ hổng Path Traversal đọc file hệ thống. | **Từ dòng 49 (49–74):** Chuẩn hóa `baseDir` & `targetFile` bằng `.getCanonicalFile()`, kiểm tra `startsWith(...)` và trả `403 Forbidden` nếu vượt phạm vi. | **Đã Fix** |
| **BUG-CODE-04**<br>*(HIGH)* | `src/main/resources/application.properties` | **Dòng 7 & 14** *(7–14)* | **Gửi Email OTP & Webhook thanh toán SePay (`/api/sepay-webhook`):** Xác thực đối soát chuyển khoản tự động. | Cờ `sepay.bypass=true` cho phép gọi Webhook duyệt đơn không cần Token; thông tin secret cần cấu hình qua biến môi trường. | **Từ dòng 7–14 (cờ ở dòng 14):** Khóa `sepay.bypass=false` và đặt placeholder `${EMAIL_USER:...}`, `${EMAIL_PASSWORD:...}`, `${SEPAY_TOKEN:...}`. | **Đã Fix** |
| **BUG-CODE-05**<br>*(HIGH)* | `src/main/java/service/impl/DonHangServiceImpl.java` | **Dòng 114 & 153** *(114–123, 153–162)* | **Trừ điểm tích lũy CRM & Lượt dùng Voucher:** Giữ đồng bộ điểm khách hàng và số lượng mã giảm giá khi chốt đơn. | Trừ điểm và giảm số lượng voucher trước khi insert `DON_HANG`, nhưng nếu `donHangRepository.add()` trả `false` thì không hoàn trả lại. | **Từ dòng 114 (POS) & dòng 153 (Online):** Bổ sung khối `else` hoàn tác `updateDiemTichLuy(..., true)` và `congSoLuongVoucher(...)` khi lưu DB lỗi. | **Đã Fix** |
| **BUG-CODE-06**<br>*(MEDIUM)* | `src/main/java/controller/pos/NhanDonOnlineController.java` | **Dòng 48** *(truy vấn lặp tại dòng 50)* | **Màn hình nhận đơn online tại quầy POS (`/pos/nhandon`):** Tải danh sách đơn hàng online và chi tiết món/topping. | Vòng lặp `for` gọi `donHangService.getDonHangById(dh.getMaDh())` cho từng đơn hàng (N+1 query), gây chậm khi số lượng đơn nhiều. | *Chưa fix (Backlog khuyến nghị):* Tối ưu bằng truy vấn `JOIN` gộp hoặc batch `IN (...)` trong `DonHangRepoImpl`. | **Backlog** |
| **BUG-CODE-07**<br>*(MEDIUM)* | `src/main/java/util/UploadUtil.java` | **Dòng 60** *(60–65)* | **Upload ảnh sản phẩm Admin:** Lưu tệp hình ảnh tải lên từ form thêm/sửa sản phẩm. | Không kiểm tra đuôi file trước khi ghi ra ổ đĩa, cho phép tải lên file độc hại (`.html`, `.jsp`). | **Từ dòng 60 (60–65):** Kiểm tra whitelist `.jpg`, `.jpeg`, `.png`, `.webp`, `.gif`; từ chối và trả `null` nếu sai định dạng. | **Đã Fix** |
| **BUG-CODE-08**<br>*(LOW)* | `KhachHangServiceImpl.java`<br>`NhanVienServiceImpl.java` | **KH: 134, 175**<br>**NV: 220** | **Đăng ký OTP & Quên mật khẩu:** Sinh mã xác thực OTP 6 chữ số gửi qua email. | Sử dụng `java.util.Random` (PRNG tuyến tính) khiến mã OTP có thể bị suy đoán. | **Tại KH dòng 134, 175 & NV dòng 220:** Thay `Random` bằng `new java.security.SecureRandom().nextInt(999999)`. | **Đã Fix** |

---

## 3. PHÂN HỆ GIAO DIỆN (UI / UX)

| Mã Lỗi (Mức Độ) | File Sửa / Gây Lỗi | Bắt Đầu Từ Dòng | Ảnh Hưởng Chức Năng Web (Vai Trò) | Nguyên Nhân Cốt Lõi | Cách Sửa (Fix Ra Sao) | Trạng Thái |
|:---|:---|:---:|:---|:---|:---|:---:|
| **BUG-UI-01**<br>*(HIGH)* | `src/main/webapp/views/layout/sidebar_admin.jsp` | **Dòng 11** *(11–33)* | **Toàn bộ giao diện Admin trên mobile/màn nhỏ:** Layout CSS chung bọc mọi màn hình quản trị. | Áp dụng `html, body { overflow: hidden !important; }` cho mọi độ phân giải, làm che khuất nút Lưu và bảng ở dưới trên màn hình nhỏ. | **Từ dòng 11 (11–33):** Giới hạn `overflow: hidden` trong `@media (min-width: 992px)` và bật `overflow-y: auto !important` dưới `991.98px`. | **Đã Fix** |
| **BUG-UI-02**<br>*(MEDIUM)* | `src/main/webapp/views/pos/ban_hang.jsp` | **Dòng 57** *(57–63)* | **Thanh Topbar quầy thu ngân POS (`/pos`):** Điều hướng chuyển sang trang quản trị Admin. | Render tĩnh nút Admin cho cả tài khoản Thu ngân (`maVt == 2`), khi bấm nhầm bị `AdminAuthFilter` đá ra màn hình đăng nhập. | **Từ dòng 57 (57–63):** Bọc nút Admin trong thẻ JSTL `<c:if test="${sessionScope.user.maVt == 1}">`. | **Đã Fix** |
| **BUG-UI-03**<br>*(MEDIUM)* | `src/main/java/controller/portal/PortalCheckoutController.java` | **Dòng 208** *(208–218)* | **Đặt hàng hẹn giờ lấy nước (`/checkout`):** Xử lý mốc giờ khách chọn đến quán lấy nước. | Ghép cứng `LocalDate.now()` với giờ hẹn khiến đơn đặt lúc `23:55` hẹn `00:15` bị tính là giờ quá khứ trong ngày và bị từ chối. | **Từ dòng 208 (208–218):** Nếu `orderTime.isBefore(LocalTime.now().minusMinutes(10))`, tự động cộng `targetDate = targetDate.plusDays(1)`. | **Đã Fix** |
| **BUG-UI-04**<br>*(MEDIUM)* | Toàn bộ `<form method="POST">` JSP | **Các form POST** | **Bảo mật Form trên Portal, POS & Admin:** Các thao tác gửi dữ liệu thay đổi trạng thái (đăng nhập, đặt hàng, CRUD). | Thiếu trường ẩn `csrf_token` và Filter xác thực Anti-CSRF Token theo `HttpSession`. | *Chưa fix (Backlog khuyến nghị):* Bổ sung `CsrfFilter` và hidden input `csrf_token` cho các form POST nhạy cảm. | **Backlog** |
| **BUG-UI-05**<br>*(MEDIUM)* | `trang_chu.jsp`<br>`danh_sach_san_pham.jsp`<br>`chi_tiet_san_pham.jsp` | **45, 73, 109**<br>**111**<br>**24** | **Hiển thị thực đơn & danh mục Portal:** Ảnh đại diện danh mục `DM00001` và sản phẩm bán chạy `SP00001`. | Link ảnh Unsplash cũ hết hạn (404) và các thẻ `<img>` không có thuộc tính `onerror` dự phòng khi CDN lỗi. | **Tại các dòng nêu trên (+ DB `DM00001`, `SP00001`):** Đổi sang URL ảnh ổn định và thêm `onerror="this.onerror=null;this.src='...';"` cho mọi thẻ `<img>`. | **Đã Fix** |

---

## 4. PHÂN HỆ UNIT TEST (JUNIT 5 - TUẦN 2)

| Mã Lỗi (Mức Độ) | File Sửa / Gây Lỗi | Bắt Đầu Từ Dòng | Ảnh Hưởng Chức Năng Web (Vai Trò) | Nguyên Nhân Cốt Lõi | Cách Sửa (Fix Ra Sao) | Trạng Thái |
|:---|:---|:---:|:---|:---|:---|:---:|
| **BUG-TEST-01**<br>*(LOW)* | `src/test/java/com/poly/sof309/controllers/AuthControllerTest.java` | **Dòng 69** *(69–71)* | **Kiểm thử biên form Đăng ký (`TC_AUTH_VAL_02`):** Dữ liệu `@CsvSource` cho ca SĐT rỗng. | Hàm `validateRegisterInput()` thoát sớm (`return false`) khi SĐT rỗng nhưng cột `confirmPassword` vẫn điền `'Pass@1234'` gây hiểu nhầm mục đích test. | **Từ dòng 69 (69–71):** Đổi `confirmPassword` thành `'N/A'` và thêm comment giải thích luồng thoát sớm tại bước SĐT. | **Đã Fix** |
| **BUG-TEST-02**<br>*(LOW)* | `src/test/java/com/poly/sof309/controllers/SampleControllerTest.java` | **Dòng 19 & 39** *(19–22, 39–41)* | **Unit Test mẫu đăng nhập (`TC_AUTH_01`, `TC_AUTH_02`):** Đảm bảo tính nhất quán rule mật khẩu hệ thống. | Hardcode mật khẩu `"123"` (3 ký tự) với `assertTrue`, mâu thuẫn quy tắc tối thiểu 6 ký tự của `AuthControllerTest.validateLoginInput()`. | **Từ dòng 19 & dòng 39:** Đổi `"123"` thành `"123456"` đồng nhất ở cả `testLoginSuccess()` và `authenticate()`. | **Đã Fix** |
