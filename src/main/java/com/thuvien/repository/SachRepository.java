package com.thuvien.repository;

import com.thuvien.model.Sach;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** Truy vấn sách. */
public interface SachRepository extends JpaRepository<Sach, Long> {
    /** Tìm theo mã sách. */
    Optional<Sach> findByMaSach(String maSach);

    /** Lấy nhiều cuốn 1 lần và khóa lại. Phải order by id, nếu không 2 người mượn cùng lúc dễ bị deadlock. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Sach s where s.maSach in :dsMa order by s.id")
    List<Sach> khoaTheoMa(@Param("dsMa") Collection<String> dsMa);

    /** Khóa 1 cuốn, dùng khi trả sách hoặc sửa số lượng. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Sach s where s.id = :id")
    Optional<Sach> khoaTheoId(@Param("id") Long id);

    /** Tìm sách, fetch luôn thể loại với NXB để đỡ phải query từng cuốn. */
    @Query("select s from Sach s left join fetch s.theLoai left join fetch s.nxb where :q is null or :q = '' "
            + "or lower(s.maSach) like lower(concat('%', :q, '%')) "
            + "or lower(s.tenSach) like lower(concat('%', :q, '%')) "
            + "or lower(s.tacGia) like lower(concat('%', :q, '%')) order by s.maSach")
    List<Sach> tim(@Param("q") String q);
}
