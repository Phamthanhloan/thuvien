package com.thuvien.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Trang chủ và trang đăng nhập. */
@Controller
public class HomeController {

    /** Đăng nhập xong thì thủ thư vào thống kê, độc giả vào tra cứu sách. */
    @GetMapping("/")
    public String home(Authentication auth) {
        boolean thuThu = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_THU_THU"));
        return thuThu ? "redirect:/thuthu/thongke" : "redirect:/docgia/sach";
    }

    /** Chỉ mở form thôi, còn kiểm tra mật khẩu là Spring Security lo. */
    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
