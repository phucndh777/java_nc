package de28.giaodien;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de28.model.KetQua;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

// F13: đọc tham số dòng lệnh; thiếu thì dùng mặc định, sai thì báo lỗi.
class ThamSoTest {

    // --- Cổng ---

    @Test
    void thieuCongThiDungMacDinh5000() {
        assertEquals(new KetQua.ThanhCong<>(5000), ThamSo.docCong(new String[] {}, 0));
        assertEquals(new KetQua.ThanhCong<>(5000), ThamSo.docCong(new String[] {"localhost"}, 1));
    }

    @Test
    void congHopLeDuocDoc() {
        assertEquals(new KetQua.ThanhCong<>(6000), ThamSo.docCong(new String[] {"6000"}, 0));
        assertEquals(new KetQua.ThanhCong<>(6000), ThamSo.docCong(new String[] {"localhost", "6000"}, 1));
    }

    @Test
    void congCoKhoangTrangHaiDauVanDoc() {
        assertEquals(new KetQua.ThanhCong<>(6000), ThamSo.docCong(new String[] {" 6000 "}, 0));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 65535})
    void haiDauKhoangCongHopLe(int cong) {
        assertEquals(new KetQua.ThanhCong<>(cong), ThamSo.docCong(new String[] {"" + cong}, 0));
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "0", "-1", "65536", "70000", "5000.5", "", " ", "99999999999"})
    void congSaiThiBaoLoiKemGiaTriDaGo(String sai) {
        KetQua<Integer> kq = ThamSo.docCong(new String[] {sai}, 0);
        String lyDo = assertInstanceOf(KetQua.ThatBai.class, kq).lyDo();
        assertTrue(lyDo.contains("từ 1 đến 65535"), lyDo);
        assertTrue(lyDo.endsWith(": " + sai), "Lý do nên nhắc lại giá trị đã gõ: " + lyDo);
    }

    // --- Máy chủ (host) ---

    @Test
    void thieuHostThiDungLocalhost() {
        assertEquals("localhost", ThamSo.docHost(new String[] {}, 0));
    }

    @Test
    void hostRongThiDungLocalhost() {
        assertEquals("localhost", ThamSo.docHost(new String[] {"  "}, 0));
    }

    @Test
    void hostDuocDocVaBoKhoangTrang() {
        assertEquals("192.168.1.5", ThamSo.docHost(new String[] {" 192.168.1.5 ", "5000"}, 0));
    }
}
