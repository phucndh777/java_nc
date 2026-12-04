package de28.nghiepvu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de28.model.KetQua;
import de28.model.YeuCau;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

// F08: PhongChat.xuLy (một dòng khách gửi) và PhongChat.ra (khách rời phòng).
class PhongChatXuLyTest {

    /** Nơi nhận giả ghi lại mọi dòng nhận được; `chet` = khách đã mất kết nối. */
    private static final class NoiGhiLai implements NoiNhan {
        private final String ten;
        private final boolean chet;
        final List<String> daNhan = Collections.synchronizedList(new ArrayList<>());

        NoiGhiLai(String ten, boolean chet) {
            this.ten = ten;
            this.chet = chet;
        }

        @Override
        public String ten() {
            return ten;
        }

        @Override
        public boolean gui(String dong) {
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

    // --- xuLy ---

    @Test
    void tinChatDuocPhatChoMoiNguoi() {
        NoiGhiLai an = vaoPhong("An");
        NoiGhiLai binh = vaoPhong("Binh");

        assertEquals(new KetQua.ThanhCong<>(new YeuCau.GuiTin("xin chào")), phong.xuLy("An", "xin chào"));

        assertEquals(1, an.daNhan.size());
        assertTrue(an.daNhan.get(0).matches("\\[\\d\\d:\\d\\d\\] An: xin chào"), an.daNhan.get(0));
        assertEquals(an.daNhan, binh.daNhan);
    }

    @Test
    void tinChatDuocBoKhoangTrangHaiDau() {
        NoiGhiLai an = vaoPhong("An");
        phong.xuLy("An", "   chào   ");
        assertTrue(an.daNhan.get(0).endsWith("] An: chào"), an.daNhan.get(0));
    }

    @Test
    void tinChatDuocLuuVaoLichSu() {
        vaoPhong("An");
        phong.xuLy("An", "tin cũ");

        NoiGhiLai binh = vaoPhong("Binh");
        phong.chaoNguoiMoi("Binh", binh);

        assertTrue(binh.daNhan.get(0).endsWith("] An: tin cũ"), "" + binh.daNhan);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "/abc", "/who abc", "/quit", "/who", "/stats"})
    void dongKhongPhaiTinChatKhongPhatGi(String dong) {
        NoiGhiLai an = vaoPhong("An");
        phong.xuLy("An", dong);
        assertEquals(List.of(), an.daNhan);
    }

    @Test
    void lenhSaiTraThatBai() {
        vaoPhong("An");
        KetQua<YeuCau> kq = phong.xuLy("An", "/abc");
        assertTrue(assertInstanceOf(KetQua.ThatBai.class, kq).lyDo().contains("không tồn tại"));
    }

    @Test
    void quitTraYeuCauThoat() {
        vaoPhong("An");
        assertEquals(new KetQua.ThanhCong<>(new YeuCau.Thoat()), phong.xuLy("An", "/quit"));
    }

    @Test
    void tinDaiQuaTraThatBaiVaKhongPhat() {
        NoiGhiLai an = vaoPhong("An");
        assertInstanceOf(KetQua.ThatBai.class, phong.xuLy("An", "a".repeat(501)));
        assertEquals(List.of(), an.daNhan);
    }

    // --- ra ---

    @Test
    void raThiNguoiKhacNhanThongBaoVaTenDuocGiaiPhong() {
        NoiGhiLai an = vaoPhong("An");
        NoiGhiLai binh = vaoPhong("Binh");

        phong.ra("An", an);

        assertEquals(1, binh.daNhan.size());
        assertTrue(binh.daNhan.get(0).endsWith("*** An đã rời phòng"), binh.daNhan.get(0));
        assertEquals(List.of(), an.daNhan, "Người rời không nhận thông báo của chính mình");
        assertInstanceOf(KetQua.ThanhCong.class, phong.vao("An", new NoiGhiLai("An", false)));
    }

    @Test
    void khachChetDaBiGoVanCoThongBaoRaMotLan() {
        NoiGhiLai an = vaoPhong("An", true);
        NoiGhiLai binh = vaoPhong("Binh");
        phong.xuLy("Binh", "alo"); // phát tin: An gửi không được nên bị gỡ (F07)

        phong.ra("An", an);

        assertEquals(2, binh.daNhan.size(), "" + binh.daNhan);
        assertTrue(binh.daNhan.get(1).endsWith("*** An đã rời phòng"), binh.daNhan.get(1));
    }

    @Test
    void raCuaPhienCuKhongGoNguoiMoiCungTen() {
        NoiGhiLai anCu = vaoPhong("An", true);
        vaoPhong("Binh");
        phong.xuLy("Binh", "alo"); // An cũ bị gỡ vì đã chết
        NoiGhiLai anMoi = vaoPhong("An");

        phong.ra("An", anCu);

        assertInstanceOf(KetQua.ThatBai.class, phong.vao("An", new NoiGhiLai("An", false)),
                "An mới vẫn phải giữ tên");
        assertTrue(anMoi.daNhan.get(anMoi.daNhan.size() - 1).endsWith("*** An đã rời phòng"));
    }
}
