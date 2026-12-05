package de28.nghiepvu;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

// F09: lệnh /who trả một dòng gồm số người và tên, sắp A→Z không phân biệt hoa thường.
class PhongChatWhoTest {

    private record NoiGia(String ten) implements NoiNhan {
        @Override
        public boolean gui(String dong) {
            return true;
        }
    }

    private final PhongChat phong = new PhongChat(t -> { });

    private NoiGia vao(String ten) {
        NoiGia noi = new NoiGia(ten);
        phong.vao(ten, noi);
        return noi;
    }

    @Test
    void chiCoMotMinh() {
        vao("An");
        assertEquals("Đang ở trong phòng (1 người): An", phong.nguoiDangO("An"));
    }

    @Test
    void sapXepTheoTenKhongPhanBietHoaThuong() {
        vao("binh");
        vao("Chi");
        vao("an_2");
        vao("An");
        assertEquals("Đang ở trong phòng (4 người): An, an_2, binh, Chi", phong.nguoiDangO("An"));
    }

    @Test
    void tenHienDungNhuLucDat() {
        vao("  Bình  ");
        vao("an");
        assertEquals("Đang ở trong phòng (2 người): an, Bình", phong.nguoiDangO("An"));
    }

    @Test
    void nguoiDaRaKhongConTrongDanhSach() {
        vao("An");
        NoiGia binh = vao("Binh");

        phong.ra("Binh", binh);

        assertEquals("Đang ở trong phòng (1 người): An", phong.nguoiDangO("An"));
    }

    @Test
    void tenBiTuChoiKhongCoTrongDanhSach() {
        vao("An");
        vao("An Binh"); // sai luật tên
        vao("an");      // trùng An
        assertEquals("Đang ở trong phòng (1 người): An", phong.nguoiDangO("An"));
    }
}
