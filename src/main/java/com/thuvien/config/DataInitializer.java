package com.thuvien.config;

import com.thuvien.model.*;
import com.thuvien.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/** Thêm sẵn ít dữ liệu mẫu để chạy lên là có cái dùng thử. */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final TaiKhoanRepository taiKhoanRepo;
    private final DocGiaRepository docGiaRepo;
    private final SachRepository sachRepo;
    private final NhaXuatBanRepository nxbRepo;
    private final TheLoaiRepository theLoaiRepo;
    private final PhieuMuonRepository phieuRepo;
    private final PasswordEncoder encoder;

    /** Có tài khoản rồi thì thôi, không thêm lại nữa. */
    @Override
    @Transactional
    public void run(String... args) {
        if (taiKhoanRepo.count() > 0) {
            return;
        }
        TaiKhoan tt = taiKhoan("thuthu", "admin123", "Nguyễn Văn Thủ", Role.THU_THU, null);

        NhaXuatBan nxbGd = nxb("NXB Giáo dục Việt Nam", "Hà Nội");
        NhaXuatBan nxbKd = nxb("NXB Kim Đồng", "Hà Nội");
        NhaXuatBan nxbTre = nxb("NXB Trẻ", "TP. Hồ Chí Minh");
        TheLoai gt = theLoai("Giáo trình", "Sách học tập, giáo trình đại học");
        TheLoai vh = theLoai("Văn học", "Tiểu thuyết, truyện ngắn, thơ");
        TheLoai cn = theLoai("Công nghệ thông tin", "Lập trình, cơ sở dữ liệu, mạng");

        sach("S001", "Lập trình Java cơ bản", "Nguyễn Văn A", 2022, 5, 120000L, nxbGd, cn);
        sach("S002", "Cơ sở dữ liệu", "Trần Thị B", 2021, 4, 95000L, nxbGd, gt);
        sach("S003", "Phân tích thiết kế hệ thống thông tin", "Nguyễn Đình Hiển", 2020, 3, 110000L, nxbGd, gt);
        sach("S004", "Spring Boot in Action", "Craig Walls", 2019, 2, 250000L, nxbTre, cn);
        sach("S005", "Dế Mèn phiêu lưu ký", "Tô Hoài", 2018, 6, 45000L, nxbKd, vh);
        sach("S006", "Số đỏ", "Vũ Trọng Phụng", 2017, 3, 60000L, nxbTre, vh);
        sach("S007", "Cấu trúc dữ liệu và giải thuật", "Lê Văn C", 2020, 4, 105000L, nxbGd, gt);
        sach("S008", "Mạng máy tính", "Phạm Văn D", 2021, 3, 98000L, nxbGd, cn);

        DocGia dg1 = docGia("DG001", "Phạm Thanh Loan", LocalDate.now().plusYears(2), TrangThaiDocGia.HOAT_DONG);
        docGia("DG002", "Lê Minh Tuấn", LocalDate.now().plusYears(1), TrangThaiDocGia.HOAT_DONG);
        docGia("DG003", "Hoàng Thị Mai", LocalDate.now().minusDays(30), TrangThaiDocGia.HOAT_DONG);
        docGia("DG004", "Đỗ Quốc Bảo", LocalDate.now().plusYears(1), TrangThaiDocGia.BI_KHOA);

        // Tạo sẵn 1 phiếu quá hạn của DG001 để thử phần trả sách có phạt
        PhieuMuon p = new PhieuMuon();
        p.setDocGia(dg1);
        p.setThuThu(tt);
        p.setNgayMuon(LocalDate.now().minusDays(20));
        p.setHanTra(p.getNgayMuon().plusDays(QuyDinh.SO_NGAY_MUON));
        for (String ma : List.of("S001", "S005")) {
            Sach s = sachRepo.findByMaSach(ma).orElseThrow();
            ChiTietPhieuMuon ct = new ChiTietPhieuMuon();
            ct.setPhieuMuon(p);
            ct.setSach(s);
            p.getChiTiet().add(ct);
            s.setSoLuongCon(s.getSoLuongCon() - 1);
        }
        phieuRepo.save(p);
        p.setMaPM(String.format("PM%05d", p.getId()));
    }

    /** Lưu tài khoản, mật khẩu phải mã hóa trước. */
    private TaiKhoan taiKhoan(String user, String pass, String hoTen, Role role, DocGia dg) {
        TaiKhoan t = new TaiKhoan();
        t.setTaiKhoan(user);
        t.setMatKhau(encoder.encode(pass));
        t.setHoTen(hoTen);
        t.setRole(role);
        t.setDocGia(dg);
        return taiKhoanRepo.save(t);
    }

    /** Thêm nhà xuất bản. */
    private NhaXuatBan nxb(String ten, String diaChi) {
        NhaXuatBan n = new NhaXuatBan();
        n.setTenNXB(ten);
        n.setDiaChi(diaChi);
        return nxbRepo.save(n);
    }

    /** Thêm thể loại. */
    private TheLoai theLoai(String ten, String moTa) {
        TheLoai t = new TheLoai();
        t.setTenTL(ten);
        t.setMoTa(moTa);
        return theLoaiRepo.save(t);
    }

    /** Sách mới nên số còn = tổng số. */
    private void sach(String ma, String ten, String tg, int nam, int sl, long gia, NhaXuatBan nxb, TheLoai tl) {
        Sach s = new Sach();
        s.setMaSach(ma);
        s.setTenSach(ten);
        s.setTacGia(tg);
        s.setNamXB(nam);
        s.setSoLuong(sl);
        s.setSoLuongCon(sl);
        s.setGiaBia(gia);
        s.setNxb(nxb);
        s.setTheLoai(tl);
        sachRepo.save(s);
    }

    /** Thêm độc giả và tạo luôn tài khoản, mật khẩu 123456. */
    private DocGia docGia(String ma, String ten, LocalDate hetHan, TrangThaiDocGia tt) {
        DocGia d = new DocGia();
        d.setMaDG(ma);
        d.setHoTen(ten);
        d.setNgayHetHan(hetHan);
        d.setTrangThai(tt);
        d.setEmail(ma.toLowerCase() + "@thuvien.edu.vn");
        d = docGiaRepo.save(d);
        taiKhoan(ma, "123456", ten, Role.DOC_GIA, d);
        return d;
    }
}
