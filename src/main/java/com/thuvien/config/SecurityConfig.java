package com.thuvien.config;

import com.thuvien.model.Role;
import com.thuvien.repository.TaiKhoanRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/** Cấu hình đăng nhập và phân quyền. */
@Configuration
public class SecurityConfig {

    /** Dùng BCrypt để mã hóa mật khẩu. */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** Lấy tài khoản trong database ra cho Spring Security kiểm tra. */
    @Bean
    UserDetailsService userDetailsService(TaiKhoanRepository repo) {
        return username -> repo.findByTaiKhoan(username)
                .map(tk -> User.withUsername(tk.getTaiKhoan())
                        .password(tk.getMatKhau())
                        .roles(tk.getRole().name())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException(username));
    }

    /** Thủ thư chỉ vào /thuthu, độc giả chỉ vào /docgia, còn lại phải đăng nhập. */
    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(a -> a
                        .requestMatchers("/login", "/error").permitAll()
                        .requestMatchers("/thuthu/**").hasRole(Role.THU_THU.name())
                        .requestMatchers("/docgia/**").hasRole(Role.DOC_GIA.name())
                        .anyRequest().authenticated())
                .formLogin(f -> f.loginPage("/login").defaultSuccessUrl("/", true).permitAll())
                .logout(l -> l.logoutSuccessUrl("/login?logout"));
        return http.build();
    }
}
