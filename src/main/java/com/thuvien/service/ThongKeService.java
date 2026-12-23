package com.thuvien.service;

import com.thuvien.model.PhieuMuon;
import com.thuvien.model.TrangThaiPhieu;
import com.thuvien.repository.ChiTietPhieuMuonRepository;
import com.thuvien.repository.DocGiaRepository;
import com.thuvien.repository.PhieuMuonRepository;
import com.thuvien.repository.SachRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/** Lấy số liệu cho trang thống kê. */
@Service
@RequiredArgsConstructor
public class ThongKeService {
    private final SachRepository sachRepo;
    private final DocGiaRepository docGiaRepo;
    private final PhieuMuonRepository phieuRepo;
    private final ChiTietPhieuMuonRepository chiTietRepo;

    /** Gom hết số liệu vào 1 chỗ để đưa ra giao diện. */
    public record ThongKe(long tongSach, long tongDocGia, long phieuDangMuon, long sachChuaTra,
                          long soPhieuMuon, long soSachTra, long tongPhat,
                          List<PhieuMuon> quaHan, List<ChiTietPhieuMuonRepository.SachMuonNhieu> topSach) {
    }

    /** Thống kê từ ngày tới ngày. Riêng phiếu quá hạn thì luôn tính tới hôm nay. */
    public ThongKe thongKe(LocalDate tu, LocalDate den) {
        return new ThongKe(
                sachRepo.count(),
                docGiaRepo.count(),
                phieuRepo.countByTrangThai(TrangThaiPhieu.DANG_MUON),
                chiTietRepo.countByNgayTraIsNull(),
                phieuRepo.countByNgayMuonBetween(tu, den),
                chiTietRepo.countByNgayTraBetween(tu, den),
                chiTietRepo.tongTienPhat(tu, den),
                phieuRepo.quaHan(LocalDate.now()),
                chiTietRepo.sachMuonNhieu(tu, den, PageRequest.of(0, 5)));
    }
}
