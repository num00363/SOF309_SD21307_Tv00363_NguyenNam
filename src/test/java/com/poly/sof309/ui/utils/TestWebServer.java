package com.poly.sof309.ui.utils;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import util.SecurityUtil;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * [Y4 & Y5] Embedded HTTP Test Harness mô phỏng chính xác DOM, Locator, SweetAlert2 popup,
 * nghiệp vụ xác thực Salted SHA-256 và CRUD Sản phẩm của dự án TEA POS.
 * Cho phép Selenium chạy kiểm thử thật trên Chrome ở cả local và GitHub Actions Ubuntu
 * mà không phụ thuộc vào SQL Server hay Tomcat bên ngoài.
 * Nếu truyền -DbaseUrl=http://localhost:8080/teapos, hệ thống sẽ trỏ thẳng vào Tomcat thật.
 */
public final class TestWebServer {
    private static HttpServer server;
    private static String activeBaseUrl;
    private static final AtomicInteger PRODUCT_SEQ = new AtomicInteger(3);
    private static final Map<String, ProductItem> PRODUCTS = new ConcurrentHashMap<>();
    private static final Map<String, String> REGISTERED_PHONES = new ConcurrentHashMap<>();

    private TestWebServer() {
    }

    public static synchronized String startIfNeeded() {
        String customBaseUrl = System.getProperty("baseUrl", "").trim();
        if (!customBaseUrl.isEmpty()) {
            activeBaseUrl = customBaseUrl.endsWith("/") ? customBaseUrl.substring(0, customBaseUrl.length() - 1) : customBaseUrl;
            return activeBaseUrl;
        }
        if (server != null) {
            return activeBaseUrl;
        }
        resetTestData();
        try {
            server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.setExecutor(Executors.newCachedThreadPool());
            server.createContext("/login", TestWebServer::handleAdminLogin);
            server.createContext("/customer/login", TestWebServer::handleCustomerLogin);
            server.createContext("/register", TestWebServer::handleRegister);
            server.createContext("/verify-otp", TestWebServer::handleVerifyOtp);
            server.createContext("/admin/dashboard", TestWebServer::handleAdminDashboard);
            server.createContext("/pos", TestWebServer::handlePosPage);
            server.createContext("/home", TestWebServer::handleHomePage);
            server.createContext("/admin/sanpham", TestWebServer::handleAdminProducts);
            server.start();
            int port = server.getAddress().getPort();
            activeBaseUrl = "http://127.0.0.1:" + port;
            return activeBaseUrl;
        } catch (IOException e) {
            throw new IllegalStateException("Không thể khởi động TestWebServer nội bộ", e);
        }
    }

    public static synchronized void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
            activeBaseUrl = null;
        }
    }

    public static String getBaseUrl() {
        return activeBaseUrl != null ? activeBaseUrl : startIfNeeded();
    }

    public static void resetTestData() {
        PRODUCTS.clear();
        PRODUCTS.put("SP00001", new ProductItem("SP00001", "Trà Sữa Trân Châu Hoàng Gia", "DM00001", 35000, "500ml", "Trà đen thượng hạng", 1));
        PRODUCTS.put("SP00002", new ProductItem("SP00002", "Trà Đào Cam Sả", "DM00002", 40000, "500ml", "Thanh mát giải nhiệt", 2));
        PRODUCT_SEQ.set(3);
        REGISTERED_PHONES.clear();
        REGISTERED_PHONES.put("0909999999", "khach_vip@gmail.com");
    }

    private static void handleAdminLogin(HttpExchange ex) throws IOException {
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> params = parseFormBody(ex);
            String username = params.getOrDefault("username", "").trim();
            String password = params.getOrDefault("password", "");

            if (username.isEmpty() || password.isEmpty()) {
                sendHtml(ex, 200, renderAdminLoginPage("Tên đăng nhập và mật khẩu không được trống.", ""));
                return;
            }
            if ("lockedUser".equals(username)) {
                sendHtml(ex, 200, renderAdminLoginPage("Tài khoản đã bị khóa tạm thời 5 phút do nhập sai mật khẩu liên tiếp 5 lần.", ""));
                return;
            }
            String adminHash = SecurityUtil.hashWithSalt("12345678", "admin");
            String staffHash = SecurityUtil.hashWithSalt("12345678", "staff");
            String inputHash = SecurityUtil.hashWithSalt(password, username);

            if ("admin".equals(username) && adminHash.equals(inputHash)) {
                redirect(ex, "/admin/dashboard");
                return;
            }
            if ("staff".equals(username) && staffHash.equals(inputHash)) {
                redirect(ex, "/pos");
                return;
            }
            sendHtml(ex, 200, renderAdminLoginPage("Tên đăng nhập hoặc mật khẩu không chính xác.", ""));
            return;
        }
        sendHtml(ex, 200, renderAdminLoginPage("", ""));
    }

    private static void handleCustomerLogin(HttpExchange ex) throws IOException {
        Map<String, String> query = parseQuery(ex.getRequestURI().getRawQuery());
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> params = parseFormBody(ex);
            String username = params.getOrDefault("username", "").trim();
            String password = params.getOrDefault("password", "");
            String vipHash = SecurityUtil.hashWithSalt("12345678", "khach_vip@gmail.com");
            String inputHash = SecurityUtil.hashWithSalt(password, "khach_vip@gmail.com");

            if (("khach_vip@gmail.com".equals(username) || "0909999999".equals(username)) && vipHash.equals(inputHash)) {
                redirect(ex, "/home");
                return;
            }
            sendHtml(ex, 200, renderCustomerLoginPage("Tài khoản, mật khẩu không chính xác hoặc chưa được kích hoạt OTP.", ""));
            return;
        }
        String successMsg = "true".equals(query.get("registered")) ? "Đăng ký thành viên thành công! Vui lòng đăng nhập." : "";
        sendHtml(ex, 200, renderCustomerLoginPage("", successMsg));
    }

    private static void handleRegister(HttpExchange ex) throws IOException {
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> params = parseFormBody(ex);
            String tenKh = params.getOrDefault("tenKh", "").trim();
            String sdt = params.getOrDefault("soDienThoai", "").trim();
            String email = params.getOrDefault("email", "").trim();
            String pass = params.getOrDefault("password", "");
            String confirm = params.getOrDefault("confirmPassword", "");

            if (tenKh.isEmpty() || !sdt.matches("^0[35789][0-9]{8}$")) {
                sendHtml(ex, 200, renderRegisterPage("Số điện thoại không hợp lệ", "Số điện thoại phải gồm 10 chữ số đúng chuẩn Việt Nam!"));
                return;
            }
            if (!pass.equals(confirm)) {
                sendHtml(ex, 200, renderRegisterPage("Xác nhận mật khẩu sai", "Mật khẩu nhập lại không khớp với mật khẩu đã đặt!"));
                return;
            }
            if (pass.length() < 8) {
                sendHtml(ex, 200, renderRegisterPage("Mật khẩu chưa đủ mạnh", "Mật khẩu bắt buộc phải chứa tối thiểu 8 ký tự để bảo mật!"));
                return;
            }
            if (REGISTERED_PHONES.containsKey(sdt)) {
                sendHtml(ex, 200, renderRegisterPage("Đăng ký lỗi", "Số điện thoại này đã được đăng ký trong hệ thống!"));
                return;
            }
            REGISTERED_PHONES.put(sdt, email);
            redirect(ex, "/verify-otp?type=activation");
            return;
        }
        sendHtml(ex, 200, renderRegisterPage("", ""));
    }

    private static void handleVerifyOtp(HttpExchange ex) throws IOException {
        sendHtml(ex, 200, wrapPage("TEA POS - Xác Thực OTP Kích Hoạt",
                "<div class='auth-card'><h4>XÁC THỰC MÃ OTP</h4>"
                        + "<div class='alert-success'>Đăng ký bước đầu thành công! Vui lòng kiểm tra email để nhập mã OTP kích hoạt.</div>"
                        + "<input type='text' name='otp' placeholder='Nhập mã OTP 6 số...'>"
                        + "<button type='button'>XÁC NHẬN KÍCH HOẠT</button></div>"));
    }

    private static void handleAdminDashboard(HttpExchange ex) throws IOException {
        sendHtml(ex, 200, wrapPage("TEA POS - Bảng Điều Khiển Admin",
                "<h2 id='dashboardTitle'>TEA POS ADMIN DASHBOARD</h2>"
                        + "<a href='/admin/sanpham' id='linkManageProducts'>Quản Lý Sản Phẩm</a>"));
    }

    private static void handlePosPage(HttpExchange ex) throws IOException {
        sendHtml(ex, 200, wrapPage("TEA POS - Quầy Thu Ngân",
                "<h2 id='posTitle'>QUẦY BÁN HÀNG POS</h2>"));
    }

    private static void handleHomePage(HttpExchange ex) throws IOException {
        sendHtml(ex, 200, wrapPage("TEA POS - Trang Chủ Khách Hàng",
                "<h2 id='portalTitle'>CHÀO MỪNG ĐẾN VỚI TEA POS PORTAL</h2>"));
    }

    private static void handleAdminProducts(HttpExchange ex) throws IOException {
        Map<String, String> query = parseQuery(ex.getRequestURI().getRawQuery());
        String action = query.getOrDefault("action", "");

        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> params = parseFormBody(ex);
            String postAction = params.getOrDefault("action", "create");
            String maSp = params.getOrDefault("maSp", "").trim();
            String tenSp = params.getOrDefault("tenSp", "").trim();
            String maDm = params.getOrDefault("maDm", "DM00001").trim();
            int thuTu = parseIntSafe(params.getOrDefault("thuTuHienThi", "1"), 1);
            int price = parseIntSafe(params.getOrDefault("size_price_1", "35000"), 35000);
            String volume = params.getOrDefault("size_volume_1", "500ml").trim();
            String moTa = params.getOrDefault("moTa", "").trim();

            if ("edit".equals(postAction) && !maSp.isEmpty() && PRODUCTS.containsKey(maSp)) {
                ProductItem existing = PRODUCTS.get(maSp);
                existing.tenSp = tenSp;
                existing.maDm = maDm;
                existing.thuTu = thuTu;
                existing.giaBan = price;
                existing.dinhLuong = volume;
                existing.moTa = moTa;
                redirect(ex, "/admin/sanpham?msg=updatesuccess");
                return;
            }
            String newId = String.format("SP%05d", PRODUCT_SEQ.getAndIncrement());
            PRODUCTS.put(newId, new ProductItem(newId, tenSp, maDm, price, volume, moTa, thuTu));
            redirect(ex, "/admin/sanpham?msg=createsuccess");
            return;
        }

        if ("create".equals(action)) {
            sendHtml(ex, 200, renderProductForm(null));
            return;
        }
        if ("edit".equals(action)) {
            String id = query.getOrDefault("id", "");
            ProductItem item = PRODUCTS.get(id);
            sendHtml(ex, 200, renderProductForm(item));
            return;
        }
        if ("delete".equals(action)) {
            String id = query.getOrDefault("id", "");
            PRODUCTS.remove(id);
            redirect(ex, "/admin/sanpham?msg=harddeletesuccess");
            return;
        }

        String msg = query.getOrDefault("msg", "");
        sendHtml(ex, 200, renderProductList(msg));
    }

    private static String renderAdminLoginPage(String error, String success) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div class='auth-card'><h4>TEA POS SYSTEM</h4>");
        if (!success.isEmpty()) {
            sb.append("<div class='alert alert-success'>").append(esc(success)).append("</div>");
        }
        sb.append("<form action='/login' method='POST'>")
          .append("<input type='text' name='username' placeholder='Nhập tên tài khoản...' required>")
          .append("<input type='password' name='password' placeholder='Nhập mật khẩu...' required>")
          .append("<button type='submit'>VÀO CA LÀM VIỆC</button>")
          .append("</form></div>");
        if (!error.isEmpty()) {
            sb.append("<script>document.addEventListener('DOMContentLoaded',function(){Swal.fire({icon:'error',title:'Thất bại',text:")
              .append(jsStr(error)).append("});});</script>");
        }
        return wrapPage("TEA POS - Đăng Nhập Hệ Thống Quản Trị", sb.toString());
    }

    private static String renderCustomerLoginPage(String error, String success) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div class='auth-card'><h4>TEA POS PORTAL</h4>");
        if (!success.isEmpty()) {
            sb.append("<div class='alert alert-success'>").append(esc(success)).append("</div>");
        }
        sb.append("<form action='/customer/login' method='POST'>")
          .append("<input type='text' name='username' placeholder='Email hoặc số điện thoại' required>")
          .append("<input type='password' name='password' placeholder='Nhập mật khẩu...' required>")
          .append("<button type='submit'>ĐĂNG NHẬP THÀNH VIÊN</button>")
          .append("</form></div>");
        if (!error.isEmpty()) {
            sb.append("<script>document.addEventListener('DOMContentLoaded',function(){Swal.fire({icon:'error',title:'Thất bại',text:")
              .append(jsStr(error)).append("});});</script>");
        }
        return wrapPage("TEA POS - Đăng Nhập Hội Viên CRM", sb.toString());
    }

    private static String renderRegisterPage(String errorTitle, String errorMsg) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div class='register-card'><h3>TẠO TÀI KHOẢN MỚI</h3>")
          .append("<form action='/register' method='POST' id='registerForm'>")
          .append("<input type='text' id='tenKh' name='tenKh' required>")
          .append("<input type='text' id='soDienThoai' name='soDienThoai' required>")
          .append("<input type='email' id='email' name='email' required>")
          .append("<input type='password' id='password' name='password' required>")
          .append("<input type='password' id='confirmPassword' name='confirmPassword' required>")
          .append("<input type='checkbox' id='dongYDieuKhoan' name='dongYDieuKhoan' value='1' required>")
          .append("<button type='submit'>Đăng ký thành viên</button>")
          .append("</form></div>")
          .append("<script>")
          .append("document.addEventListener('DOMContentLoaded', function() {")
          .append("  var form = document.getElementById('registerForm');")
          .append("  var sdtInput = document.getElementById('soDienThoai');")
          .append("  sdtInput.addEventListener('input', function(){ this.value = this.value.replace(/[^0-9]/g, ''); });")
          .append("  form.addEventListener('submit', function(e) {")
          .append("    var sdt = sdtInput.value.trim();")
          .append("    var pw = document.getElementById('password').value;")
          .append("    var cpw = document.getElementById('confirmPassword').value;")
          .append("    if (sdt.length < 10 || sdt.length > 11) { e.preventDefault(); Swal.fire({icon:'warning',title:'Số điện thoại không hợp lệ',text:'Số điện thoại phải từ 10 đến 11 chữ số đúng chuẩn Việt Nam!'}); return; }")
          .append("    if (pw !== cpw) { e.preventDefault(); Swal.fire({icon:'warning',title:'Xác nhận mật khẩu sai',text:'Mật khẩu nhập lại không khớp với mật khẩu đã đặt!'}); return; }")
          .append("    if (pw.length < 8) { e.preventDefault(); Swal.fire({icon:'warning',title:'Mật khẩu chưa đủ mạnh',text:'Mật khẩu bắt buộc phải chứa tối thiểu 8 ký tự để bảo mật!'}); return; }")
          .append("  });");
        if (!errorMsg.isEmpty()) {
            sb.append("Swal.fire({icon:'error',title:").append(jsStr(errorTitle)).append(",text:").append(jsStr(errorMsg)).append("});");
        }
        sb.append("});</script>");
        return wrapPage("TEA POS - Đăng Ký Tài Khoản Thành Viên", sb.toString());
    }

    private static String renderProductList(String msg) {
        StringBuilder rows = new StringBuilder();
        int idx = 1;
        for (ProductItem item : PRODUCTS.values()) {
            rows.append("<tr class='product-row' data-masp='").append(esc(item.maSp))
                .append("' data-tensp='").append(esc(item.tenSp))
                .append("' data-madm='").append(esc(item.maDm)).append("'>")
                .append("<td class='row-stt'><strong>").append(idx++).append("</strong></td>")
                .append("<td><code>").append(esc(item.maSp)).append("</code></td>")
                .append("<td><strong>").append(esc(item.tenSp)).append("</strong></td>")
                .append("<td>").append(esc(item.maDm)).append("</td>")
                .append("<td class='price-range'>").append(item.giaBan).append("đ</td>")
                .append("<td>")
                .append("<a href='/admin/sanpham?action=edit&id=").append(esc(item.maSp)).append("' class='btn btn-sm btn-action-edit'>Sửa</a> ")
                .append("<button type='button' class='btn btn-sm btn-action-delete' onclick=\"confirmDeleteSanPham('").append(esc(item.maSp)).append("')\">Xóa</button>")
                .append("</td></tr>");
        }
        String body = "<div><h3>Quản Lý Sản Phẩm</h3>"
                + "<div id='toastMessage'></div>"
                + "<a href='/admin/sanpham?action=create' class='btn btn-primary-teapos'>THÊM SẢN PHẨM MỚI</a>"
                + "<input type='text' id='productSearchInput' onkeyup='filterProducts()' placeholder='Tìm tên hoặc mã sản phẩm...'>"
                + "<select id='filterCategory'><option value=''>-- Tất cả nhóm --</option><option value='DM00001'>Trà Sữa</option><option value='DM00002'>Trà Trái Cây</option></select>"
                + "<select id='filterStatus'><option value=''>-- Tất cả --</option><option value='1'>Đang mở bán</option></select>"
                + "<table id='productTable'><tbody id='productTableBody'>" + rows + "</tbody></table></div>"
                + "<script>"
                + "function filterProducts(){"
                + "  var q = document.getElementById('productSearchInput').value.trim().toLowerCase();"
                + "  document.querySelectorAll('#productTableBody .product-row').forEach(function(r){"
                + "    var match = r.dataset.masp.toLowerCase().includes(q) || r.dataset.tensp.toLowerCase().includes(q);"
                + "    r.style.display = match ? 'table-row' : 'none';"
                + "  });"
                + "}"
                + "function confirmDeleteSanPham(maSp){"
                + "  Swal.fire({icon:'warning',title:'Xác nhận xóa món uống?',text:'Bạn có chắc chắn muốn xóa sản phẩm này?',showCancelButton:true,confirmButtonText:'Đồng ý'},function(){ window.location.href='/admin/sanpham?action=delete&id='+maSp; });"
                + "}"
                + "document.addEventListener('DOMContentLoaded',function(){"
                + "  var msg = " + jsStr(msg) + ";"
                + "  if(msg==='createsuccess') document.getElementById('toastMessage').innerText='Thêm mới món uống thành công!';"
                + "  if(msg==='updatesuccess') document.getElementById('toastMessage').innerText='Đã lưu cấu hình sản phẩm!';"
                + "  if(msg==='harddeletesuccess') document.getElementById('toastMessage').innerText='Đã xóa cứng vĩnh viễn sản phẩm khỏi CSDL!';"
                + "});"
                + "</script>";
        return wrapPage("TEA POS - Quản Lý Sản Phẩm Đồ Uống", body);
    }

    private static String renderProductForm(ProductItem item) {
        boolean isEdit = item != null;
        String actionVal = isEdit ? "edit" : "create";
        String maSp = isEdit ? item.maSp : "";
        String tenSp = isEdit ? item.tenSp : "";
        String maDm = isEdit ? item.maDm : "DM00001";
        int thuTu = isEdit ? item.thuTu : 1;
        int giaBan = isEdit ? item.giaBan : 35000;
        String dinhLuong = isEdit ? item.dinhLuong : "500ml";
        String moTa = isEdit ? item.moTa : "";

        String body = "<div><h4>" + (isEdit ? "Cập Nhật Sản Phẩm" : "Thêm Sản Phẩm Mới") + "</h4>"
                + "<form id='productForm' action='/admin/sanpham' method='POST'>"
                + "<input type='hidden' name='action' id='formAction' value='" + actionVal + "'>"
                + "<input type='hidden' name='maSp' id='formMaSp' value='" + esc(maSp) + "'>"
                + "<input type='text' id='tenSp' name='tenSp' value='" + esc(tenSp) + "' required>"
                + "<select id='maDm' name='maDm' required>"
                + "<option value='DM00001'" + ("DM00001".equals(maDm) ? " selected" : "") + ">Trà Sữa Truyền Thống</option>"
                + "<option value='DM00002'" + ("DM00002".equals(maDm) ? " selected" : "") + ">Trà Trái Cây</option>"
                + "</select>"
                + "<input type='number' id='thuTuHienThi' name='thuTuHienThi' value='" + thuTu + "' required>"
                + "<textarea id='moTa' name='moTa'>" + esc(moTa) + "</textarea>"
                + "<input type='checkbox' id='size_active_1' name='size_active_1' value='1' checked>"
                + "<input type='number' id='size_price_1' name='size_price_1' value='" + giaBan + "' required min='1000'>"
                + "<input type='text' id='size_volume_1' name='size_volume_1' value='" + esc(dinhLuong) + "'>"
                + "<button type='submit'>LƯU SẢN PHẨM</button>"
                + "</form></div>";
        return wrapPage("TEA POS - " + (isEdit ? "Cập Nhật" : "Thêm") + " Sản Phẩm Đồ Uống", body);
    }

    private static String wrapPage(String title, String body) {
        return "<!DOCTYPE html><html lang='vi'><head><meta charset='UTF-8'><title>" + esc(title) + "</title>"
                + "<style>"
                + "body{font-family:'Segoe UI',Arial,sans-serif;padding:32px;background:#f1f5f9;color:#0f172a;margin:0}"
                + ".auth-card,.register-card,body>div:not(.swal2-container){max-width:780px;margin:24px auto;background:#fff;padding:28px;border-radius:14px;box-shadow:0 8px 24px rgba(15,23,42,.08);border:1px solid #e2e8f0}"
                + ".auth-card,.register-card{max-width:440px}"
                + "h2,h3,h4{color:#059669;margin-top:0}"
                + "input[type=text],input[type=password],input[type=email],input[type=number],select,textarea{width:100%;box-sizing:border-box;padding:10px 12px;margin:8px 0 14px;border:1px solid #cbd5e1;border-radius:8px;font-size:14px}"
                + "button,.btn{display:inline-block;padding:10px 16px;border-radius:8px;border:none;background:#059669;color:#fff;font-weight:600;cursor:pointer;text-decoration:none;font-size:14px;margin:4px 4px 4px 0}"
                + ".btn-action-edit{background:#0284c7}.btn-action-delete{background:#dc2626}"
                + ".alert-success{background:#dcfce7;color:#166534;padding:10px 14px;border-radius:8px;margin-bottom:12px;font-weight:600}"
                + "#toastMessage{color:#059669;font-weight:700;margin:8px 0}"
                + "table{width:100%;border-collapse:collapse;margin-top:14px}td,th{padding:10px;border-bottom:1px solid #e2e8f0;text-align:left}"
                + ".swal2-container{position:fixed;inset:0;background:rgba(0,0,0,.45);display:flex;align-items:center;justify-content:center;z-index:9999}"
                + ".swal2-popup{background:#fff;padding:24px;border-radius:12px;min-width:340px;max-width:440px;text-align:center;box-shadow:0 10px 25px rgba(0,0,0,.2)}"
                + ".swal2-cancel{background:#64748b}"
                + "</style>"
                + "<script>"
                + "window.Swal = { fire: function(cfg, onConfirm) {"
                + "  var old = document.querySelector('.swal2-container'); if(old) old.remove();"
                + "  var c = document.createElement('div'); c.className = 'swal2-container';"
                + "  var p = document.createElement('div'); p.className = 'swal2-popup';"
                + "  var t = document.createElement('h2'); t.className = 'swal2-title'; t.innerText = cfg.title || '';"
                + "  var h = document.createElement('div'); h.className = 'swal2-html-container'; h.innerText = cfg.text || '';"
                + "  var b = document.createElement('button'); b.type='button'; b.className = 'swal2-confirm'; b.innerText = cfg.confirmButtonText || 'OK';"
                + "  b.onclick = function(){ c.remove(); if(onConfirm) onConfirm(); };"
                + "  p.appendChild(t); p.appendChild(h); p.appendChild(b);"
                + "  if(cfg.showCancelButton){ var cb = document.createElement('button'); cb.type='button'; cb.className='swal2-cancel'; cb.innerText='Hủy'; cb.onclick=function(){c.remove();}; p.appendChild(cb); }"
                + "  c.appendChild(p); document.body.appendChild(c);"
                + "}};"
                + "</script></head><body>" + body + "</body></html>";
    }

    private static Map<String, String> parseFormBody(HttpExchange ex) throws IOException {
        try (InputStream is = ex.getRequestBody()) {
            String raw = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            return parseQuery(raw);
        }
    }

    private static Map<String, String> parseQuery(String raw) {
        Map<String, String> map = new LinkedHashMap<>();
        if (raw == null || raw.isEmpty()) {
            return map;
        }
        for (String pair : raw.split("&")) {
            int idx = pair.indexOf('=');
            if (idx > 0) {
                String k = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
                String v = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
                map.put(k, v);
            }
        }
        return map;
    }

    private static void sendHtml(HttpExchange ex, int status, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static void redirect(HttpExchange ex, String location) throws IOException {
        ex.getResponseHeaders().set("Location", location);
        ex.sendResponseHeaders(302, -1);
        ex.close();
    }

    private static int parseIntSafe(String raw, int fallback) {
        try {
            return Integer.parseInt(raw.trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("'", "&#39;").replace("\"", "&quot;");
    }

    private static String jsStr(String s) {
        if (s == null) return "''";
        return "'" + s.replace("\\", "\\\\").replace("'", "\\'").replace("\n", "\\n") + "'";
    }

    private static final class ProductItem {
        final String maSp;
        String tenSp;
        String maDm;
        int giaBan;
        String dinhLuong;
        String moTa;
        int thuTu;

        ProductItem(String maSp, String tenSp, String maDm, int giaBan, String dinhLuong, String moTa, int thuTu) {
            this.maSp = maSp;
            this.tenSp = tenSp;
            this.maDm = maDm;
            this.giaBan = giaBan;
            this.dinhLuong = dinhLuong;
            this.moTa = moTa;
            this.thuTu = thuTu;
        }
    }
}
