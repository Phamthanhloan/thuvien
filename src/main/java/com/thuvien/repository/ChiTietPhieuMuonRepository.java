package com.thuvien.repository;

import com.thuvien.model.ChiTietPhieuMuon;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Truy vấn chi tiết phiếu mượn. */
public interface ChiTietPhieuMuonRepository extends JpaRepository<ChiTietPhieuMuon, Long> {

    /** Sách độc giả chưa trả, join fetch để lấy luôn phiếu và sách. */
    @Query("select ct from ChiTietPhieuMuon ct join fetch ct.phieuMuon p join fetch ct.sach "
            + "where p.docGia.id = :docGiaId and ct.ngayTra is null order by p.hanTra")
    List<ChiTietPhieuMuon> chuaTraCuaDocGia(@Param("docGiaId") Long docGiaId);

    /** Lấy và khóa dòng này lại lúc trả sách. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select ct from ChiTietPhieuMuon ct where ct.id = :id")
    Optional<ChiTietPhieuMuon> khoaTheoId(@Param("id") Long id);

    /** Kiểm tra sách đã có ai mượn chưa, dùng trước khi xóa. */
    boolean existsBySachId(Long sachId);

    /** Đếm số cuốn chưa trả. */
    long countByNgayTraIsNull();

    /** Đếm số cuốn đã trả trong khoảng ngày. */
    long countByNgayTraBetween(LocalDate tu, LocalDate den);

    /** Tổng tiền phạt, không có thì trả về 0. */
    @Query("select coalesce(sum(ct.tienPhat), 0) from ChiTietPhieuMuon ct where ct.ngayTra between :tu and :den")
    long tongTienPhat(@Param("tu") LocalDate tu, @Param("den") LocalDate den);

    /** Sách được mượn nhiều, muốn lấy mấy cuốn thì truyền vào pageable. */
    @Query("select ct.sach.tenSach as ten, count(ct) as soLan from ChiTietPhieuMuon ct "
            + "join ct.phieuMuon p where p.ngayMuon between :tu and :den "
            + "group by ct.sach.id, ct.sach.tenSach order by count(ct) desc")
    List<SachMuonNhieu> sachMuonNhieu(@Param("tu") LocalDate tu, @Param("den") LocalDate den, Pageable pageable);

    /** Để hứng kết quả của câu truy vấn ở trên. */
    interface SachMuonNhieu {
        String getTen();

        Long getSoLan();
    }
}
