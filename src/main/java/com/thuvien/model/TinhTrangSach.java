package com.thuvien.model;

/** Tình trạng sách lúc trả, tính tiền phạt dựa vào đây. */
public enum TinhTrangSach {
    TOT("Tốt"), HONG("Hư hỏng"), MAT("Mất");

    private final String nhan;

    /** nhan là chữ tiếng Việt để hiện ra giao diện. */
    TinhTrangSach(String nhan) {
        this.nhan = nhan;
    }

    /** Lấy tên tiếng Việt. */
    public String getNhan() {
        return nhan;
    }
}
