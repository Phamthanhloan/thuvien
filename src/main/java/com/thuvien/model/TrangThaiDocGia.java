package com.thuvien.model;

/** Trạng thái thẻ của độc giả. */
public enum TrangThaiDocGia {
    HOAT_DONG("Hoạt động"), BI_KHOA("Bị khóa");

    private final String nhan;

    /** nhan là chữ tiếng Việt để hiện ra giao diện. */
    TrangThaiDocGia(String nhan) {
        this.nhan = nhan;
    }

    /** Lấy tên tiếng Việt. */
    public String getNhan() {
        return nhan;
    }
}
