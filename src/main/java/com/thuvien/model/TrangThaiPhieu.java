package com.thuvien.model;

/** Trạng thái phiếu, trả hết sách thì phiếu mới đóng. */
public enum TrangThaiPhieu {
    DANG_MUON("Đang mượn"), DA_DONG("Đã đóng");

    private final String nhan;

    /** nhan là chữ tiếng Việt để hiện ra giao diện. */
    TrangThaiPhieu(String nhan) {
        this.nhan = nhan;
    }

    /** Lấy tên tiếng Việt. */
    public String getNhan() {
        return nhan;
    }
}
