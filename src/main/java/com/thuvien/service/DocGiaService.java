package com.thuvien.service;

import com.thuvien.model.DocGia;
import com.thuvien.model.Role;
import com.thuvien.model.TaiKhoan;
import com.thuvien.model.TrangThaiDocGia;
import com.thuvien.repository.DocGiaRepository;
import com.thuvien.repository.PhieuMuonRepository;
import com.thuvien.repository.TaiKhoanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Xử lý phần quản lý độc giả. */
@Service
@RequiredArgsConstructor
public class DocGiaService {
    /** Mật khẩu ban đầu của độc giả mới. */
    public static final String MAT_KHAU_MAC_DINH = "123456";

    private final DocGiaRepository docGiaRepo;
    private final TaiKhoanRepository taiKhoanRepo;
    private final PhieuMuonRepository phieuRepo;
    private final PasswordEncoder encoder;

    /** Tìm theo mã, tên hoặc SĐT. */
    public List<DocGia> tim(String q) {
        return docGiaRepo.tim(q == null ? "" : q.trim());
    }

    /** Lấy 1 độc giả theo id. */
    public DocGia layTheoId(Long id) {
        return docGiaRepo.findById(id).orElseThrow(() -> new NghiepVuException("Không tìm thấy độc giả"));
    }

    /** Lưu độc giả. Chưa có id là thêm mới, lúc đó tạo luôn tài khoản với tên đăng nhập là mã độc giả. */
    @Transactional
    public void luu(DocGia form) {
        if (form.getId() == null) {
            String ma = form.getMaDG().trim();
            if (docGiaRepo.findByMaDG(ma).isPresent() || taiKhoanRepo.findByTaiKhoan(ma).isPresent()) {
                throw new NghiepVuException("Mã độc giả " + ma + " đã tồn tại");
            }
            form.setMaDG(ma);
            DocGia dg = docGiaRepo.save(form);
            TaiKhoan tk = new TaiKhoan();
            tk.setTaiKhoan(ma);
            tk.setMatKhau(encoder.encode(MAT_KHAU_MAC_DINH));
            tk.setHoTen(dg.getHoTen());
            tk.setRole(Role.DOC_GIA);
            tk.setDocGia(dg);
            taiKhoanRepo.save(tk);
        } else {
            DocGia dg = layTheoId(form.getId());
            dg.setHoTen(form.getHoTen());
            dg.setNgaySinh(form.getNgaySinh());
            dg.setDiaChi(form.getDiaChi());
            dg.setSdt(form.getSdt());
            dg.setEmail(form.getEmail());
            dg.setNgayHetHan(form.getNgayHetHan());
            dg.setTrangThai(form.getTrangThai());
            docGiaRepo.save(dg);
            taiKhoanRepo.findByDocGiaId(dg.getId()).ifPresent(tk -> tk.setHoTen(dg.getHoTen()));
        }
    }

    /** Đang khóa thì mở, đang mở thì khóa. */
    @Transactional
    public void doiTrangThaiKhoa(Long id) {
        DocGia dg = layTheoId(id);
        dg.setTrangThai(dg.getTrangThai() == TrangThaiDocGia.BI_KHOA
                ? TrangThaiDocGia.HOAT_DONG : TrangThaiDocGia.BI_KHOA);
    }

    /** Độc giả từng mượn sách rồi thì không cho xóa, chỉ nên khóa thẻ. */
    @Transactional
    public void xoa(Long id) {
        if (phieuRepo.existsByDocGiaId(id)) {
            throw new NghiepVuException("Độc giả đã có phiếu mượn, không thể xóa (hãy khóa thẻ)");
        }
        taiKhoanRepo.findByDocGiaId(id).ifPresent(taiKhoanRepo::delete);
        docGiaRepo.deleteById(id);
    }
}
