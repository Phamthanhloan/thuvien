package com.thuvien.repository;

import com.thuvien.model.TaiKhoan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Truy vấn tài khoản. */
public interface TaiKhoanRepository extends JpaRepository<TaiKhoan, Long> {
    /** Tìm theo tên đăng nhập. */
    Optional<TaiKhoan> findByTaiKhoan(String taiKhoan);

    /** Tìm tài khoản của độc giả. */
    Optional<TaiKhoan> findByDocGiaId(Long docGiaId);
}
