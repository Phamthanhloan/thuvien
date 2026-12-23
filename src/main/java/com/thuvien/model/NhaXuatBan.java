package com.thuvien.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/** Nhà xuất bản. */
@Entity
@Getter
@Setter
public class NhaXuatBan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String tenNXB;

    @Column(length = 200)
    private String diaChi;
}
