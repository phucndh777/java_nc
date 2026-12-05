package de28.nghiepvu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de28.model.KetQua;
import de28.model.YeuCau;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

// F03: phân tích một dòng khách gửi thành YeuCau theo bảng lệnh giao thức (docs/giao-thuc.md).
class BoPhanTichLenhTest {

    private final BoPhanTichLenh bo = new BoPhanTichLenh();

    private YeuCau thanhCong(String dong) {
        KetQua<YeuCau> kq = bo.phanTich(dong);
        return (YeuCau) assertInstanceOf(KetQua.ThanhCong.class, kq, "Mong đợi ThanhCong cho: " + dong).giaTri();
    }

    private String lyDoThatBai(String dong) {
        KetQua<YeuCau> kq = bo.phanTich(dong);
        return assertInstanceOf(KetQua.ThatBai.class, kq, "Mong đợi ThatBai cho: " + dong).lyDo();
    }

    // --- Tin chat ---

    @Test
    void dongThuongLaTinChat() {
        assertEquals(new YeuCau.GuiTin("xin chào mọi người"), thanhCong("xin chào mọi người"));
    }

    @Test
    void tinChatBoKhoangTrangHaiDau() {
        assertEquals(new YeuCau.GuiTin("xin chào"), thanhCong("   xin chào  "));
    }

    @Test
    void tinChatCoDauGachCheoOGiuaVanLaTin() {
        assertEquals(new YeuCau.GuiTin("1/2 lớp đã vào"), thanhCong("1/2 lớp đã vào"));
    }

    @Test
    void tinChatDungBang500KyTuDuocNhan() {
        String dung500 = "a".repeat(500);
        assertEquals(new YeuCau.GuiTin(dung500), thanhCong(dung500));
    }

    @Test
    void tinChat501KyTuBiTuChoi() {
        String lyDo = lyDoThatBai("a".repeat(501));
        assertTrue(lyDo.contains("500"), "Lý do nên nêu giới hạn 500 ký tự: " + lyDo);
    }

    // --- M01: tin riêng /w tên nội dung ---

    @Test
    void lenhWTachTenVaNoiDung() {
        assertEquals(new YeuCau.GuiRieng("Binh", "chào bạn, khoẻ không?"), thanhCong("/w Binh chào bạn, khoẻ không?"));
    }

    @Test
    void lenhWKhongPhanBietHoaThuongVaBoKhoangTrangThua() {
        assertEquals(new YeuCau.GuiRieng("Binh", "chào   bạn"), thanhCong("  /W   Binh    chào   bạn  "));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/w", "/w   ", "/w Binh", "/w Binh    "})
    void lenhWThieuTenHoacNoiDungBaoCachDung(String dong) {
        assertEquals("Cách dùng: /w tên nội dung", lyDoThatBai(dong));
    }

    @Test
    void tinRiengQua500KyTuBiTuChoi() {
        String lyDo = lyDoThatBai("/w Binh " + "a".repeat(501));
        assertTrue(lyDo.contains("500"), lyDo);
    }

    @Test
    void tinRiengDungBang500KyTuDuocNhan() {
        assertEquals(new YeuCau.GuiRieng("Binh", "a".repeat(500)), thanhCong("/w Binh " + "a".repeat(500)));
    }

    // --- M02: /join tên-phòng ---

    @ParameterizedTest
    @ValueSource(strings = {"/join game", "/JOIN game", "  /Join   game  "})
    void lenhJoinLayTenPhong(String dong) {
        assertEquals(new YeuCau.Join("game"), thanhCong(dong));
    }

    @Test
    void lenhJoinGiuNguyenPhanSauDeTangNghiepVuKiemTenPhong() {
        assertEquals(new YeuCau.Join("a  b"), thanhCong("/join a  b"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/join", "/JOIN", "/join    "})
    void lenhJoinThieuTenPhongBaoCachDung(String dong) {
        assertEquals("Cách dùng: /join tên-phòng", lyDoThatBai(dong));
    }

    @Test
    void lenhJoinxKhongTonTai() {
        assertTrue(lyDoThatBai("/joinx game").contains("không tồn tại"));
    }

    // --- Dòng rỗng ---

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   ", "\t"})
    void dongRongHoacChiKhoangTrangLaBoQua(String dong) {
        assertEquals(new YeuCau.BoQua(), thanhCong(dong));
    }

    // --- Lệnh hợp lệ, không phân biệt hoa thường, thừa khoảng trắng ---

    @ParameterizedTest
    @ValueSource(strings = {"/who", "/WHO", "/Who", "  /who  "})
    void lenhWho(String dong) {
        assertEquals(new YeuCau.Who(), thanhCong(dong));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/stats", "/STATS", " /stats "})
    void lenhStats(String dong) {
        assertEquals(new YeuCau.Stats(), thanhCong(dong));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/quit", "/QUIT", "/Quit "})
    void lenhQuit(String dong) {
        assertEquals(new YeuCau.Thoat(), thanhCong(dong));
    }

    // --- Lệnh sai: trả ThatBai, không ném ngoại lệ ---

    @ParameterizedTest
    @ValueSource(strings = {"/abc", "/", "/ who", "/xin chào mọi người", "/whoami"})
    void lenhKhongTonTaiTraThatBai(String dong) {
        String lyDo = lyDoThatBai(dong);
        assertTrue(lyDo.contains("không tồn tại"), "Lý do nên nói lệnh không tồn tại: " + lyDo);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/who abc", "/stats 1", "/quit ngay", "/WHO   x"})
    void lenhKhongNhanThamSoMaBiGoThemTraThatBai(String dong) {
        String lyDo = lyDoThatBai(dong);
        assertTrue(lyDo.contains("không nhận tham số"), "Lý do nên nói lệnh không nhận tham số: " + lyDo);
    }
}
