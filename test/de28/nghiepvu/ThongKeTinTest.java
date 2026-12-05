package de28.nghiepvu;

import static org.junit.jupiter.api.Assertions.assertEquals;

import de28.model.LoaiTin;
import de28.model.TinNhan;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

// F10: đếm số tin CHAT theo người bằng Streams; bảng sắp giảm dần theo số tin rồi theo tên.
class ThongKeTinTest {

    private static final LocalDateTime LUC = LocalDateTime.of(2026, 1, 1, 9, 0);

    private final ThongKeTin thongKe = new ThongKeTin();

    private void chat(String nguoi, int soTin) {
        for (int i = 0; i < soTin; i++) {
            thongKe.ghiNhan(new TinNhan(nguoi, "tin " + i, LUC, LoaiTin.CHAT));
        }
    }

    @Test
    void chuaCoTinNao() {
        assertEquals(Map.of(), thongKe.soTinTheoNguoi());
        assertEquals("Thống kê số tin: chưa có tin nào", thongKe.bangThongKe());
    }

    @Test
    void demSoTinTheoNguoi() {
        chat("An", 2);
        chat("Binh", 1);
        assertEquals(Map.of("An", 2L, "Binh", 1L), thongKe.soTinTheoNguoi());
    }

    @Test
    void tinVaoRaVaHeThongKhongTinh() {
        thongKe.ghiNhan(new TinNhan("An", "An đã vào phòng", LUC, LoaiTin.VAO));
        chat("An", 1);
        thongKe.ghiNhan(new TinNhan("An", "An đã rời phòng", LUC, LoaiTin.RA));
        thongKe.ghiNhan(new TinNhan("Binh", "thông báo", LUC, LoaiTin.HE_THONG));

        assertEquals(Map.of("An", 1L), thongKe.soTinTheoNguoi());
    }

    @Test
    void chiCoTinVaoRaThiVanLaChuaCoTin() {
        thongKe.ghiNhan(new TinNhan("An", "An đã vào phòng", LUC, LoaiTin.VAO));
        assertEquals("Thống kê số tin: chưa có tin nào", thongKe.bangThongKe());
    }

    @Test
    void demTatCaKhongChi20TinGanNhat() {
        chat("An", 25);
        assertEquals(Map.of("An", 25L), thongKe.soTinTheoNguoi());
    }

    @Test
    void bangSapGiamDanTheoSoTinRoiTheoTenKhongPhanBietHoaThuong() {
        chat("Dung", 1);
        chat("binh", 2);
        chat("Chi", 1);
        chat("An", 2);
        chat("Em", 3);
        assertEquals("Thống kê số tin: Em 3, An 2, binh 2, Chi 1, Dung 1", thongKe.bangThongKe());
    }

    @Test
    void bangSoTinThiSapTheoTenDuThuTuGhiNhanNguoc() {
        // Nhiều tên cùng 1 tin, ghi theo thứ tự Z→A: bảng vẫn phải ra A→Z.
        for (String ten : new String[] {"Yen", "xuan", "Vy", "uyen", "Tam", "son", "Quang", "phuc", "Nam", "minh"}) {
            chat(ten, 1);
        }
        assertEquals("Thống kê số tin: minh 1, Nam 1, phuc 1, Quang 1, son 1, Tam 1, uyen 1, Vy 1, xuan 1, Yen 1",
                thongKe.bangThongKe());
    }

    @Test
    void nhieuLuongGhiCungLucKhongMatTin() throws InterruptedException {
        List<Thread> luong = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            String nguoi = "K" + i;
            luong.add(new Thread(() -> chat(nguoi, 1000)));
        }
        for (Thread t : luong) {
            t.start();
        }
        for (Thread t : luong) {
            t.join();
        }

        long tong = 0;
        for (long n : thongKe.soTinTheoNguoi().values()) {
            tong += n;
        }
        assertEquals(8000, tong);
    }
}
