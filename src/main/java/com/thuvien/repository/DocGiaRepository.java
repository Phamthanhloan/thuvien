package com.thuvien.repository;

import com.thuvien.model.DocGia;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/** Truy vấn độc giả. */
public interface DocGiaRepository extends JpaRepository<DocGia, Long> {
    /** Tìm theo mã độc giả. */
    Optional<DocGia> findByMaDG(String maDG);

    /** Giống hàm trên nhưng khóa dòng lại, dùng lúc lập phiếu mượn. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from DocGia d where d.maDG = :ma")
    Optional<DocGia> khoaTheoMa(@Param("ma") String ma);

    /** Tìm kiếm ở trang quản lý, để trống thì lấy hết. */
    @Query("select d from DocGia d where :q is null or :q = '' "
            + "or lower(d.maDG) like lower(concat('%', :q, '%')) "
            + "or lower(d.hoTen) like lower(concat('%', :q, '%')) "
            + "or d.sdt like concat('%', :q, '%') order by d.maDG")
    List<DocGia> tim(@Param("q") String q);
}
