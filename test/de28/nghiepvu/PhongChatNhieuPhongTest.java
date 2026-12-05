package de28.nghiepvu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de28.model.KetQua;
import de28.model.TinNhan;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

// M02: nhiều phòng /join tên-phòng. Mới vào ở phòng "chung"; mỗi phòng có người và 20 tin riêng;
// phòng trống vẫn giữ; /w và /stats tính trên toàn máy chủ.
class PhongChatNhieuPhongTest {

    /** Nơi nhận ghi lại mọi dòng; đặt conSong = false để giả khách đã mất kết nối. */
    private static final class NoiGhi implements NoiNhan {
        private final String ten;
        final List<String> daNhan = Collections.synchronizedList(new ArrayList<>());
        volatile boolean conSong = true;

        NoiGhi(String ten) {
            this.ten = ten;
        }

        @Override
        public String ten() {
            return ten;
        }

        @Override
        public boolean gui(String dong) {
            if (!conSong) {
                return false;
            }
            daNhan.add(dong);
            return true;
        }
    }

    private final List<TinNhan> daGhiNhatKy = Collections.synchronizedList(new ArrayList<>());
    private final PhongChat phong = new PhongChat(daGhiNhatKy::add);

    /** Vào máy chủ (phòng chung) như PhienKhach: đặt tên rồi chào; xoá các dòng đã nhận. */
    private NoiGhi vao(String ten) {
        NoiGhi noi = new NoiGhi(ten);
        assertInstanceOf(KetQua.ThanhCong.class, phong.vao(ten, noi));
        phong.chaoNguoiMoi(ten, noi);
        return noi;
    }

    private void sangPhong(String ten, NoiGhi noi, String tenPhong) {
        assertInstanceOf(KetQua.ThanhCong.class, phong.doiPhong(ten, noi, tenPhong));
    }

    private static void xoa(NoiGhi... cacNoi) {
        for (NoiGhi n : cacNoi) {
            n.daNhan.clear();
        }
    }

    // --- Vào phòng chung, /join tạo phòng và chuyển sang ---

    @Test
    void moiVaoOPhongChung() {
        vao("An");
        vao("Binh");
        assertEquals("Đang ở trong phòng (2 người): An, Binh", phong.nguoiDangO("An"));
    }

    @Test
    void joinPhongChuaCoThiTaoVaChuyenSang() {
        NoiGhi an = vao("An");
        NoiGhi binh = vao("Binh");
        xoa(an, binh);

        assertEquals(new KetQua.ThanhCong<>("game"), phong.doiPhong("An", an, "game"));

        assertEquals(2, an.daNhan.size(), "" + an.daNhan);
        assertEquals("Bạn đã sang phòng game", an.daNhan.get(0));
        assertTrue(an.daNhan.get(1).endsWith("*** An đã vào phòng"), an.daNhan.get(1));
        assertEquals(1, binh.daNhan.size(), "" + binh.daNhan);
        assertTrue(binh.daNhan.get(0).endsWith("*** An đã rời phòng"), binh.daNhan.get(0));
        assertEquals("Đang ở trong phòng (1 người): An", phong.nguoiDangO("An"));
        assertEquals("Đang ở trong phòng (1 người): Binh", phong.nguoiDangO("Binh"));
    }

    @Test
    void joinPhongDaCoThiVaoCungNguoiODo() {
        NoiGhi an = vao("An");
        NoiGhi binh = vao("Binh");
        NoiGhi chi = vao("Chi");
        sangPhong("An", an, "game");
        xoa(an, binh, chi);

        sangPhong("Binh", binh, "game");

        assertTrue(an.daNhan.get(0).endsWith("*** Binh đã vào phòng"), "" + an.daNhan);
        assertEquals(1, chi.daNhan.size(), "Phòng chung chỉ thấy Binh rời: " + chi.daNhan);
        assertTrue(chi.daNhan.get(0).endsWith("*** Binh đã rời phòng"), chi.daNhan.get(0));
        assertEquals("Đang ở trong phòng (2 người): An, Binh", phong.nguoiDangO("Binh"));
    }

    @Test
    void tenPhongKhongPhanBietHoaThuongVaHienNhuLucTao() {
        NoiGhi an = vao("An");
        NoiGhi binh = vao("Binh");
        sangPhong("An", an, "Game");
        xoa(binh);

        assertEquals(new KetQua.ThanhCong<>("Game"), phong.doiPhong("Binh", binh, "GAME"));
        assertEquals("Bạn đã sang phòng Game", binh.daNhan.get(0));
        assertEquals("Đang ở trong phòng (2 người): An, Binh", phong.nguoiDangO("An"));
    }

    @Test
    void coTheQuayVePhongChung() {
        NoiGhi an = vao("An");
        vao("Binh");
        sangPhong("An", an, "game");

        sangPhong("An", an, "CHUNG");

        assertEquals("Đang ở trong phòng (2 người): An, Binh", phong.nguoiDangO("Binh"));
    }

    // --- Lỗi khi /join ---

    @ParameterizedTest
    @ValueSource(strings = {"chung", "Chung", "CHUNG"})
    void joinPhongDangOThiBaoLoiVaKhongAiNhanGi(String tenPhong) {
        NoiGhi an = vao("An");
        NoiGhi binh = vao("Binh");
        xoa(an, binh);

        assertEquals(new KetQua.ThatBai<>("Bạn đang ở phòng chung"), phong.doiPhong("An", an, tenPhong));
        assertEquals(List.of(), an.daNhan);
        assertEquals(List.of(), binh.daNhan);
    }

    @ParameterizedTest
    @ValueSource(strings = {"a b", "", "   ", "phòng!", "x123456789012345678901"})
    void tenPhongSaiThiBaoLoiVaVanOPhongCu(String tenPhong) {
        NoiGhi an = vao("An");
        vao("Binh");
        xoa(an);

        KetQua<String> kq = phong.doiPhong("An", an, tenPhong);

        String lyDo = assertInstanceOf(KetQua.ThatBai.class, kq).lyDo();
        assertTrue(lyDo.startsWith("Tên phòng không hợp lệ: "), lyDo);
        assertEquals(List.of(), an.daNhan);
        assertEquals("Đang ở trong phòng (2 người): An, Binh", phong.nguoiDangO("An"));
    }

    @Test
    void tenPhongCoDauVa20KyTuDuocNhan() {
        NoiGhi an = vao("An");
        String ten = "Phòng_Đọc_Sách_12345"; // 20 ký tự
        assertEquals(20, ten.length());
        assertEquals(new KetQua.ThanhCong<>(ten), phong.doiPhong("An", an, "  " + ten + " "));
    }

    // --- Tin, lịch sử, thông báo đúng phòng ---

    @Test
    void tinChatChiToiNguoiCungPhong() {
        NoiGhi an = vao("An");
        NoiGhi binh = vao("Binh");
        NoiGhi chi = vao("Chi");
        sangPhong("An", an, "game");
        sangPhong("Binh", binh, "game");
        xoa(an, binh, chi);

        phong.xuLy("An", "chơi không");

        assertTrue(an.daNhan.get(0).endsWith("] An: chơi không"), "" + an.daNhan);
        assertEquals(an.daNhan, binh.daNhan);
        assertEquals(List.of(), chi.daNhan);
    }

    @Test
    void moiPhongCoLichSuRieng() {
        NoiGhi an = vao("An");
        phong.xuLy("An", "tin phòng chung");
        sangPhong("An", an, "game");
        xoa(an);
        phong.xuLy("An", "tin phòng game");

        NoiGhi binh = vao("Binh");
        assertTrue(binh.daNhan.get(0).endsWith("] An: tin phòng chung"), "" + binh.daNhan);
        assertTrue(binh.daNhan.stream().noneMatch(d -> d.contains("tin phòng game")), "" + binh.daNhan);

        xoa(binh);
        sangPhong("Binh", binh, "game");
        assertEquals("Bạn đã sang phòng game", binh.daNhan.get(0));
        assertTrue(binh.daNhan.get(1).endsWith("] An: tin phòng game"), "" + binh.daNhan);
        assertTrue(binh.daNhan.get(2).endsWith("*** Binh đã vào phòng"), "" + binh.daNhan);
        assertEquals(3, binh.daNhan.size(), "" + binh.daNhan);
    }

    @Test
    void phongTrongVanGiuCungLichSu() {
        NoiGhi an = vao("An");
        sangPhong("An", an, "game");
        phong.xuLy("An", "ai vào sau đọc nhé");
        sangPhong("An", an, "chung"); // phòng game không còn ai

        NoiGhi binh = vao("Binh");
        xoa(binh);
        assertEquals(new KetQua.ThanhCong<>("game"), phong.doiPhong("Binh", binh, "GAME"));
        assertTrue(binh.daNhan.get(1).endsWith("] An: ai vào sau đọc nhé"), "" + binh.daNhan);
    }

    @Test
    void raChiBaoNguoiCungPhong() {
        NoiGhi an = vao("An");
        NoiGhi binh = vao("Binh");
        NoiGhi chi = vao("Chi");
        sangPhong("An", an, "game");
        sangPhong("Binh", binh, "game");
        xoa(an, binh, chi);

        phong.ra("An", an);

        assertEquals(1, binh.daNhan.size(), "" + binh.daNhan);
        assertTrue(binh.daNhan.get(0).endsWith("*** An đã rời phòng"));
        assertEquals(List.of(), chi.daNhan);
        assertEquals("Đang ở trong phòng (1 người): Binh", phong.nguoiDangO("Binh"));
        assertInstanceOf(KetQua.ThanhCong.class, phong.vao("An", new NoiGhi("An")), "Tên An được giải phóng");
    }

    @Test
    void raHaiLanChiBaoMotLan() {
        NoiGhi an = vao("An");
        NoiGhi binh = vao("Binh");
        xoa(binh);

        phong.ra("An", an);
        phong.ra("An", an);

        assertEquals(1, binh.daNhan.size(), "" + binh.daNhan);
    }

    @Test
    void khachChetOPhongKhacBiGoVaThongBaoRaDungPhong() {
        NoiGhi an = vao("An");
        NoiGhi binh = vao("Binh");
        NoiGhi chi = vao("Chi");
        sangPhong("An", an, "game");
        sangPhong("Binh", binh, "game");
        an.conSong = false;
        phong.xuLy("Binh", "alo"); // An gửi không được nên bị gỡ (F07)
        assertInstanceOf(KetQua.ThanhCong.class, phong.vao("An", new NoiGhi("An")), "Tên An được giải phóng");
        assertEquals("Đang ở trong phòng (1 người): Binh", phong.nguoiDangO("Binh"));
        xoa(binh, chi);

        phong.ra("An", an); // phiên cũ của An kết thúc

        assertEquals(1, binh.daNhan.size(), "" + binh.daNhan);
        assertTrue(binh.daNhan.get(0).endsWith("*** An đã rời phòng"));
        assertEquals(List.of(), chi.daNhan, "Phòng chung không nghe tin An rời phòng game");
    }

    // --- /w, /stats, nhật ký trên toàn máy chủ ---

    @Test
    void tinRiengGuiDuocSangPhongKhac() {
        NoiGhi an = vao("An");
        NoiGhi binh = vao("Binh");
        sangPhong("An", an, "game");
        xoa(an, binh);

        assertEquals(new KetQua.ThanhCong<>("Binh"), phong.guiRieng("An", an, "binh", "ở đâu đó"));
        assertTrue(binh.daNhan.get(0).endsWith("(riêng) An → Binh: ở đâu đó"), "" + binh.daNhan);
    }

    @Test
    void tinRiengToiNguoiMatKetNoiOPhongKhacThiGoKhoiPhongDo() {
        NoiGhi an = vao("An");
        NoiGhi binh = vao("Binh");
        NoiGhi chi = vao("Chi");
        sangPhong("Binh", binh, "game");
        sangPhong("Chi", chi, "game");
        binh.conSong = false;

        assertInstanceOf(KetQua.ThatBai.class, phong.guiRieng("An", an, "Binh", "alo"));
        assertEquals("Đang ở trong phòng (1 người): Chi", phong.nguoiDangO("Chi"));
    }

    @Test
    void thongKeVaNhatKyTinhMoiPhong() {
        NoiGhi an = vao("An");
        vao("Binh");
        sangPhong("An", an, "game");
        daGhiNhatKy.clear();

        phong.xuLy("An", "ở game");
        phong.xuLy("Binh", "ở chung");
        phong.xuLy("Binh", "lần nữa");

        assertEquals("Thống kê số tin: Binh 2, An 1", phong.thongKe());
        assertEquals(List.of("ở game", "ở chung", "lần nữa"),
                daGhiNhatKy.stream().map(TinNhan::noiDung).toList());
    }

    // --- Nhiều luồng ---

    @Test
    void nhieuNguoiCungJoinPhongMoiChiTaoMotPhong() throws InterruptedException {
        int soNguoi = 20;
        List<NoiGhi> nguoi = new ArrayList<>();
        for (int i = 0; i < soNguoi; i++) {
            nguoi.add(vao("K" + i));
        }
        List<Throwable> loi = Collections.synchronizedList(new ArrayList<>());
        List<Thread> luong = new ArrayList<>();
        for (int i = 0; i < soNguoi; i++) {
            NoiGhi n = nguoi.get(i);
            luong.add(new Thread(() -> {
                try {
                    phong.doiPhong(n.ten(), n, "moi");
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

        assertEquals(List.of(), loi);
        assertTrue(phong.nguoiDangO("K0").startsWith("Đang ở trong phòng (" + soNguoi + " người): "),
                phong.nguoiDangO("K0"));
    }
}
