package com.thuvien.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/** Thông tin sách. */
@Entity
@Getter
@Setter
public class Sach {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Mã sách không được để trống")
    @Column(unique = true, nullable = false, length = 20)
    private String maSach;

    @NotBlank(message = "Tên sách không được để trống")
    @Column(nullable = false, length = 200)
    private String tenSach;

    @Column(length = 100)
    private String tacGia;

    private Integer namXB;

    @NotNull(message = "Nhập số lượng")
    @Min(value = 0, message = "Số lượng phải >= 0")
    private Integer soLuong; // tổng số cuốn của thư viện

    private Integer soLuongCon; // số cuốn còn lại, chưa ai mượn

    @NotNull(message = "Nhập giá bìa")
    @Min(value = 0, message = "Giá bìa phải >= 0")
    private Long giaBia; // dùng để tính tiền đền khi hỏng hoặc mất

    @ManyToOne(fetch = FetchType.LAZY)
    private NhaXuatBan nxb;

    @ManyToOne(fetch = FetchType.LAZY)
    private TheLoai theLoai;
}
