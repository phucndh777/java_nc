package de28.nghiepvu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de28.model.KetQua;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

// F04: tên hợp lệ gồm 1–20 ký tự chữ (kể cả tiếng Việt có dấu), số hoặc dấu _.
class KiemTraTenTest {

    private final KiemTraTen kiemTra = new KiemTraTen();

    private String lyDoThatBai(String ten) {
        KetQua<String> kq = kiemTra.kiemTra(ten);
        return assertInstanceOf(KetQua.ThatBai.class, kq, "Mong đợi ThatBai cho: [" + ten + "]").lyDo();
    }

    // --- Tên hợp lệ ---

    @ParameterizedTest
    @ValueSource(strings = {"An", "a", "Đức", "Hoàng_Anh", "an123", "_", "Nguyễn"})
    void tenHopLeDuocNhan(String ten) {
        assertEquals(new KetQua.ThanhCong<>(ten), kiemTra.kiemTra(ten));
    }

    @Test
    void tenBoKhoangTrangHaiDau() {
        assertEquals(new KetQua.ThanhCong<>("An"), kiemTra.kiemTra("  An\t"));
    }

    @Test
    void tenDungHaiMuoiKyTuDuocNhan() {
        String ten = "a".repeat(20);
        assertEquals(new KetQua.ThanhCong<>(ten), kiemTra.kiemTra(ten));
    }

    // --- Tên rỗng ---

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   ", "\t"})
    void tenRongBiTuChoi(String ten) {
        assertTrue(lyDoThatBai(ten).contains("trống"));
    }

    // --- Tên quá dài ---

    @Test
    void ten21KyTuBiTuChoi() {
        assertTrue(lyDoThatBai("a".repeat(21)).contains("20"));
    }

    @Test
    void doDaiTinhSauKhiBoKhoangTrangHaiDau() {
        String ten = "  " + "a".repeat(20) + "  ";
        assertEquals(new KetQua.ThanhCong<>("a".repeat(20)), kiemTra.kiemTra(ten));
    }

    // --- Ký tự không cho phép ---

    @ParameterizedTest
    @ValueSource(strings = {"An Binh", "An\tBinh", "/who", "An/B", "An.B", "An-B", "An@", "An😀"})
    void tenCoKhoangTrangHoacKyHieuBiTuChoi(String ten) {
        assertTrue(lyDoThatBai(ten).contains("chữ, số"));
    }
}
