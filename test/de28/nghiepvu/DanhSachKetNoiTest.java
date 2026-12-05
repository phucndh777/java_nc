package de28.nghiepvu;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de28.model.KetQua;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

// F05: danh sách kết nối an toàn luồng, tên -> nơi nhận.
class DanhSachKetNoiTest {

    /** Nơi nhận giả: không cần socket. */
    private record NoiGia(String ten) implements NoiNhan {
        @Override
        public boolean gui(String dong) {
            return true;
        }
    }

    private final DanhSachKetNoi ds = new DanhSachKetNoi();

    private void dangKyThanhCong(String ten) {
        assertEquals(new KetQua.ThanhCong<>(ten), ds.dangKy(ten, new NoiGia(ten)));
    }

    // --- Thêm ---

    @Test
    void danhSachMoiTaoRong() {
        assertEquals(List.of(), ds.danhSachTen());
        assertTrue(ds.tatCa().isEmpty());
    }

    @Test
    void dangKyTenMoiThanhCongVaCoTrongDanhSach() {
        NoiGia an = new NoiGia("An");
        assertEquals(new KetQua.ThanhCong<>("An"), ds.dangKy("An", an));
        assertEquals(List.of("An"), ds.danhSachTen());
        assertEquals(List.of(an), List.copyOf(ds.tatCa()));
    }

    @Test
    void dangKyTenDaCoBiTuChoiVaNguoiCuVanGiuCho() {
        NoiGia anCu = new NoiGia("An");
        ds.dangKy("An", anCu);

        KetQua<String> kq = ds.dangKy("An", new NoiGia("An"));

        String lyDo = assertInstanceOf(KetQua.ThatBai.class, kq).lyDo();
        assertTrue(lyDo.contains("đã có người dùng"), lyDo);
        assertEquals(List.of(anCu), List.copyOf(ds.tatCa()));
    }

    @Test
    void tenKhacHoaThuongVanTinhLaTrung() {
        dangKyThanhCong("An");
        assertInstanceOf(KetQua.ThatBai.class, ds.dangKy("an", new NoiGia("an")));
        assertInstanceOf(KetQua.ThatBai.class, ds.dangKy("AN", new NoiGia("AN")));
        assertEquals(List.of("An"), ds.danhSachTen(), "Hiển thị đúng chữ người đầu tiên đã gõ");
    }

    // --- Xoá ---

    @Test
    void xoaRoiDangKyLaiTenDoDuoc() {
        dangKyThanhCong("An");
        ds.xoa("An");
        assertEquals(List.of(), ds.danhSachTen());
        dangKyThanhCong("An");
    }

    @Test
    void xoaKhongPhanBietHoaThuong() {
        dangKyThanhCong("An");
        ds.xoa("an");
        assertEquals(List.of(), ds.danhSachTen());
    }

    @Test
    void xoaTenKhongCoThiKhongLamGi() {
        dangKyThanhCong("An");
        assertDoesNotThrow(() -> ds.xoa("Binh"));
        assertEquals(List.of("An"), ds.danhSachTen());
    }

    @Test
    void xoaTrenDanhSachRongKhongLoi() {
        assertDoesNotThrow(() -> ds.xoa("An"));
    }

    // --- Xoá theo nơi nhận (F07: gỡ khách đã chết) ---

    @Test
    void xoaNoiGoDungNguoiDo() {
        NoiGia an = new NoiGia("An");
        ds.dangKy("An", an);
        dangKyThanhCong("Binh");
        ds.xoaNoi(an);
        assertEquals(List.of("Binh"), ds.danhSachTen());
    }

    @Test
    void xoaNoiCuKhongGoNguoiMoiCungTen() {
        NoiGia anCu = new NoiGia("An");
        NoiGia anMoi = new NoiGia("An");
        ds.dangKy("An", anCu);
        ds.xoa("An");
        ds.dangKy("An", anMoi);

        ds.xoaNoi(anCu);

        assertEquals(List.of(anMoi), List.copyOf(ds.tatCa()));
    }

    @Test
    void xoaNoiKhongCoThiKhongLamGi() {
        dangKyThanhCong("An");
        assertDoesNotThrow(() -> ds.xoaNoi(new NoiGia("Binh")));
        assertEquals(List.of("An"), ds.danhSachTen());
    }

    // --- Tìm theo tên (M01: tin riêng) ---

    @Test
    void timKhongPhanBietHoaThuongTraTenHienThiVaNoiNhan() {
        NoiGia binh = new NoiGia("Binh");
        ds.dangKy("Binh", binh);

        assertEquals(new KetQua.ThanhCong<>(new DanhSachKetNoi.KetNoi("Binh", binh)), ds.tim("bINH"));
    }

    @Test
    void timTenKhongCoThiThatBai() {
        dangKyThanhCong("An");
        assertEquals(new KetQua.ThatBai<>("Không có ai tên Dung trong phòng"), ds.tim("Dung"));
    }

    @Test
    void timNguoiDaRoiThiThatBai() {
        NoiGia binh = new NoiGia("Binh");
        ds.dangKy("Binh", binh);
        ds.xoaNoi(binh);
        assertInstanceOf(KetQua.ThatBai.class, ds.tim("Binh"));
    }

    // --- Lấy danh sách ---

    @Test
    void danhSachTenSapXepAzKhongPhanBietHoaThuong() {
        dangKyThanhCong("Cuong");
        dangKyThanhCong("binh");
        dangKyThanhCong("An");
        assertEquals(List.of("An", "binh", "Cuong"), ds.danhSachTen());
    }

    @Test
    void danhSachTenLaBanChupKhongDoiTheoNguoiVaoSau() {
        dangKyThanhCong("An");
        List<String> truoc = ds.danhSachTen();
        dangKyThanhCong("Binh");
        assertEquals(List.of("An"), truoc);
    }

    @Test
    void duyetTatCaTrongKhiCoNguoiVaoRaKhongLoi() {
        for (int i = 0; i < 10; i++) {
            dangKyThanhCong("Khach" + i);
        }
        assertDoesNotThrow(() -> {
            int i = 0;
            for (NoiNhan noi : ds.tatCa()) {
                noi.gui("xin chào");
                ds.xoa("Khach" + i);
                dangKyThanhCong("Moi" + i);
                i++;
            }
        });
    }

    // --- Nhiều luồng ---

    @Test
    void nhieuLuongCungThemKhongMatNguoi() throws InterruptedException {
        int soLuong = 8;
        int moiLuong = 200;
        List<Thread> luong = new ArrayList<>();
        for (int t = 0; t < soLuong; t++) {
            int so = t;
            luong.add(new Thread(() -> {
                for (int i = 0; i < moiLuong; i++) {
                    String ten = "L" + so + "_" + i;
                    ds.dangKy(ten, new NoiGia(ten));
                }
            }));
        }
        chayVaCho(luong);

        assertEquals(soLuong * moiLuong, ds.danhSachTen().size());
        assertEquals(soLuong * moiLuong, ds.tatCa().size());
    }

    @Test
    void nhieuLuongCungDangKyMotTenChiMotNguoiDuoc() throws InterruptedException {
        AtomicInteger soThanhCong = new AtomicInteger();
        List<Thread> luong = new ArrayList<>();
        for (int t = 0; t < 16; t++) {
            luong.add(new Thread(() -> {
                if (ds.dangKy("An", new NoiGia("An")) instanceof KetQua.ThanhCong<String>) {
                    soThanhCong.incrementAndGet();
                }
            }));
        }
        chayVaCho(luong);

        assertEquals(1, soThanhCong.get());
        assertEquals(List.of("An"), ds.danhSachTen());
    }

    @Test
    void nhieuLuongCungThemRoiXoaCuoiCungRong() throws InterruptedException {
        List<Thread> luong = new ArrayList<>();
        for (int t = 0; t < 8; t++) {
            int so = t;
            luong.add(new Thread(() -> {
                for (int i = 0; i < 200; i++) {
                    String ten = "L" + so + "_" + i;
                    ds.dangKy(ten, new NoiGia(ten));
                    ds.xoa(ten);
                }
            }));
        }
        chayVaCho(luong);

        assertEquals(List.of(), ds.danhSachTen());
    }

    private static void chayVaCho(List<Thread> luong) throws InterruptedException {
        for (Thread t : luong) {
            t.start();
        }
        for (Thread t : luong) {
            t.join();
        }
    }
}
