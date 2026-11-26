# BÁO CÁO CHI TIẾT CÁC LỖI ĐÃ KHẮC PHỤC (FIXED BUGS REPORT)
**Dự án:** TEA POS - Hệ Thống Quản Lý & Bán Hàng Trà Sữa / Cà Phê  
**Sinh viên:** Nguyễn Nam | **MSSV:** TV00363 | **Lớp:** SD21307  
**Trạng thái tổng thể:** **17/17 Lỗi đã được vá & kiểm chứng thành công** *(2 hạng mục Backlog kiến trúc xem tại [BUG_REPORT.md](./BUG_REPORT.md))*

---

## 1. BẢNG CÁC LỖI SQL & CƠ SỞ DỮ LIỆU ĐÃ SỬA

| Mã Lỗi | File Đã Sửa | Bắt Đầu Từ Dòng | Ảnh Hưởng Chức Năng Web | Nguyên Nhân Gây Lỗi | Đã Sửa Ra Sao | Kiểm Chứng |
|:---|:---|:---:|:---|:---|:---|:---:|
| **BUG-SQL-01** | `src/main/resources/application.properties` | **Dòng 2** | **Toàn bộ web (Kết nối CSDL):** `DBConnect` không tạo được HikariCP pool khi khởi động Tomcat. | Chuỗi `db.url` khai báo `databaseName=QuanLyQuanCafehetcuu1` dư ký tự `1` so với `CSDL.sql`. | **Dòng 2:** Đổi `databaseName=QuanLyQuanCafehetcuu1` → `databaseName=QuanLyQuanCafehetcuu` khớp 100% `CSDL.sql`. | HikariCP kết nối thành công |
| **BUG-SQL-02** | `CSDL.sql` | **Dòng 618** *(618, 622, 629)* | **Đăng nhập Admin, POS & Khách VIP:** Không đăng nhập được bất kỳ tài khoản mẫu nào sau khi chạy SQL. | Seed data dùng SHA-256 thuần thiếu muối `[$tea_pos_salt_key$]` như `SecurityUtil.hashWithSalt()`. | **Dòng 618, 622, 629:** Cập nhật đúng 3 chuỗi băm Salted SHA-256 của `'12345678'` cho `admin`, `staff`, `khach_vip@gmail.com`. | Đăng nhập 3 role thành công |
| **BUG-SQL-03** | `CSDL.sql` | **Dòng 320** *(320, 339, 369, 390, 410, 431)* | **Thêm mới DM, SP, Voucher, NV, KH, Topping:** Bị trùng khóa chính PK khi dữ liệu vượt `99.999` dòng. | Biểu thức `RIGHT('00000' + CAST(...), 5)` cắt mất chữ số đầu khi sequence `>= 100000` thành `'00000'`. | **Dòng 320, 339, 369, 390, 410, 431:** Đổi sang `CASE WHEN @val <= 99999 THEN RIGHT(...) ELSE CAST(@val AS VARCHAR(10)) END`. | Sinh mã `>= 100000` không trùng |
| **BUG-SQL-04** | `src/main/java/controller/admin/SanPhamController.java` | **Dòng 208** *(208–226)* | **Xóa sản phẩm Admin (`/admin/sanpham`):** Xóa cứng món chưa có hóa đơn bị báo lỗi `deletefailed` nếu đang nằm trong giỏ khách. | `performDelete()` chỉ xóa `SAN_PHAM_KICH_CO` & `SAN_PHAM`, thiếu xóa `CHI_TIET_TOPPING_GIO_HANG` và `CHI_TIET_GIO_HANG`. | **Dòng 208–226:** Thêm `deleteCartTopSql` & `deleteCartSql` vào cùng Transaction `setAutoCommit(false)` trước khi xóa size & SP. | Biên dịch & xóa liên đới chuẩn |

---

## 2. BẢNG CÁC LỖI BACKEND & BẢO MẬT ĐÃ SỬA

| Mã Lỗi | File Đã Sửa | Bắt Đầu Từ Dòng | Ảnh Hưởng Chức Năng Web | Nguyên Nhân Gây Lỗi | Đã Sửa Ra Sao | Kiểm Chứng |
|:---|:---|:---:|:---|:---|:---|:---:|
| **BUG-CODE-01** | `src/main/java/service/impl/DonHangServiceImpl.java` | **Dòng 98 & 145** *(98–113, 145–152)* | **Đặt hàng & Thanh toán VietQR (`/checkout`, `/pos`):** Khách thanh toán QR bị mất đơn khi reload Tomcat hoặc mở `/profile/orders`. | Nhánh `maPt == 2` chỉ nạp vào RAM `PaymentStore.pendingOrders` mà không gọi `donHangRepository.add()`. | **Dòng 98–113 (`checkoutPOS`) & 145–152 (`placeOrderOnline`):** Luôn gọi `donHangRepository.add(donHang)` lưu DB trước khi đưa vào cache. | Đơn QR lưu DB ngay lập tức |
| **BUG-CODE-02** | `src/main/java/controller/pos/BanHangPOSController.java` | **Dòng 427** *(427–480)* | **Chốt hóa đơn quầy thu ngân POS (`/pos`):** Chống sửa input DOM/HTTP để thanh toán hóa đơn `0đ` (Price Tampering). | Lấy trực tiếp `tongTienHang`, `tienGiamGia`, `tongPhaiTra` từ HTTP request client gửi lên. | **Dòng 427–480:** Tính lại toàn bộ giá size, topping từ DB (`sanPhamService`, `toppingService`), tính lại voucher & điểm CRM tại server. | Test `CartControllerTest` PASS |
| **BUG-CODE-03** | `src/main/java/controller/ImageServlet.java` | **Dòng 49** *(49–74)* | **Truy xuất ảnh sản phẩm (`/assets/images/*`):** Ngăn tấn công Path Traversal đọc trộm file cấu hình/OS trên server. | Ghép thẳng `pathInfo` vào `new File(uploadDir, pathInfo)` không chặn chuỗi `../`. | **Dòng 49–74:** Chuẩn hóa đường dẫn bằng `.getCanonicalFile()`, kiểm tra `startsWith(baseDir.getPath())`, trả `403` nếu vượt phạm vi. | Chặn `../` trả `403 Forbidden` |
| **BUG-CODE-04** | `src/main/resources/application.properties` | **Dòng 7 & 14** *(7–14)* | **Webhook thanh toán SePay (`/api/sepay-webhook`) & Email SMTP:** Chống giả mạo tín hiệu chuyển khoản để duyệt đơn miễn phí. | Bật cờ `sepay.bypass=true` làm `SePayWebhookController` bỏ qua kiểm tra Token xác thực. | **Dòng 14 (và 7–12):** Khóa chết `sepay.bypass=false` và chuyển secret sang placeholder biến môi trường `${...}`. | Webhook yêu cầu Token hợp lệ |
| **BUG-CODE-05** | `src/main/java/service/impl/DonHangServiceImpl.java` | **Dòng 114 & 153** *(114–123, 153–162)* | **Ví điểm CRM & Kho Voucher:** Tránh mất oan điểm thưởng của khách hoặc lượt voucher khi lưu đơn DB thất bại. | Trừ điểm & giảm voucher trước khi lưu `DON_HANG` nhưng không hoàn trả nếu `add()` trả về `false`. | **Dòng 114–123 (`checkoutPOS`) & 153–162 (`placeOrderOnline`):** Bổ sung khối `else` hoàn lại điểm tích lũy & cộng lại lượt voucher. | Hoàn tác đủ điểm & voucher |
| **BUG-CODE-07** | `src/main/java/util/UploadUtil.java` | **Dòng 60** *(60–65)* | **Upload ảnh món mới Admin:** Ngăn tải lên tệp `.html`/`.jsp` chứa mã độc lên máy chủ. | Không đối chiếu phần mở rộng file với danh sách định dạng ảnh an toàn. | **Dòng 60–65:** Áp dụng whitelist `.jpg`, `.jpeg`, `.png`, `.webp`, `.gif`; trả `null` và cảnh báo nếu sai định dạng. | Từ chối file khác định dạng ảnh |
| **BUG-CODE-08** | `KhachHangServiceImpl.java`<br>`NhanVienServiceImpl.java` | **KH: 134, 175**<br>**NV: 220** | **Gửi mã OTP đăng ký & Quên mật khẩu:** Chống dự đoán mã xác thực 6 chữ số. | Dùng `java.util.Random` có chu kỳ giả ngẫu nhiên yếu về mật mã học. | **KH dòng 134, 175 & NV dòng 220:** Đổi sang `new java.security.SecureRandom().nextInt(999999)`. | Sinh OTP bằng `SecureRandom` |

---

## 3. BẢNG CÁC LỖI GIAO DIỆN (UI / UX) ĐÃ SỬA

| Mã Lỗi | File Đã Sửa | Bắt Đầu Từ Dòng | Ảnh Hưởng Chức Năng Web | Nguyên Nhân Gây Lỗi | Đã Sửa Ra Sao | Kiểm Chứng |
|:---|:---|:---:|:---|:---|:---|:---:|
| **BUG-UI-01** | `src/main/webapp/views/layout/sidebar_admin.jsp` | **Dòng 11** *(11–33)* | **Trang quản trị Admin trên mobile/laptop nhỏ:** Không cuộn xuống được để bấm nút Lưu hoặc xem bảng dữ liệu. | Đặt `html, body { overflow: hidden !important; }` chung cho mọi độ phân giải màn hình. | **Dòng 11–33:** Đưa `overflow: hidden` vào `@media (min-width: 992px)` và bật `overflow-y: auto !important` cho `@media (max-width: 991.98px)`. | Cuộn mượt trên mobile/tablet |
| **BUG-UI-02** | `src/main/webapp/views/pos/ban_hang.jsp` | **Dòng 57** *(57–63)* | **Thanh điều hướng quầy thu ngân POS (`/pos`):** Thu ngân bấm nhầm nút Admin bị đá ra trang login, mất phiên làm việc. | Hiển thị cứng nút `/admin/dashboard` không kiểm tra quyền `maVt == 1`. | **Dòng 57–63:** Bọc nút Admin trong thẻ `<c:if test="${sessionScope.user.maVt == 1}">`. | Thu ngân không thấy nút Admin |
| **BUG-UI-03** | `src/main/java/controller/portal/PortalCheckoutController.java` | **Dòng 208** *(208–218)* | **Hẹn giờ lấy nước Portal (`/checkout`):** Khách đặt lúc `23:55` hẹn `00:15` sáng hôm sau bị báo lỗi thời gian không hợp lệ. | Ghép cứng `LocalDate.now()` với giờ hẹn khiến `00:15` trở thành mốc quá khứ trong ngày. | **Dòng 208–218:** Nếu `orderTime.isBefore(LocalTime.now().minusMinutes(10))`, tự động cộng thêm 1 ngày (`targetDate.plusDays(1)`). | Đặt đơn qua nửa đêm thành công |
| **BUG-UI-05** | `trang_chu.jsp`<br>`danh_sach_san_pham.jsp`<br>`chi_tiet_san_pham.jsp` | **45, 73, 109**<br>**111**<br>**24** | **Trang chủ, Menu & Chi tiết món Portal:** Hiển thị ảnh danh mục `DM00001` và sản phẩm `SP00001` không bị icon ảnh vỡ. | Link Unsplash cũ (`photo-1558857563...`) hết hạn 404 và thẻ `<img>` thiếu xử lý `onerror`. | **Tại các dòng nêu trên (+ DB `DM00001`, `SP00001`):** Cập nhật URL ảnh mới ổn định và thêm `onerror="this.onerror=null;this.src='...';"` cho mọi thẻ `<img>`. | Ảnh hiển thị đầy đủ, có fallback |

---

## 4. BẢNG CÁC LỖI UNIT TEST (TUẦN 2) ĐÃ SỬA

| Mã Lỗi | File Đã Sửa | Bắt Đầu Từ Dòng | Ảnh Hưởng Chức Năng Web / Test | Nguyên Nhân Gây Lỗi | Đã Sửa Ra Sao | Kiểm Chứng |
|:---|:---|:---:|:---|:---|:---|:---:|
| **BUG-TEST-01** | `src/test/java/com/poly/sof309/controllers/AuthControllerTest.java` | **Dòng 69** *(69–71)* | **Unit Test validation Đăng ký (`TC_AUTH_VAL_02`):** Tránh đọc nhầm luồng kiểm tra `confirmPassword`. | Ở dòng SĐT rỗng `''`, hàm thoát sớm `return false` ngay tại bước kiểm tra SĐT nhưng vẫn đặt `confirmPassword = 'Pass@1234'`. | **Dòng 69–71:** Đổi `'Pass@1234'` sang `'N/A'` và thêm comment giải thích luồng thoát sớm. | `AuthControllerTest` 26/26 PASS |
| **BUG-TEST-02** | `src/test/java/com/poly/sof309/controllers/SampleControllerTest.java` | **Dòng 19 & 39** *(19–22, 39–41)* | **Unit Test mẫu Đăng nhập (`TC_AUTH_01`):** Đồng nhất quy tắc độ dài mật khẩu tối thiểu 6 ký tự trên toàn bộ test. | Hardcode `"123"` (3 ký tự) với `assertTrue`, mâu thuẫn quy tắc `>= 6` ký tự ở `AuthControllerTest`. | **Dòng 19–22 & 39–41:** Đổi mật khẩu `"123"` → `"123456"` trong cả `testLoginSuccess()` và `authenticate()`. | `SampleControllerTest` 2/2 PASS |
