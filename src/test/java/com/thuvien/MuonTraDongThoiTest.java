package com.thuvien;

import com.thuvien.model.PhieuMuon;
import com.thuvien.model.TaiKhoan;
import com.thuvien.model.TinhTrangSach;
import com.thuvien.repository.SachRepository;
import com.thuvien.repository.TaiKhoanRepository;
import com.thuvien.service.MuonTraService;
import com.thuvien.service.NghiepVuException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Test trường hợp nhiều người bấm cùng lúc.
 * Không để @Transactional ở đây được vì mỗi luồng phải có transaction riêng.
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:${random.uuid};MODE=MySQL;DB_CLOSE_DELAY=-1")
@ActiveProfiles("h2")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class MuonTraDongThoiTest {
    private static final int SO_LUONG = 8;

    @Autowired MuonTraService service;
    @Autowired SachRepository sachRepo;
    @Autowired TaiKhoanRepository taiKhoanRepo;

    /** 8 luồng cùng mượn 1 cuốn cho 1 người thì chỉ được 1 phiếu. */
    @Test
    void muonCungLucChiLapMotPhieu() throws Exception {
        TaiKhoan tt = taiKhoanRepo.findByTaiKhoan("thuthu").orElseThrow();
        int truoc = soCon("S004");
        assertEquals(1, chayDongThoi(() -> service.muonSach("DG002", List.of("S004"), tt)));
        assertEquals(truoc - 1, soCon("S004"));
    }

    /** Trả 1 cuốn 8 lần cùng lúc thì cũng chỉ tính 1 lần. */
    @Test
    void traCungLucChiGhiNhanMotLan() throws Exception {
        TaiKhoan tt = taiKhoanRepo.findByTaiKhoan("thuthu").orElseThrow();
        int truoc = soCon("S004");
        PhieuMuon p = service.muonSach("DG002", List.of("S004"), tt);
        Long id = p.getChiTiet().get(0).getId();
        assertEquals(1, chayDongThoi(() -> service.traSach(id, TinhTrangSach.TOT)));
        assertEquals(truoc, soCon("S004"));
    }

    /** Xem trong kho còn mấy cuốn. */
    private int soCon(String ma) {
        return sachRepo.findByMaSach(ma).orElseThrow().getSoLuongCon();
    }

    /** Chạy viec trên 8 luồng cùng lúc, đếm xem mấy lần thành công. */
    private int chayDongThoi(Callable<?> viec) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(SO_LUONG);
        try {
            CyclicBarrier vach = new CyclicBarrier(SO_LUONG); // chờ đủ luồng rồi mới chạy
            List<Future<Boolean>> kq = new ArrayList<>();
            for (int i = 0; i < SO_LUONG; i++) {
                kq.add(pool.submit(() -> {
                    vach.await();
                    try {
                        viec.call();
                        return true;
                    } catch (NghiepVuException e) {
                        return false; // bị chặn, đúng ý mình
                    }
                }));
            }
            int thanhCong = 0;
            for (Future<Boolean> f : kq) {
                if (f.get(30, TimeUnit.SECONDS)) {
                    thanhCong++;
                }
            }
            return thanhCong;
        } finally {
            pool.shutdownNow();
        }
    }
}
