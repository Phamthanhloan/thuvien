package com.thuvien.repository;

import com.thuvien.model.PhieuMuon;
import com.thuvien.model.TrangThaiPhieu;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Truy vấn phiếu mượn. */
public interface PhieuMuonRepository extends JpaRepository<PhieuMuon, Long> {
    /** Lịch sử mượn của độc giả, phiếu mới nằm trên. */
    @EntityGraph(attributePaths = "chiTiet")
    List<PhieuMuon> findByDocGiaIdOrderByNgayMuonDescIdDesc(Long docGiaId);

    /** Lấy phiếu và khóa lại, dùng khi trả sách hoặc gia hạn. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PhieuMuon p where p.id = :id")
    Optional<PhieuMuon> khoaTheoId(@Param("id") Long id);

    /** Kiểm tra độc giả đã mượn lần nào chưa, dùng trước khi xóa. */
    boolean existsByDocGiaId(Long docGiaId);

    /** Đếm phiếu theo trạng thái. */
    long countByTrangThai(TrangThaiPhieu trangThai);

    /** Tìm phiếu. EntityGraph để lấy luôn độc giả và chi tiết, không thì mỗi phiếu lại chạy thêm mấy câu SQL. */
    @EntityGraph(attributePaths = {"docGia", "chiTiet"})
    @Query("select p from PhieuMuon p where "
            + "(:q is null or :q = '' or lower(p.maPM) like lower(concat('%', :q, '%')) "
            + "or lower(p.docGia.maDG) like lower(concat('%', :q, '%')) "
            + "or lower(p.docGia.hoTen) like lower(concat('%', :q, '%'))) "
            + "and (:trangThai is null or p.trangThai = :trangThai) "
            + "order by p.ngayMuon desc, p.id desc")
    List<PhieuMuon> tim(@Param("q") String q, @Param("trangThai") TrangThaiPhieu trangThai);

    /** Các phiếu quá hạn chưa trả. */
    @Query("select p from PhieuMuon p join fetch p.docGia where p.trangThai = com.thuvien.model.TrangThaiPhieu.DANG_MUON "
            + "and p.hanTra < :homNay order by p.hanTra")
    List<PhieuMuon> quaHan(@Param("homNay") LocalDate homNay);

    /** Đếm số phiếu mượn trong khoảng ngày. */
    long countByNgayMuonBetween(LocalDate tu, LocalDate den);
}
