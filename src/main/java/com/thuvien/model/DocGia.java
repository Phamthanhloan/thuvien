package com.thuvien.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/** Thông tin độc giả, kèm luôn hạn thẻ. */
@Entity
@Getter
@Setter
public class DocGia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Mã độc giả không được để trống")
    @Column(unique = true, nullable = false, length = 20)
    private String maDG;

    @NotBlank(message = "Họ tên không được để trống")
    @Column(nullable = false, length = 100)
    private String hoTen;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate ngaySinh;

    @Column(length = 200)
    private String diaChi;

    @Column(length = 15)
    private String sdt;

    @Email(message = "Email không hợp lệ")
    @Column(length = 100)
    private String email;

    @NotNull(message = "Nhập ngày hết hạn thẻ")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate ngayHetHan;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TrangThaiDocGia trangThai = TrangThaiDocGia.HOAT_DONG;

    /** Đúng ngày hết hạn vẫn còn dùng được, qua hôm sau mới tính là hết hạn. */
    public boolean isHetHan() {
        return ngayHetHan != null && ngayHetHan.isBefore(LocalDate.now());
    }
}
