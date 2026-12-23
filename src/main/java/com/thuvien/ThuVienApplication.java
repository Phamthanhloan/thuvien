package com.thuvien;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Class chạy chính của project. */
@SpringBootApplication
public class ThuVienApplication {
    /** Chạy xong mở http://localhost:8080 */
    public static void main(String[] args) {
        SpringApplication.run(ThuVienApplication.class, args);
    }
}
