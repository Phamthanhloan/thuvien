# Website quản lý thư viện sách

Java 17, Spring Boot 3 (MVC), Thymeleaf + Bootstrap 5, Spring Security, Spring Data JPA, MySQL 8.

## Chức năng

**Thủ thư:** đăng nhập; quản lý sách và độc giả (thêm/sửa/xóa/tìm kiếm, khóa/mở khóa thẻ); lập phiếu mượn
(tối đa 5 cuốn, hạn 14 ngày, thẻ phải còn hạn và không bị khóa, không được mượn khi còn sách quá hạn);
nhận trả sách (phạt quá hạn 2.000đ/ngày/cuốn, hỏng 50% giá bìa, mất 100% giá bìa); gia hạn; thống kê báo cáo
(mượn/trả theo kỳ, sách quá hạn, top sách mượn nhiều, tiền phạt).

**Độc giả:** đăng nhập; tìm sách theo tên/tác giả/mã; xem sách đang mượn và lịch sử; gia hạn (+7 ngày, 1 lần).

## Chạy với MySQL 8

1. Cài MySQL 8 (database `thuvien` sẽ tự được tạo).
2. Chép file cấu hình mẫu: `Copy-Item env.example.ps1 env.ps1`, rồi sửa `DB_USER`, `DB_PASS` trong `env.ps1`
   cho khớp MySQL của bạn. `env.ps1` chứa mật khẩu nên không được đưa lên GitHub.
3. Nạp biến môi trường: `. .\env.ps1` (có dấu chấm đầu dòng). Nếu báo "running scripts is disabled", chạy trước
   `Set-ExecutionPolicy -Scope Process Bypass` (chỉ có hiệu lực trong cửa sổ hiện tại).
4. `mvn spring-boot:run` rồi mở http://localhost:8080

## Chạy thử không cần MySQL (H2 trong bộ nhớ)

`mvn spring-boot:run "-Dspring-boot.run.profiles=h2"`

## Tài khoản mẫu (tạo ở lần chạy đầu)

| Vai trò | Tài khoản | Mật khẩu |
|---|---|---|
| Thủ thư | thuthu | admin123 |
| Độc giả | DG001 (có phiếu quá hạn), DG002 | 123456 |
| Độc giả | DG003 (thẻ hết hạn), DG004 (thẻ bị khóa) | 123456 |

Độc giả mới do thủ thư thêm sẽ có tài khoản = mã độc giả, mật khẩu mặc định 123456 (nên đổi trong thực tế).

## Kiểm thử

`mvn test` (14 test, chạy trên H2): 12 test nghiệp vụ và phân quyền, 2 test thao tác đồng thời.

## Phần cá nhân thực hiện: Mượn sách và Trả sách

Phạm Thanh Loan - B21DTCN015. Đường dẫn Java tính từ `src/main/java/com/thuvien/`.

| File | Vai trò |
|---|---|
| `controller/MuonTraController.java` | Nhận yêu cầu mượn, trả, gia hạn và chọn trang hiển thị |
| `service/MuonTraService.java` | Toàn bộ quy định mượn, trả, tính phạt, gia hạn |
| `model/PhieuMuon.java`, `model/ChiTietPhieuMuon.java` | Bảng phiếu mượn và chi tiết từng cuốn |
| `model/QuyDinh.java`, `model/TinhTrangSach.java`, `model/TrangThaiPhieu.java` | Hằng số quy định và các trạng thái |
| `repository/PhieuMuonRepository.java`, `repository/ChiTietPhieuMuonRepository.java` | Truy vấn phiếu và chi tiết |
| `src/main/resources/templates/thuthu/muon.html` | Form lập phiếu mượn |
| `src/main/resources/templates/thuthu/phieu-list.html`, `phieu-detail.html` | Danh sách phiếu, nhận trả sách |
| `src/test/java/com/thuvien/MuonTraServiceTest.java`, `MuonTraDongThoiTest.java` | Kiểm thử |
