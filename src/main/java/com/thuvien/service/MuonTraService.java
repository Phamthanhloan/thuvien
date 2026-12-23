package com.thuvien.service;

import com.thuvien.model.*;
import com.thuvien.repository.ChiTietPhieuMuonRepository;
import com.thuvien.repository.DocGiaRepository;
import com.thuvien.repository.PhieuMuonRepository;
import com.thuvien.repository.SachRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Xử lý mượn sách, trả sách và gia hạn (phần em làm).
 * Sai quy định chỗ nào thì ném NghiepVuException, lúc đó dữ liệu chưa lưu gì cả.
 */
@Service
@RequiredArgsConstructor
public class MuonTraService {
    private final DocGiaRepository docGiaRepo;
    private final SachRepository sachRepo;
    private final PhieuMuonRepository phieuRepo;
    private final ChiTietPhieuMuonRepository chiTietRepo;

    // ===== Mượn sách =====

    /**
     * Lập phiếu mượn.
     *
     * @param maDG mã độc giả
     * @param dsMaSach các mã sách nhập trên form, ô nào trống thì bỏ qua
     * @param thuThu thủ thư đang đăng nhập
     * @return phiếu vừa lập
     */
    @Transactional
    public PhieuMuon muonSach(String maDG, List<String> dsMaSach, TaiKhoan thuThu) {
        LocalDate homNay = LocalDate.now();
        String ma = maDG == null ? "" : maDG.trim();

        // Khóa độc giả lại trước, tránh trường hợp bấm mượn 2 lần liền nhau bị tạo 2 phiếu
        DocGia dg = docGiaRepo.khoaTheoMa(ma)
                .orElseThrow(() -> new NghiepVuException("Không tìm thấy độc giả " + ma));
        kiemTraThe(dg);

        List<ChiTietPhieuMuon> dangMuon = chiTietRepo.chuaTraCuaDocGia(dg.getId());
        if (dangMuon.stream().anyMatch(ct -> ct.getPhieuMuon().getHanTra().isBefore(homNay))) {
            throw new NghiepVuException("Độc giả còn sách quá hạn chưa trả, không được mượn thêm");
        }

        Set<String> maSachs = chuanHoaMaSach(dsMaSach);
        if (dangMuon.size() + maSachs.size() > QuyDinh.SO_SACH_TOI_DA) {
            throw new NghiepVuException("Mỗi độc giả mượn tối đa " + QuyDinh.SO_SACH_TOI_DA
                    + " cuốn (đang mượn " + dangMuon.size() + ", muốn mượn thêm " + maSachs.size() + ")");
        }
        List<Sach> dsSach = laySachChoMuon(maSachs, dangMuon);

        // Tới đây là hợp lệ hết rồi, bắt đầu tạo phiếu
        PhieuMuon phieu = new PhieuMuon();
        phieu.setDocGia(dg);
        phieu.setThuThu(thuThu);
        phieu.setNgayMuon(homNay);
        phieu.setHanTra(homNay.plusDays(QuyDinh.SO_NGAY_MUON));
        for (Sach s : dsSach) {
            ChiTietPhieuMuon ct = new ChiTietPhieuMuon();
            ct.setPhieuMuon(phieu);
            ct.setSach(s);
            phieu.getChiTiet().add(ct);
            s.setSoLuongCon(s.getSoLuongCon() - 1);
        }
        phieuRepo.save(phieu); // lưu luôn cả chi tiết
        phieu.setMaPM(String.format("PM%05d", phieu.getId())); // lưu xong mới có id để tạo mã
        return phieu;
    }

    /** Kiểm tra thẻ có bị khóa hay hết hạn không. */
    private void kiemTraThe(DocGia dg) {
        if (dg.getTrangThai() == TrangThaiDocGia.BI_KHOA) {
            throw new NghiepVuException("Thẻ độc giả đang bị khóa");
        }
        if (dg.isHetHan()) {
            throw new NghiepVuException("Thẻ độc giả đã hết hạn ngày " + dg.getNgayHetHan());
        }
    }

    /** Bỏ mấy ô trống và mã bị nhập trùng. */
    private Set<String> chuanHoaMaSach(List<String> dsMaSach) {
        Set<String> kq = new LinkedHashSet<>();
        if (dsMaSach != null) {
            dsMaSach.stream().map(String::trim).filter(m -> !m.isEmpty()).forEach(kq::add);
        }
        if (kq.isEmpty()) {
            throw new NghiepVuException("Chưa nhập mã sách nào");
        }
        return kq;
    }

    /** Lấy sách theo mã rồi kiểm tra từng cuốn xem còn không, độc giả có đang mượn cuốn đó chưa. */
    private List<Sach> laySachChoMuon(Set<String> maSachs, List<ChiTietPhieuMuon> dangMuon) {
        // MySQL không phân biệt hoa thường nên đổi hết về chữ thường rồi mới so mã
        Map<String, Sach> theoMa = sachRepo.khoaTheoMa(maSachs).stream()
                .collect(Collectors.toMap(s -> s.getMaSach().toLowerCase(), Function.identity()));
        Set<Long> idDangMuon = dangMuon.stream().map(ct -> ct.getSach().getId()).collect(Collectors.toSet());

        Set<Sach> kq = new LinkedHashSet<>();
        for (String ma : maSachs) {
            Sach s = theoMa.get(ma.toLowerCase());
            if (s == null) {
                throw new NghiepVuException("Mã sách không tồn tại: " + ma);
            }
            if (s.getSoLuongCon() <= 0) {
                throw new NghiepVuException("Sách \"" + s.getTenSach() + "\" đã hết");
            }
            if (idDangMuon.contains(s.getId())) {
                throw new NghiepVuException("Độc giả đang mượn sách \"" + s.getTenSach() + "\"");
            }
            kq.add(s);
        }
        return List.copyOf(kq);
    }

    // ===== Trả sách =====

    /**
     * Trả 1 cuốn sách. Trả hết sách trong phiếu thì đóng phiếu.
     *
     * @param chiTietId id của cuốn sách trong phiếu (không phải id sách)
     * @param tinhTrang tình trạng sách lúc trả
     * @return chi tiết đã có ngày trả và tiền phạt
     */
    @Transactional
    public ChiTietPhieuMuon traSach(Long chiTietId, TinhTrangSach tinhTrang) {
        // Khóa dòng này lại để lỡ bấm trả 2 lần cũng chỉ tính 1 lần
        ChiTietPhieuMuon ct = chiTietRepo.khoaTheoId(chiTietId)
                .orElseThrow(() -> new NghiepVuException("Không tìm thấy chi tiết phiếu"));
        if (ct.daTra()) {
            throw new NghiepVuException("Cuốn sách này đã được trả");
        }
        // Khóa thêm phiếu với sách vì lát nữa sửa cả 2
        PhieuMuon phieu = phieuRepo.khoaTheoId(ct.getPhieuMuon().getId()).orElseThrow();
        Sach s = sachRepo.khoaTheoId(ct.getSach().getId()).orElseThrow();

        LocalDate homNay = LocalDate.now();
        ct.setTienPhat(tinhTienPhat(ct, s, tinhTrang, homNay));
        ct.setNgayTra(homNay);
        ct.setTinhTrangSach(tinhTrang);

        if (tinhTrang == TinhTrangSach.MAT) {
            s.setSoLuong(s.getSoLuong() - 1); // mất thì trừ luôn vào tổng
        } else {
            s.setSoLuongCon(s.getSoLuongCon() + 1); // hỏng vẫn nhận lại vào kho
        }
        if (phieu.getChiTiet().stream().allMatch(ChiTietPhieuMuon::daTra)) {
            phieu.setTrangThai(TrangThaiPhieu.DA_DONG);
        }
        return ct;
    }

    /** Tiền phạt = tiền trễ hạn + tiền đền sách (hỏng 50%, mất 100% giá bìa). */
    private long tinhTienPhat(ChiTietPhieuMuon ct, Sach s, TinhTrangSach tinhTrang, LocalDate ngayTra) {
        long phatQuaHan = ct.soNgayQuaHan(ngayTra) * QuyDinh.PHAT_MOI_NGAY;
        long giaBia = s.getGiaBia() == null ? 0 : s.getGiaBia();
        long phatTinhTrang = switch (tinhTrang) {
            case TOT -> 0;
            case HONG -> giaBia * QuyDinh.PHAN_TRAM_PHAT_HONG / 100;
            case MAT -> giaBia;
        };
        return phatQuaHan + phatTinhTrang;
    }

    // ===== Gia hạn, xem phiếu =====

    /**
     * Gia hạn phiếu.
     * Thủ thư gia hạn thì truyền docGiaId = null, còn độc giả tự gia hạn thì phải kiểm tra đúng phiếu của người đó.
     */
    @Transactional
    public PhieuMuon giaHan(Long phieuId, Long docGiaId) {
        PhieuMuon p = phieuRepo.khoaTheoId(phieuId)
                .orElseThrow(() -> new NghiepVuException("Không tìm thấy phiếu mượn"));
        if (docGiaId != null && !p.getDocGia().getId().equals(docGiaId)) {
            throw new NghiepVuException("Phiếu mượn không thuộc về bạn");
        }
        if (p.getTrangThai() == TrangThaiPhieu.DA_DONG) {
            throw new NghiepVuException("Phiếu đã đóng, không thể gia hạn");
        }
        if (p.isQuaHan()) {
            throw new NghiepVuException("Phiếu đã quá hạn, không thể gia hạn");
        }
        if (p.getSoLanGiaHan() >= QuyDinh.SO_LAN_GIA_HAN_TOI_DA) {
            throw new NghiepVuException("Phiếu đã gia hạn tối đa " + QuyDinh.SO_LAN_GIA_HAN_TOI_DA + " lần");
        }
        if (p.getDocGia().getTrangThai() == TrangThaiDocGia.BI_KHOA) {
            throw new NghiepVuException("Thẻ độc giả đang bị khóa");
        }
        p.setHanTra(p.getHanTra().plusDays(QuyDinh.SO_NGAY_GIA_HAN));
        p.setSoLanGiaHan(p.getSoLanGiaHan() + 1);
        return p;
    }

    /** Lấy phiếu để xem chi tiết. */
    public PhieuMuon layPhieu(Long id) {
        return phieuRepo.findById(id).orElseThrow(() -> new NghiepVuException("Không tìm thấy phiếu mượn"));
    }

    /** Tìm phiếu theo mã phiếu hoặc độc giả, không chọn trạng thái thì lấy hết. */
    public List<PhieuMuon> timPhieu(String q, TrangThaiPhieu trangThai) {
        return phieuRepo.tim(q == null ? "" : q.trim(), trangThai);
    }

    /** Các phiếu độc giả đã mượn từ trước tới giờ. */
    public List<PhieuMuon> phieuCuaDocGia(Long docGiaId) {
        return phieuRepo.findByDocGiaIdOrderByNgayMuonDescIdDesc(docGiaId);
    }

    /** Sách độc giả đang giữ, cuốn nào sắp tới hạn thì lên trước. */
    public List<ChiTietPhieuMuon> sachDangMuon(Long docGiaId) {
        return chiTietRepo.chuaTraCuaDocGia(docGiaId);
    }
}
