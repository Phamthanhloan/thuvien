package com.thuvien.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/** Thể loại sách. */
@Entity
@Getter
@Setter
public class TheLoai {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String tenTL;

    @Column(length = 255)
    private String moTa;
}
