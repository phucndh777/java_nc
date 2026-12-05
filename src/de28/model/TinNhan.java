package de28.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

// F01: một tin nhắn trong phòng (lịch sử, thống kê, nhật ký).
public record TinNhan(String nguoiGui, String noiDung, LocalDateTime thoiDiem, LoaiTin loai)
        implements Serializable {

    public static final int DO_DAI_TOI_DA = 500;

    private static final DateTimeFormatter GIO_PHUT = DateTimeFormatter.ofPattern("HH:mm");

    public TinNhan {
        Objects.requireNonNull(nguoiGui, "nguoiGui");
        Objects.requireNonNull(noiDung, "noiDung");
        Objects.requireNonNull(thoiDiem, "thoiDiem");
        Objects.requireNonNull(loai, "loai");
        if (noiDung.isBlank()) {
            throw new IllegalArgumentException("Nội dung tin không được rỗng");
        }
        if (noiDung.length() > DO_DAI_TOI_DA) {
            throw new IllegalArgumentException("Nội dung tin dài quá " + DO_DAI_TOI_DA + " ký tự");
        }
    }

    public String dinhDang() {
        String gio = "[" + thoiDiem.format(GIO_PHUT) + "] ";
        return switch (loai) {
            case CHAT -> gio + nguoiGui + ": " + noiDung;
            case VAO, RA, HE_THONG -> gio + "*** " + noiDung;
            case RIENG -> gio + "(riêng) " + nguoiGui + ": " + noiDung;
        };
    }

    /** M01: dòng tin riêng kèm người nhận, gửi cho cả người nhận và người gửi. */
    public String dinhDangRieng(String nguoiNhan) {
        return "[" + thoiDiem.format(GIO_PHUT) + "] (riêng) " + nguoiGui + " → " + nguoiNhan + ": " + noiDung;
    }
}
