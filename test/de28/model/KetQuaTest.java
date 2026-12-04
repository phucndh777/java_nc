package de28.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

// F02: KetQua dùng được với switch pattern; ThatBai luôn có lý do rõ, ThanhCong luôn có giá trị.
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

    @Test
    void thanhCongChanGiaTriNull() {
        assertThrows(NullPointerException.class, () -> new KetQua.ThanhCong<String>(null));
    }

    @Test
    void thatBaiChanLyDoNull() {
        assertThrows(NullPointerException.class, () -> new KetQua.ThatBai<String>(null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   ", "\t"})
    void thatBaiChanLyDoRongHoacChiKhoangTrang(String lyDo) {
        assertThrows(IllegalArgumentException.class, () -> new KetQua.ThatBai<String>(lyDo));
    }
}
