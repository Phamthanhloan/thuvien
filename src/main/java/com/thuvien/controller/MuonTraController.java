package com.thuvien.controller;

import com.thuvien.model.*;
import com.thuvien.repository.TaiKhoanRepository;
import com.thuvien.service.MuonTraService;
import com.thuvien.service.NghiepVuException;
import com.thuvien.service.ThongKeService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/**
 * Các trang mượn trả sách của thủ thư (phần em làm), có thêm trang thống kê.
 * Làm xong thao tác nào cũng redirect để F5 không bị gửi lại form.
 */
@Controller
@RequestMapping("/thuthu")
@RequiredArgsConstructor
public class MuonTraController {
    /** Để in số tiền kiểu 72.000 thay vì 72,000. */
    private static final Locale VIET_NAM = Locale.forLanguageTag("vi-VN");

    private final MuonTraService muonTraService;
    private final ThongKeService thongKeService;
    private final TaiKhoanRepository taiKhoanRepo;

    /** Mở form mượn sách. */
    @GetMapping("/muon")
    public String formMuon(@RequestParam(required = false) String maDG, Model model) {
        model.addAttribute("maDG", maDG);
        model.addAttribute("soToiDa", QuyDinh.SO_SACH_TOI_DA);
        model.addAttribute("soNgayMuon", QuyDinh.SO_NGAY_MUON);
        return "thuthu/muon";
    }

    /** Lập phiếu mượn. Có lỗi thì quay lại form, giữ nguyên mấy mã đã nhập để khỏi gõ lại. */
    @PostMapping("/muon")
    public String muon(@RequestParam String maDG, @RequestParam(required = false) List<String> maSach,
                       Authentication auth, RedirectAttributes ra) {
        TaiKhoan thuThu = taiKhoanRepo.findByTaiKhoan(auth.getName()).orElseThrow();
        try {
            PhieuMuon p = muonTraService.muonSach(maDG, maSach, thuThu);
            ra.addFlashAttribute("thongBao", "Đã lập phiếu mượn " + p.getMaPM()
                    + ", hạn trả " + p.getHanTra());
            return "redirect:/thuthu/phieu/" + p.getId();
        } catch (NghiepVuException e) {
            ra.addFlashAttribute("loi", e.getMessage());
            ra.addFlashAttribute("maSachDaNhap", maSach);
            return "redirect:/thuthu/muon?maDG=" + URLEncoder.encode(maDG, StandardCharsets.UTF_8);
        }
    }

    /** Danh sách phiếu mượn. */
    @GetMapping("/phieu")
    public String dsPhieu(@RequestParam(required = false) String q,
                          @RequestParam(required = false) TrangThaiPhieu trangThai, Model model) {
        model.addAttribute("dsPhieu", muonTraService.timPhieu(q, trangThai));
        model.addAttribute("q", q);
        model.addAttribute("trangThai", trangThai);
        model.addAttribute("dsTrangThai", TrangThaiPhieu.values());
        return "thuthu/phieu-list";
    }

    /** Xem chi tiết phiếu, trả sách cũng ở trang này. */
    @GetMapping("/phieu/{id}")
    public String chiTietPhieu(@PathVariable Long id, Model model) {
        model.addAttribute("phieu", muonTraService.layPhieu(id));
        model.addAttribute("dsTinhTrang", TinhTrangSach.values());
        return "thuthu/phieu-detail";
    }

    /** Trả 1 cuốn, xong thì báo số tiền phạt cần thu. */
    @PostMapping("/tra/{chiTietId}")
    public String tra(@PathVariable Long chiTietId, @RequestParam TinhTrangSach tinhTrang, RedirectAttributes ra) {
        PhieuMuon phieu = null;
        try {
            ChiTietPhieuMuon ct = muonTraService.traSach(chiTietId, tinhTrang);
            phieu = ct.getPhieuMuon();
            ra.addFlashAttribute("thongBao", "Đã nhận trả \"" + ct.getSach().getTenSach() + "\" ("
                    + tinhTrang.getNhan() + "). Tiền phạt cần thu: " + String.format(VIET_NAM, "%,d", ct.getTienPhat()) + "đ");
        } catch (NghiepVuException e) {
            ra.addFlashAttribute("loi", e.getMessage());
        }
        return phieu == null ? "redirect:/thuthu/phieu" : "redirect:/thuthu/phieu/" + phieu.getId();
    }

    /** Thủ thư gia hạn giúp độc giả. */
    @PostMapping("/phieu/{id}/giahan")
    public String giaHan(@PathVariable Long id, RedirectAttributes ra) {
        try {
            PhieuMuon p = muonTraService.giaHan(id, null);
            ra.addFlashAttribute("thongBao", "Đã gia hạn, hạn trả mới: " + p.getHanTra());
        } catch (NghiepVuException e) {
            ra.addFlashAttribute("loi", e.getMessage());
        }
        return "redirect:/thuthu/phieu/" + id;
    }

    /** Thống kê, không chọn ngày thì lấy từ đầu tháng tới hôm nay. */
    @GetMapping("/thongke")
    public String thongKe(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tu,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate den,
                          Model model) {
        LocalDate homNay = LocalDate.now();
        if (den == null) {
            den = homNay;
        }
        if (tu == null) {
            tu = den.withDayOfMonth(1);
        }
        if (tu.isAfter(den)) { // chọn ngược ngày thì đổi lại
            LocalDate t = tu;
            tu = den;
            den = t;
        }
        model.addAttribute("tk", thongKeService.thongKe(tu, den));
        model.addAttribute("tu", tu);
        model.addAttribute("den", den);
        return "thuthu/thongke";
    }
}
