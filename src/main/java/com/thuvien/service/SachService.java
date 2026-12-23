package com.thuvien.service;

import com.thuvien.model.NhaXuatBan;
import com.thuvien.model.Sach;
import com.thuvien.model.TheLoai;
import com.thuvien.repository.ChiTietPhieuMuonRepository;
import com.thuvien.repository.NhaXuatBanRepository;
import com.thuvien.repository.SachRepository;
import com.thuvien.repository.TheLoaiRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Xử lý phần quản lý sách. */
@Service
@RequiredArgsConstructor
public class SachService {
    private final SachRepository sachRepo;
    private final NhaXuatBanRepository nxbRepo;
    private final TheLoaiRepository theLoaiRepo;
    private final ChiTietPhieuMuonRepository chiTietRepo;

    /** Tìm theo mã, tên sách hoặc tác giả. Không nhập gì thì ra hết. */
    public List<Sach> tim(String q) {
        return sachRepo.tim(q == null ? "" : q.trim());
    }

    /** Lấy 1 cuốn theo id. */
    public Sach layTheoId(Long id) {
        return sachRepo.findById(id).orElseThrow(() -> new NghiepVuException("Không tìm thấy sách"));
    }

    /**
     * Lưu sách, chưa có id là thêm mới.
     * Lúc sửa số lượng phải trừ đi số đang cho mượn để ra số còn lại.
     */
    @Transactional
    public void luu(Sach form) {
        form.setMaSach(form.getMaSach().trim());
        NhaXuatBan nxb = form.getNxb() == null || form.getNxb().getId() == null
                ? null : nxbRepo.getReferenceById(form.getNxb().getId());
        TheLoai tl = form.getTheLoai() == null || form.getTheLoai().getId() == null
                ? null : theLoaiRepo.getReferenceById(form.getTheLoai().getId());

        Sach s;
        if (form.getId() == null) {
            if (sachRepo.findByMaSach(form.getMaSach()).isPresent()) {
                throw new NghiepVuException("Mã sách " + form.getMaSach() + " đã tồn tại");
            }
            s = new Sach();
            s.setMaSach(form.getMaSach());
            s.setSoLuongCon(form.getSoLuong());
        } else {
            // Khóa lại vì có thể đang có người mượn đúng cuốn này
            s = sachRepo.khoaTheoId(form.getId())
                    .orElseThrow(() -> new NghiepVuException("Không tìm thấy sách"));
            int daChoMuon = s.getSoLuong() - s.getSoLuongCon();
            if (form.getSoLuong() < daChoMuon) {
                throw new NghiepVuException("Số lượng không được nhỏ hơn số cuốn đang cho mượn (" + daChoMuon + ")");
            }
            s.setSoLuongCon(form.getSoLuong() - daChoMuon);
        }
        s.setTenSach(form.getTenSach());
        s.setTacGia(form.getTacGia());
        s.setNamXB(form.getNamXB());
        s.setSoLuong(form.getSoLuong());
        s.setGiaBia(form.getGiaBia());
        s.setNxb(nxb);
        s.setTheLoai(tl);
        sachRepo.save(s);
    }

    /** Sách có người mượn rồi thì không xóa được, xóa là mất lịch sử phiếu. */
    @Transactional
    public void xoa(Long id) {
        if (chiTietRepo.existsBySachId(id)) {
            throw new NghiepVuException("Sách đã có lịch sử mượn, không thể xóa");
        }
        sachRepo.deleteById(id);
    }

    /** Đổ vào ô chọn nhà xuất bản. */
    public List<NhaXuatBan> dsNhaXuatBan() {
        return nxbRepo.findAll();
    }

    /** Đổ vào ô chọn thể loại. */
    public List<TheLoai> dsTheLoai() {
        return theLoaiRepo.findAll();
    }
}
