package de28.nghiepvu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de28.model.KetQua;
import org.junit.jupiter.api.Test;

// F04: PhongChat.vao kiểm tên rồi giữ chỗ tên trong danh sách kết nối.
class PhongChatVaoTest {

    private record NoiGia(String ten) implements NoiNhan {
        @Override
        public boolean gui(String dong) {
            return true;
        }
    }

    private final PhongChat phong = new PhongChat(t -> { });

    @Test
    void tenHopLeVaoDuoc() {
        assertEquals(new KetQua.ThanhCong<>("An"), phong.vao("An", new NoiGia("An")));
    }

    @Test
    void tenDuocBoKhoangTrangTruocKhiGiuCho() {
        assertEquals(new KetQua.ThanhCong<>("An"), phong.vao("  An  ", new NoiGia("An")));
        assertInstanceOf(KetQua.ThatBai.class, phong.vao("An", new NoiGia("An")),
                "Tên đã giữ phải là \"An\" đã bỏ khoảng trắng");
    }

    @Test
    void tenKhongHopLeBiTuChoi() {
        KetQua<String> kq = phong.vao("An Binh", new NoiGia("An Binh"));
        assertTrue(assertInstanceOf(KetQua.ThatBai.class, kq).lyDo().contains("chữ, số"));
    }

    @Test
    void tenDaCoNguoiDungBiTuChoi() {
        phong.vao("An", new NoiGia("An"));
        KetQua<String> kq = phong.vao("An", new NoiGia("An"));
        assertTrue(assertInstanceOf(KetQua.ThatBai.class, kq).lyDo().contains("đã có người dùng"));
    }

    @Test
    void tenKhacHoaThuongVanLaTrung() {
        phong.vao("An", new NoiGia("An"));
        assertInstanceOf(KetQua.ThatBai.class, phong.vao("aN", new NoiGia("aN")));
    }
}
