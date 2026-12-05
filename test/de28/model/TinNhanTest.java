package de28.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

// F01: kiểm record TinNhan chặn dữ liệu sai và định dạng tin để in.
class TinNhanTest {

    private static final LocalDateTime LUC_10_15_30 = LocalDateTime.of(2026, 12, 4, 10, 15, 30);

    // --- Chặn null ở từng trường ---

    @Test
    void chanNguoiGuiNull() {
        assertThrows(NullPointerException.class,
                () -> new TinNhan(null, "xin chào", LUC_10_15_30, LoaiTin.CHAT));
    }

    @Test
    void chanNoiDungNull() {
        assertThrows(NullPointerException.class,
                () -> new TinNhan("An", null, LUC_10_15_30, LoaiTin.CHAT));
    }

    @Test
    void chanThoiDiemNull() {
        assertThrows(NullPointerException.class,
                () -> new TinNhan("An", "xin chào", null, LoaiTin.CHAT));
    }

    @Test
    void chanLoaiNull() {
        assertThrows(NullPointerException.class,
                () -> new TinNhan("An", "xin chào", LUC_10_15_30, null));
    }

    // --- Nội dung rỗng, chỉ khoảng trắng, quá dài ---

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   ", "\t"})
    void chanNoiDungRongHoacChiKhoangTrang(String noiDung) {
        assertThrows(IllegalArgumentException.class,
                () -> new TinNhan("An", noiDung, LUC_10_15_30, LoaiTin.CHAT));
    }

    @Test
    void nhanNoiDungDungBang500KyTu() {
        String dung500 = "a".repeat(500);
        assertDoesNotThrow(() -> new TinNhan("An", dung500, LUC_10_15_30, LoaiTin.CHAT));
    }

    @Test
    void chanNoiDung501KyTu() {
        String qua501 = "a".repeat(501);
        assertThrows(IllegalArgumentException.class,
                () -> new TinNhan("An", qua501, LUC_10_15_30, LoaiTin.CHAT));
    }

    // --- dinhDang() ---

    @Test
    void dinhDangTinChatCoGioPhutVaTenNguoiGui() {
        TinNhan tin = new TinNhan("An", "xin chào", LUC_10_15_30, LoaiTin.CHAT);
        assertEquals("[10:15] An: xin chào", tin.dinhDang());
    }

    @Test
    void dinhDangGioMotChuSoCoSo0DangTruoc() {
        TinNhan tin = new TinNhan("An", "chào buổi sáng", LocalDateTime.of(2026, 12, 4, 7, 5), LoaiTin.CHAT);
        assertEquals("[07:05] An: chào buổi sáng", tin.dinhDang());
    }

    @ParameterizedTest
    @EnumSource(value = LoaiTin.class, names = {"VAO", "RA", "HE_THONG"})
    void dinhDangTinKhongPhaiChatChiInNoiDungSauDauSao(LoaiTin loai) {
        TinNhan tin = new TinNhan("An", "An đã vào phòng", LUC_10_15_30, loai);
        assertEquals("[10:15] *** An đã vào phòng", tin.dinhDang());
    }

    // --- M01: tin riêng ---

    @Test
    void dinhDangTinRiengCoDanhDauRieng() {
        TinNhan tin = new TinNhan("An", "chào Binh", LUC_10_15_30, LoaiTin.RIENG);
        assertEquals("[10:15] (riêng) An: chào Binh", tin.dinhDang());
    }

    @Test
    void dinhDangTinRiengKemNguoiNhan() {
        TinNhan tin = new TinNhan("An", "chào Binh", LUC_10_15_30, LoaiTin.RIENG);
        assertEquals("[10:15] (riêng) An → Binh: chào Binh", tin.dinhDangRieng("Binh"));
    }
}
