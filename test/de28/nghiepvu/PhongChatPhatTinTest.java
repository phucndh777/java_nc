package de28.nghiepvu;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de28.model.KetQua;
import de28.model.LoaiTin;
import de28.model.TinNhan;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

// F07: phát tin tới mọi người trong phòng (kể cả người gửi), gỡ khách đã chết, chào người mới.
class PhongChatPhatTinTest {

    private static final LocalDateTime LUC = LocalDateTime.of(2026, 12, 4, 9, 0);

    /** Nơi nhận giả ghi lại mọi dòng nhận được; `chet` = khách đã mất kết nối. */
    private static final class NoiGhiLai implements NoiNhan {
        private final String ten;
        private final boolean chet;
        final List<String> daNhan = Collections.synchronizedList(new ArrayList<>());
        int soLanGoi;

        NoiGhiLai(String ten, boolean chet) {
            this.ten = ten;
            this.chet = chet;
        }

        @Override
        public String ten() {
            return ten;
        }

        @Override
        public synchronized boolean gui(String dong) {
            soLanGoi++;
            if (chet) {
                return false;
            }
            daNhan.add(dong);
            return true;
        }
    }

    private final PhongChat phong = new PhongChat(t -> { });

    private NoiGhiLai vaoPhong(String ten) {
        return vaoPhong(ten, false);
    }

    private NoiGhiLai vaoPhong(String ten, boolean chet) {
        NoiGhiLai noi = new NoiGhiLai(ten, chet);
        assertInstanceOf(KetQua.ThanhCong.class, phong.vao(ten, noi));
        return noi;
    }

    private static TinNhan chat(String nguoiGui, String noiDung) {
        return new TinNhan(nguoiGui, noiDung, LUC, LoaiTin.CHAT);
    }

    // --- Phát tin ---

    @Test
    void phatTinKhiChuaCoAiKhongLoi() {
        assertDoesNotThrow(() -> phong.phatTin(chat("An", "xin chào")));
    }

    @Test
    void phatTinToiMoiNguoiKeCaNguoiGui() {
        NoiGhiLai an = vaoPhong("An");
        NoiGhiLai binh = vaoPhong("Binh");
        NoiGhiLai cuong = vaoPhong("Cuong");

        phong.phatTin(chat("An", "xin chào"));

        List<String> monDoi = List.of("[09:00] An: xin chào");
        assertEquals(monDoi, an.daNhan, "Người gửi cũng nhận lại tin của mình");
        assertEquals(monDoi, binh.daNhan);
        assertEquals(monDoi, cuong.daNhan);
    }

    @Test
    void phatTinKhiChiCoMotNguoi() {
        NoiGhiLai an = vaoPhong("An");
        phong.phatTin(chat("An", "có ai không"));
        assertEquals(List.of("[09:00] An: có ai không"), an.daNhan);
    }

    // --- Khách đã chết ---

    @Test
    void khachChetBiGoVaNguoiKhacVanNhan() {
        List<NoiGhiLai> songCon = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            songCon.add(vaoPhong("Khach" + i));
        }
        vaoPhong("Chet", true);

        phong.phatTin(chat("Khach0", "alo"));

        for (NoiGhiLai noi : songCon) {
            assertEquals(List.of("[09:00] Khach0: alo"), noi.daNhan, "Chưa nhận: " + noi.ten());
        }
        assertInstanceOf(KetQua.ThanhCong.class, phong.vao("Chet", new NoiGhiLai("Chet", false)),
                "Khách chết phải bị gỡ, tên được giải phóng");
    }

    @Test
    void khachChetKhongBiGuiLanSau() {
        vaoPhong("An");
        NoiGhiLai chet = vaoPhong("Chet", true);

        phong.phatTin(chat("An", "một"));
        phong.phatTin(chat("An", "hai"));

        assertEquals(1, chet.soLanGoi);
    }

    // --- Chào người mới ---

    @Test
    void nguoiMoiNhanLichSuRoiThongBaoVao() {
        NoiGhiLai an = vaoPhong("An");
        phong.phatTin(chat("An", "một"));
        phong.phatTin(chat("An", "hai"));

        NoiGhiLai binh = vaoPhong("Binh");
        phong.chaoNguoiMoi("Binh", binh);

        assertEquals(3, binh.daNhan.size(), "" + binh.daNhan);
        assertEquals("[09:00] An: một", binh.daNhan.get(0));
        assertEquals("[09:00] An: hai", binh.daNhan.get(1));
        assertTrue(binh.daNhan.get(2).endsWith("*** Binh đã vào phòng"), binh.daNhan.get(2));

        assertEquals(3, an.daNhan.size(), "" + an.daNhan);
        assertTrue(an.daNhan.get(2).endsWith("*** Binh đã vào phòng"), "Người cũ cũng thấy thông báo vào");
    }

    @Test
    void nguoiMoiKhiLichSuRongChiNhanThongBaoVao() {
        NoiGhiLai an = vaoPhong("An");
        phong.chaoNguoiMoi("An", an);

        assertEquals(1, an.daNhan.size(), "" + an.daNhan);
        assertTrue(an.daNhan.get(0).endsWith("*** An đã vào phòng"));
    }

    @Test
    void thongBaoVaoKhongVaoLichSu() {
        NoiGhiLai an = vaoPhong("An");
        phong.chaoNguoiMoi("An", an);

        NoiGhiLai binh = vaoPhong("Binh");
        phong.chaoNguoiMoi("Binh", binh);

        assertEquals(1, binh.daNhan.size(), "Binh không nhận lại thông báo An vào: " + binh.daNhan);
    }

    // --- Nhiều luồng ---

    @Test
    void nhieuLuongCungPhatTinKhongMatTin() throws InterruptedException {
        List<NoiGhiLai> nguoiNhan = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            nguoiNhan.add(vaoPhong("Khach" + i));
        }
        List<Throwable> loi = Collections.synchronizedList(new ArrayList<>());
        List<Thread> luong = new ArrayList<>();
        for (int t = 0; t < 4; t++) {
            int so = t;
            luong.add(new Thread(() -> {
                try {
                    for (int i = 0; i < 250; i++) {
                        phong.phatTin(chat("Khach" + so, "tin " + i));
                    }
                } catch (Throwable e) {
                    loi.add(e);
                }
            }));
        }
        for (Thread t : luong) {
            t.start();
        }
        for (Thread t : luong) {
            t.join();
        }

        assertTrue(loi.isEmpty(), "" + loi);
        for (NoiGhiLai noi : nguoiNhan) {
            assertEquals(1000, noi.daNhan.size(), noi.ten());
        }
    }
}
