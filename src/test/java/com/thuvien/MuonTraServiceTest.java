package com.thuvien;

import com.thuvien.model.*;
import com.thuvien.repository.DocGiaRepository;
import com.thuvien.repository.SachRepository;
import com.thuvien.repository.TaiKhoanRepository;
import com.thuvien.service.MuonTraService;
import com.thuvien.service.NghiepVuException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Test phần mượn trả và phân quyền, chạy bằng H2 nên không cần MySQL. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
@Transactional
class MuonTraServiceTest {
    @Autowired MuonTraService service;
    @Autowired DocGiaRepository docGiaRepo;
    @Autowired SachRepository sachRepo;
    @Autowired TaiKhoanRepository taiKhoanRepo;
    @Autowired MockMvc mvc;

    /** Lấy thủ thư có sẵn trong dữ liệu mẫu. */
    TaiKhoan thuThu() {
        return taiKhoanRepo.findByTaiKhoan("thuthu").orElseThrow();
    }

    /** Mượn 2 cuốn rồi trả đúng hạn, không bị phạt. */
    @Test
    void muonRoiTraDungHan() {
        int truoc = sachRepo.findByMaSach("S002").orElseThrow().getSoLuongCon();
        PhieuMuon p = service.muonSach("DG002", List.of("S002", "S003"), thuThu());
        assertEquals(LocalDate.now().plusDays(14), p.getHanTra());
        assertEquals(truoc - 1, sachRepo.findByMaSach("S002").orElseThrow().getSoLuongCon());

        service.traSach(p.getChiTiet().get(0).getId(), TinhTrangSach.TOT);
        assertEquals(TrangThaiPhieu.DANG_MUON, p.getTrangThai());
        ChiTietPhieuMuon ct = service.traSach(p.getChiTiet().get(1).getId(), TinhTrangSach.TOT);
        assertEquals(0L, ct.getTienPhat());
        assertEquals(TrangThaiPhieu.DA_DONG, p.getTrangThai());
        assertEquals(truoc, sachRepo.findByMaSach("S002").orElseThrow().getSoLuongCon());
    }

    /** Mượn 6 cuốn thì phải báo lỗi. */
    @Test
    void khongMuonQua5Cuon() {
        assertThrows(NghiepVuException.class, () -> service.muonSach("DG002",
                List.of("S001", "S002", "S003", "S004", "S005", "S006"), thuThu()));
    }

    /** DG004 bị khóa thẻ, DG003 hết hạn thẻ. */
    @Test
    void theKhoaHoacHetHanKhongDuocMuon() {
        assertThrows(NghiepVuException.class, () -> service.muonSach("DG004", List.of("S002"), thuThu()));
        assertThrows(NghiepVuException.class, () -> service.muonSach("DG003", List.of("S002"), thuThu()));
    }

    /** DG001 đang có phiếu quá hạn. */
    @Test
    void docGiaConSachQuaHanKhongDuocMuonThem() {
        assertThrows(NghiepVuException.class, () -> service.muonSach("DG001", List.of("S002"), thuThu()));
    }

    /** Trễ 6 ngày mà còn làm mất sách thì đền cả hai khoản. */
    @Test
    void traQuaHanVaMatSachBiPhat() {
        DocGia dg = docGiaRepo.findByMaDG("DG001").orElseThrow();
        PhieuMuon p = service.phieuCuaDocGia(dg.getId()).get(0);
        assertTrue(p.isQuaHan());
        ChiTietPhieuMuon ct = p.getChiTiet().get(0);
        long ngayTre = ct.soNgayQuaHan(LocalDate.now());
        assertEquals(6, ngayTre);
        long giaBia = ct.getSach().getGiaBia();
        int tong = ct.getSach().getSoLuong();
        service.traSach(ct.getId(), TinhTrangSach.MAT);
        assertEquals(6 * 2000 + giaBia, ct.getTienPhat());
        assertEquals(tong - 1, ct.getSach().getSoLuong());
    }

    /** Sách hỏng đền nửa giá, cộng thêm tiền trễ hạn. */
    @Test
    void traSachHongPhatNuaGiaBia() {
        DocGia dg = docGiaRepo.findByMaDG("DG001").orElseThrow();
        ChiTietPhieuMuon ct = service.phieuCuaDocGia(dg.getId()).get(0).getChiTiet().get(0);
        int con = ct.getSach().getSoLuongCon();
        service.traSach(ct.getId(), TinhTrangSach.HONG);
        assertEquals(6 * 2000 + ct.getSach().getGiaBia() / 2, ct.getTienPhat());
        assertEquals(con + 1, ct.getSach().getSoLuongCon());
    }

    /** Trả rồi thì không trả lại lần nữa được. */
    @Test
    void khongTraHaiLan() {
        PhieuMuon p = service.muonSach("DG002", List.of("S002"), thuThu());
        Long id = p.getChiTiet().get(0).getId();
        service.traSach(id, TinhTrangSach.TOT);
        assertThrows(NghiepVuException.class, () -> service.traSach(id, TinhTrangSach.TOT));
    }

    /** Nhập trùng mã với để trống ô thì chỉ tính 1 cuốn. */
    @Test
    void boQuaMaTrungVaOTrong() {
        PhieuMuon p = service.muonSach(" DG002 ", List.of("S002", " S002 ", ""), thuThu());
        assertEquals(1, p.getChiTiet().size());
    }

    /** Gia hạn lần 2 phải báo lỗi. */
    @Test
    void giaHanMotLanDuyNhat() {
        PhieuMuon p = service.muonSach("DG002", List.of("S002"), thuThu());
        LocalDate han = p.getHanTra();
        service.giaHan(p.getId(), p.getDocGia().getId());
        assertEquals(han.plusDays(7), p.getHanTra());
        assertThrows(NghiepVuException.class, () -> service.giaHan(p.getId(), p.getDocGia().getId()));
    }

    /** Chưa đăng nhập hoặc là độc giả thì không vào được trang thủ thư. */
    @Test
    void phanQuyen() throws Exception {
        mvc.perform(get("/thuthu/sach")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/thuthu/sach").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("DG001").roles("DOC_GIA")))
                .andExpect(status().isForbidden());
    }

    /** Mở thử hết các trang của thủ thư xem có lỗi không. */
    @Test
    @WithMockUser(username = "thuthu", roles = "THU_THU")
    void cacTrangThuThuHienThi() throws Exception {
        for (String url : List.of("/thuthu/thongke", "/thuthu/sach", "/thuthu/sach/new", "/thuthu/docgia",
                "/thuthu/docgia/new", "/thuthu/muon", "/thuthu/phieu")) {
            mvc.perform(get(url)).andExpect(status().isOk());
        }
        Long sachId = sachRepo.findByMaSach("S001").orElseThrow().getId();
        mvc.perform(get("/thuthu/sach/" + sachId + "/edit")).andExpect(status().isOk());
        mvc.perform(post("/thuthu/muon").with(csrf()).param("maDG", "DG002").param("maSach", "S002"))
                .andExpect(status().is3xxRedirection());
    }

    /** Mở thử các trang của độc giả. */
    @Test
    @WithMockUser(username = "DG001", roles = "DOC_GIA")
    void cacTrangDocGiaHienThi() throws Exception {
        mvc.perform(get("/docgia/sach").param("q", "java")).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Lập trình Java")));
        mvc.perform(get("/docgia/dangmuon")).andExpect(status().isOk());
    }
}
