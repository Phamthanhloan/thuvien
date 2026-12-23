package com.thuvien.controller;

import com.thuvien.model.Sach;
import com.thuvien.service.NghiepVuException;
import com.thuvien.service.SachService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Trang quản lý sách của thủ thư. */
@Controller
@RequestMapping("/thuthu/sach")
@RequiredArgsConstructor
public class SachController {
    private final SachService sachService;

    /** Danh sách sách, có ô tìm kiếm. */
    @GetMapping
    public String danhSach(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("dsSach", sachService.tim(q));
        model.addAttribute("q", q);
        return "thuthu/sach-list";
    }

    /** Mở form thêm sách. */
    @GetMapping("/new")
    public String them(Model model) {
        Sach s = new Sach();
        s.setSoLuong(1);
        s.setGiaBia(0L);
        return form(model, s, false);
    }

    /** Mở form sửa sách. */
    @GetMapping("/{id}/edit")
    public String sua(@PathVariable Long id, Model model) {
        return form(model, sachService.layTheoId(id), true);
    }

    /** Lưu sách, nhập sai thì ở lại form và báo lỗi. */
    @PostMapping("/save")
    public String luu(@Valid @ModelAttribute("sach") Sach sach, BindingResult br, Model model,
                      RedirectAttributes ra) {
        boolean sua = sach.getId() != null;
        if (!br.hasErrors()) {
            try {
                sachService.luu(sach);
                ra.addFlashAttribute("thongBao", "Đã lưu sách " + sach.getMaSach());
                return "redirect:/thuthu/sach";
            } catch (NghiepVuException e) {
                model.addAttribute("loi", e.getMessage());
            }
        }
        model.addAttribute("dsNxb", sachService.dsNhaXuatBan());
        model.addAttribute("dsTheLoai", sachService.dsTheLoai());
        model.addAttribute("sua", sua);
        return "thuthu/sach-form";
    }

    /** Xóa sách. */
    @PostMapping("/{id}/delete")
    public String xoa(@PathVariable Long id, RedirectAttributes ra) {
        try {
            sachService.xoa(id);
            ra.addFlashAttribute("thongBao", "Đã xóa sách");
        } catch (NghiepVuException e) {
            ra.addFlashAttribute("loi", e.getMessage());
        }
        return "redirect:/thuthu/sach";
    }

    /** Dùng chung cho form thêm và sửa. */
    private String form(Model model, Sach s, boolean sua) {
        model.addAttribute("sach", s);
        model.addAttribute("dsNxb", sachService.dsNhaXuatBan());
        model.addAttribute("dsTheLoai", sachService.dsTheLoai());
        model.addAttribute("sua", sua);
        return "thuthu/sach-form";
    }
}
