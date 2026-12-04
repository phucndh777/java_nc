package de28.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

// Test mẫu (Bước 4): kiểm JUnit 5 chạy được và KetQua dùng được với switch pattern.
class KetQuaTest {

    private static String moTa(KetQua<String> kq) {
        return switch (kq) {
            case KetQua.ThanhCong<String> tc -> "OK: " + tc.giaTri();
            case KetQua.ThatBai<String> tb -> "LOI: " + tb.lyDo();
        };
    }

    @Test
    void thanhCongMangGiaTri() {
        assertEquals("OK: An", moTa(new KetQua.ThanhCong<>("An")));
    }

    @Test
    void thatBaiMangLyDo() {
        assertEquals("LOI: Tên đã có người dùng", moTa(new KetQua.ThatBai<>("Tên đã có người dùng")));
    }
}
