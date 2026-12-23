package com.thuvien.controller;

import com.thuvien.model.DocGia;
import com.thuvien.model.TrangThaiDocGia;
import com.thuvien.service.DocGiaService;
import com.thuvien.service.NghiepVuException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

/** Trang quản lý độc giả của thủ thư. */
@Controller
@RequestMapping("/thuthu/docgia")
@RequiredArgsConstructor
public class DocGiaController {
    private final DocGiaService docGiaService;

    /** Danh sách độc giả, có ô tìm kiếm. */
    @GetMapping
    public String danhSach(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("dsDocGia", docGiaService.tim(q));
        model.addAttribute("q", q);
        return "thuthu/docgia-list";
    }

    /** Mở form thêm, để sẵn hạn thẻ 1 năm. */
    @GetMapping("/new")
    public String them(Model model) {
        DocGia d = new DocGia();
        d.setNgayHetHan(LocalDate.now().plusYears(1));
        return form(model, d, false);
    }

    /** Mở form sửa. */
    @GetMapping("/{id}/edit")
    public String sua(@PathVariable Long id, Model model) {
        return form(model, docGiaService.layTheoId(id), true);
    }

    /** Lưu độc giả, nhập sai thì ở lại form và báo lỗi. */
    @PostMapping("/save")
    public String luu(@Valid @ModelAttribute("docGia") DocGia docGia, BindingResult br, Model model,
                      RedirectAttributes ra) {
        boolean sua = docGia.getId() != null;
        if (!br.hasErrors()) {
            try {
                docGiaService.luu(docGia);
                ra.addFlashAttribute("thongBao", sua ? "Đã cập nhật độc giả"
                        : "Đã thêm độc giả. Tài khoản: " + docGia.getMaDG() + " / mật khẩu: "
                        + DocGiaService.MAT_KHAU_MAC_DINH);
                return "redirect:/thuthu/docgia";
            } catch (NghiepVuException e) {
                model.addAttribute("loi", e.getMessage());
            }
        }
        model.addAttribute("dsTrangThai", TrangThaiDocGia.values());
        model.addAttribute("sua", sua);
        return "thuthu/docgia-form";
    }

    /** Khóa hoặc mở khóa thẻ. */
    @PostMapping("/{id}/khoa")
    public String khoa(@PathVariable Long id, RedirectAttributes ra) {
        docGiaService.doiTrangThaiKhoa(id);
        ra.addFlashAttribute("thongBao", "Đã đổi trạng thái thẻ");
        return "redirect:/thuthu/docgia";
    }

    /** Xóa độc giả. */
    @PostMapping("/{id}/delete")
    public String xoa(@PathVariable Long id, RedirectAttributes ra) {
        try {
            docGiaService.xoa(id);
            ra.addFlashAttribute("thongBao", "Đã xóa độc giả");
        } catch (NghiepVuException e) {
            ra.addFlashAttribute("loi", e.getMessage());
        }
        return "redirect:/thuthu/docgia";
    }

    /** Dùng chung cho form thêm và sửa. */
    private String form(Model model, DocGia d, boolean sua) {
        model.addAttribute("docGia", d);
        model.addAttribute("dsTrangThai", TrangThaiDocGia.values());
        model.addAttribute("sua", sua);
        return "thuthu/docgia-form";
    }
}
