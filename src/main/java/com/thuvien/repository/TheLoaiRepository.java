package com.thuvien.repository;

import com.thuvien.model.TheLoai;
import org.springframework.data.jpa.repository.JpaRepository;

/** Chỉ cần các hàm có sẵn của JpaRepository. */
public interface TheLoaiRepository extends JpaRepository<TheLoai, Long> {
}
