package de28.nghiepvu;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

// F10: PhongChat ghi nhận mọi tin đã phát vào thống kê; /stats trả một dòng.
class PhongChatStatsTest {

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
        phong.chaoNguoiMoi(ten, noi);
        return noi;
    }

    @Test
    void phongMoiChuaCoTin() {
        vao("An");
        assertEquals("Thống kê số tin: chưa có tin nào", phong.thongKe());
    }

    @Test
    void demTinChatDaPhatKhongTinhVaoRaVaLenh() {
        vao("An");
        vao("Binh");
        phong.xuLy("An", "một");
        phong.xuLy("An", "hai");
        phong.xuLy("Binh", "ba");
        phong.xuLy("Binh", "/who");
        phong.xuLy("Binh", "/abc");

        assertEquals("Thống kê số tin: An 2, Binh 1", phong.thongKe());
    }

    @Test
    void nguoiDaRoiVanDuocTinh() {
        vao("An");
        NoiGia binh = vao("Binh");
        phong.xuLy("Binh", "chào");
        phong.ra("Binh", binh);

        assertEquals("Thống kê số tin: Binh 1", phong.thongKe());
    }

    @Test
    void demQua20TinCuaLichSu() {
        vao("An");
        for (int i = 0; i < 25; i++) {
            phong.xuLy("An", "tin " + i);
        }
        assertEquals("Thống kê số tin: An 25", phong.thongKe());
    }
}
