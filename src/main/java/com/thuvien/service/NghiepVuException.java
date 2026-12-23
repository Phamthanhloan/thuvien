package com.thuvien.service;

/** Lỗi khi làm sai quy định của thư viện, ví dụ mượn quá số sách. */
public class NghiepVuException extends RuntimeException {
    /** message sẽ hiện thẳng ra màn hình nên viết tiếng Việt. */
    public NghiepVuException(String message) {
        super(message);
    }
}
