package com.thuvien.model;

/** Các quy định của thư viện, cần đổi thì sửa ở đây. */
public final class QuyDinh {
    public static final int SO_SACH_TOI_DA = 5; // mỗi người giữ tối đa 5 cuốn
    public static final int SO_NGAY_MUON = 14; // mượn trong 14 ngày
    public static final int SO_NGAY_GIA_HAN = 7; // gia hạn thêm 7 ngày
    public static final int SO_LAN_GIA_HAN_TOI_DA = 1;
    public static final long PHAT_MOI_NGAY = 2000; // 2.000đ mỗi ngày cho 1 cuốn
    public static final int PHAN_TRAM_PHAT_HONG = 50; // hỏng thì đền 50% giá bìa

    /** Class này chỉ chứa hằng số nên không cho new. */
    private QuyDinh() {
    }
}
