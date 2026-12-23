package com.thuvien.repository;

import com.thuvien.model.NhaXuatBan;
import org.springframework.data.jpa.repository.JpaRepository;

/** Chỉ cần các hàm có sẵn của JpaRepository. */
public interface NhaXuatBanRepository extends JpaRepository<NhaXuatBan, Long> {
}
