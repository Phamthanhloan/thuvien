package com.thuvien.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/** Tài khoản đăng nhập, dùng chung cho cả thủ thư và độc giả. */
@Entity
@Getter
@Setter
public class TaiKhoan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 50)
    private String taiKhoan;

    @Column(nullable = false, length = 100)
    private String matKhau;

    @Column(nullable = false, length = 100)
    private String hoTen;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @OneToOne(fetch = FetchType.LAZY)
    private DocGia docGia;
}
