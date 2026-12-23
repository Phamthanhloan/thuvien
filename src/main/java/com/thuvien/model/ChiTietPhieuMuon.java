package com.thuvien.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Mỗi dòng là 1 cuốn trong phiếu mượn. */
@Entity
@Getter
@Setter
public class ChiTietPhieuMuon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private PhieuMuon phieuMuon;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Sach sach;

    /** Chưa trả thì để null. */
    private LocalDate ngayTra;

    /** Tình trạng sách lúc trả. */
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private TinhTrangSach tinhTrangSach;

    private Long tienPhat; // chưa trả thì cũng null

    /** Có ngày trả tức là đã trả. */
    public boolean daTra() {
        return ngayTra != null;
    }

    /** Tính số ngày trễ, trả sớm hoặc đúng hạn thì là 0. */
    public long soNgayQuaHan(LocalDate ngay) {
        return Math.max(0, ChronoUnit.DAYS.between(phieuMuon.getHanTra(), ngay));
    }

    /** Tạm tính tiền phạt nếu trả hôm nay, để hiện lên màn hình. */
    public long phatQuaHanTamTinh() {
        return soNgayQuaHan(LocalDate.now()) * QuyDinh.PHAT_MOI_NGAY;
    }
}
