package com.thuvien.controller;

import com.thuvien.model.ChiTietPhieuMuon;
import com.thuvien.model.DocGia;
import com.thuvien.model.PhieuMuon;
import com.thuvien.repository.TaiKhoanRepository;
import com.thuvien.service.MuonTraService;
import com.thuvien.service.NghiepVuException;
import com.thuvien.service.SachService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/** Các trang của độc giả sau khi đăng nhập. */
@Controller
@RequestMapping("/docgia")
@RequiredArgsConstructor
public class DocGiaPortalController {
    private final SachService sachService;
    private final MuonTraService muonTraService;
    private final TaiKhoanRepository taiKhoanRepo;

    /** Tra cứu sách. */
    @GetMapping("/sach")
    public String tim(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("dsSach", sachService.tim(q));
        model.addAttribute("q", q);
        return "docgia/sach";
    }

    /** Xem sách đang mượn với các phiếu cũ. */
    @GetMapping("/dangmuon")
    public String dangMuon(Authentication auth, Model model) {
        DocGia dg = docGiaHienTai(auth);
        List<ChiTietPhieuMuon> dsDangMuon = muonTraService.sachDangMuon(dg.getId());
        List<PhieuMuon> lichSu = muonTraService.phieuCuaDocGia(dg.getId());
        model.addAttribute("docGia", dg);
        model.addAttribute("dsDangMuon", dsDangMuon);
        model.addAttribute("lichSu", lichSu);
        return "docgia/dangmuon";
    }

    /** Độc giả tự gia hạn phiếu của mình. */
    @PostMapping("/giahan/{phieuId}")
    public String giaHan(@PathVariable Long phieuId, Authentication auth, RedirectAttributes ra) {
        try {
            PhieuMuon p = muonTraService.giaHan(phieuId, docGiaHienTai(auth).getId());
            ra.addFlashAttribute("thongBao", "Gia hạn thành công, hạn trả mới: " + p.getHanTra());
        } catch (NghiepVuException e) {
            ra.addFlashAttribute("loi", e.getMessage());
        }
        return "redirect:/docgia/dangmuon";
    }

    /** Lấy thông tin độc giả đang đăng nhập. */
    private DocGia docGiaHienTai(Authentication auth) {
        return taiKhoanRepo.findByTaiKhoan(auth.getName()).orElseThrow().getDocGia();
    }
}
