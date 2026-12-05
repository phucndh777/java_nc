package de28.nghiepvu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de28.model.KetQua;
import de28.model.TinNhan;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

// M01: tin riêng /w tên nội dung: chỉ người nhận và người gửi thấy; không vào lịch sử,
// thống kê hay nhật ký.
class PhongChatRiengTest {

    /** Nơi nhận ghi lại mọi dòng đã gửi tới nó; đặt conSong = false để giả khách đã mất kết nối. */
    private static final class NoiGhi implements NoiNhan {
        private final String ten;
        final List<String> daNhan = new ArrayList<>();
        boolean conSong = true;

        NoiGhi(String ten) {
            this.ten = ten;
        }

        @Override
        public String ten() {
            return ten;
        }

        @Override
        public boolean gui(String dong) {
            daNhan.add(dong);
            return conSong;
        }
    }

    private final List<TinNhan> daGhiNhatKy = new ArrayList<>();
    private final PhongChat phong = new PhongChat(daGhiNhatKy::add);

    private NoiGhi vao(String ten) {
        NoiGhi noi = new NoiGhi(ten);
        phong.vao(ten, noi);
        phong.chaoNguoiMoi(ten, noi);
        noi.daNhan.clear();
        return noi;
    }

    private static String dongCuoi(NoiGhi noi) {
        return noi.daNhan.get(noi.daNhan.size() - 1);
    }

    @Test
    void chiNguoiNhanVaNguoiGuiThayTinRieng() {
        NoiGhi an = vao("An");
        NoiGhi binh = vao("Binh");
        NoiGhi chi = vao("Chi");
        an.daNhan.clear();
        binh.daNhan.clear();

        KetQua<String> kq = phong.guiRieng("An", an, "Binh", "chào riêng");

        assertEquals(new KetQua.ThanhCong<>("Binh"), kq);
        assertEquals(1, binh.daNhan.size(), "" + binh.daNhan);
        assertTrue(dongCuoi(binh).endsWith("] (riêng) An → Binh: chào riêng"), dongCuoi(binh));
        assertEquals(binh.daNhan, an.daNhan, "Người gửi nhận đúng dòng như người nhận");
        assertEquals(List.of(), chi.daNhan);
    }

    @Test
    void tenNguoiNhanKhongPhanBietHoaThuongVaHienDungTenDaDat() {
        NoiGhi an = vao("An");
        NoiGhi binh = vao("Binh");
        binh.daNhan.clear();

        assertEquals(new KetQua.ThanhCong<>("Binh"), phong.guiRieng("An", an, "bINH", "ê"));
        assertTrue(dongCuoi(binh).endsWith("(riêng) An → Binh: ê"), dongCuoi(binh));
    }

    @Test
    void nguoiNhanKhongTonTaiThiThatBaiVaKhongAiNhan() {
        NoiGhi an = vao("An");

        assertEquals(new KetQua.ThatBai<>("Không có ai tên Dung trong phòng"),
                phong.guiRieng("An", an, "Dung", "có ai không"));
        assertEquals(List.of(), an.daNhan);
    }

    @Test
    void nguoiNhanDaRoiThiThatBai() {
        NoiGhi an = vao("An");
        NoiGhi binh = vao("Binh");
        phong.ra("Binh", binh);
        an.daNhan.clear();

        assertEquals(new KetQua.ThatBai<>("Không có ai tên Binh trong phòng"),
                phong.guiRieng("An", an, "Binh", "còn đó không"));
        assertEquals(List.of(), an.daNhan);
    }

    @Test
    void nguoiNhanMatKetNoiThiThatBaiVaBiGoKhoiPhong() {
        NoiGhi an = vao("An");
        NoiGhi binh = vao("Binh");
        binh.conSong = false;
        an.daNhan.clear();

        assertEquals(new KetQua.ThatBai<>("Không có ai tên Binh trong phòng"),
                phong.guiRieng("An", an, "Binh", "alo"));
        assertEquals(List.of(), an.daNhan, "Không gửi bản sao khi người nhận không nhận được");
        assertEquals("Đang ở trong phòng (1 người): An", phong.nguoiDangO("An"));
    }

    @Test
    void guiChoChinhMinhThiThatBai() {
        NoiGhi an = vao("An");

        assertEquals(new KetQua.ThatBai<>("Không thể gửi tin riêng cho chính mình"),
                phong.guiRieng("An", an, "an", "tự nhắn"));
        assertEquals(List.of(), an.daNhan);
    }

    @Test
    void tinRiengKhongVaoLichSuThongKeVaNhatKy() {
        NoiGhi an = vao("An");
        vao("Binh");
        daGhiNhatKy.clear();

        phong.guiRieng("An", an, "Binh", "bí mật");
        NoiGhi chi = new NoiGhi("Chi");
        phong.vao("Chi", chi);
        phong.chaoNguoiMoi("Chi", chi);

        for (String dong : chi.daNhan) {
            assertTrue(!dong.contains("bí mật"), "Người mới không được thấy tin riêng: " + chi.daNhan);
        }
        assertEquals("Thống kê số tin: chưa có tin nào", phong.thongKe());
        for (TinNhan t : daGhiNhatKy) {
            assertTrue(!t.noiDung().contains("bí mật"), "Không ghi tin riêng vào nhật ký: " + daGhiNhatKy);
        }
    }
}
