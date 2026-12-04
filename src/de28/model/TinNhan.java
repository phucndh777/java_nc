package de28.model;

import java.io.Serializable;
import java.time.LocalDateTime;

// F01: một tin nhắn trong phòng (lịch sử, thống kê, nhật ký).
public record TinNhan(String nguoiGui, String noiDung, LocalDateTime thoiDiem, LoaiTin loai)
        implements Serializable {

    public String dinhDang() {
        throw new UnsupportedOperationException("Chưa làm");
    }
}
