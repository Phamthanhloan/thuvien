package com.thuvien.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Phiếu mượn sách, 1 phiếu có thể mượn nhiều cuốn. */
@Entity
@Getter
@Setter
public class PhieuMuon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, length = 20)
    private String maPM; // ví dụ PM00001

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private DocGia docGia;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private TaiKhoan thuThu; // thủ thư nào lập phiếu

    @Column(nullable = false)
    private LocalDate ngayMuon;

    @Column(nullable = false)
    private LocalDate hanTra;

    private int soLanGiaHan;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TrangThaiPhieu trangThai = TrangThaiPhieu.DANG_MUON;

    /** Danh sách sách trong phiếu, lưu phiếu là lưu luôn cả list này. */
    @OneToMany(mappedBy = "phieuMuon", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ChiTietPhieuMuon> chiTiet = new ArrayList<>();

    /** Phiếu chưa đóng mà đã qua hạn trả. */
    public boolean isQuaHan() {
        return trangThai == TrangThaiPhieu.DANG_MUON && hanTra.isBefore(LocalDate.now());
    }

    /** Cộng tiền phạt của các cuốn, cuốn nào chưa trả thì coi như 0. */
    public long tongTienPhat() {
        return chiTiet.stream().mapToLong(c -> c.getTienPhat() == null ? 0 : c.getTienPhat()).sum();
    }
}
