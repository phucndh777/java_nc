package de28.mang;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;

import de28.model.KetQua;
import de28.nghiepvu.NoiNhan;
import de28.nghiepvu.PhongChat;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.List;
import org.junit.jupiter.api.Test;

// F04: vòng hỏi tên của PhienKhach, thử bằng chuỗi thay cho socket.
class PhienKhachHoiTenTest {

    private static final String MOI = "Nhập tên của bạn:";

    private record NoiGia(String ten) implements NoiNhan {
        @Override
        public boolean gui(String dong) {
            return true;
        }
    }

    private final PhongChat phong = new PhongChat(t -> { });
    private final PhienKhach phien = new PhienKhach(null, phong);
    private final StringWriter daGui = new StringWriter();

    /** Khách lần lượt gõ các dòng trong `khachGo` rồi ngắt kết nối. */
    private KetQua<String> hoiTen(String khachGo) throws IOException {
        BufferedReader vao = new BufferedReader(new StringReader(khachGo));
        PrintWriter ra = new PrintWriter(daGui, true);
        return phien.hoiTen(vao, ra);
    }

    private List<String> cacDongDaGui() {
        return daGui.toString().lines().toList();
    }

    @Test
    void tenDungNgayLanDau() throws IOException {
        assertEquals(new KetQua.ThanhCong<>("An"), hoiTen("An\n"));
        assertEquals(List.of(MOI, "Chào mừng An vào phòng!"), cacDongDaGui());
        assertEquals("An", phien.ten());
    }

    @Test
    void tenSaiThiBaoLoiVaHoiLai() throws IOException {
        assertEquals(new KetQua.ThanhCong<>("An"), hoiTen("\nAn Binh\nAn\n"));
        assertEquals(List.of(
                MOI, "Lỗi: Tên không được để trống",
                MOI, "Lỗi: Tên chỉ gồm chữ, số và dấu _",
                MOI, "Chào mừng An vào phòng!"), cacDongDaGui());
    }

    @Test
    void tenDaCoNguoiDungThiHoiLai() throws IOException {
        phong.vao("An", new NoiGia("An"));
        assertEquals(new KetQua.ThanhCong<>("Binh"), hoiTen("an\nBinh\n"));
        assertEquals(List.of(
                MOI, "Lỗi: Tên an đã có người dùng",
                MOI, "Chào mừng Binh vào phòng!"), cacDongDaGui());
    }

    @Test
    void ngatKetNoiKhiChuaGoGiThiThatBai() throws IOException {
        assertInstanceOf(KetQua.ThatBai.class, hoiTen(""));
        assertEquals(List.of(MOI), cacDongDaGui());
    }

    @Test
    void ngatKetNoiSauKhiGoSaiThiThatBai() throws IOException {
        assertInstanceOf(KetQua.ThatBai.class, hoiTen("An Binh\n"));
        assertEquals(List.of(MOI, "Lỗi: Tên chỉ gồm chữ, số và dấu _", MOI), cacDongDaGui());
    }

    // F13 (lỗi tìm thấy khi chạy jar): gõ /quit lúc đang hỏi tên thì thôi hỏi, không coi là tên sai.

    @Test
    void quitKhiDangHoiTenThiThatBaiVaKhongHoiTiep() throws IOException {
        assertInstanceOf(KetQua.ThatBai.class, hoiTen("/quit\nAn\n"));
        assertEquals(List.of(MOI), cacDongDaGui());
        assertNull(phien.ten(), "Không được vào phòng với tên gõ sau /quit");
    }

    @Test
    void quitKhongPhanBietHoaThuongVaBoKhoangTrang() throws IOException {
        assertInstanceOf(KetQua.ThatBai.class, hoiTen("  /QUIT \n"));
        assertEquals(List.of(MOI), cacDongDaGui());
    }

    @Test
    void quitSauKhiGoSaiTenThiThatBai() throws IOException {
        assertInstanceOf(KetQua.ThatBai.class, hoiTen("An Binh\n/quit\n"));
        assertEquals(List.of(MOI, "Lỗi: Tên chỉ gồm chữ, số và dấu _", MOI), cacDongDaGui());
    }
}
