package de28.nghiepvu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de28.model.LoaiTin;
import de28.model.TinNhan;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

// F06: lịch sử 20 tin CHAT gần nhất cho người mới vào.
class LichSuTinTest {

    private static final LocalDateTime LUC = LocalDateTime.of(2026, 12, 4, 9, 0);

    private final LichSuTin lichSu = new LichSuTin(20);

    private static TinNhan chat(int so) {
        return new TinNhan("An", "tin " + so, LUC, LoaiTin.CHAT);
    }

    /** Thêm các tin chat từ 1 tới n. */
    private void themTu1Den(int n) {
        for (int i = 1; i <= n; i++) {
            lichSu.them(chat(i));
        }
    }

    private static List<TinNhan> chatTu(int dau, int cuoi) {
        List<TinNhan> ds = new ArrayList<>();
        for (int i = dau; i <= cuoi; i++) {
            ds.add(chat(i));
        }
        return ds;
    }

    // --- Giới hạn ---

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void gioiHanKhongDuongBiTuChoi(int gioiHan) {
        assertThrows(IllegalArgumentException.class, () -> new LichSuTin(gioiHan));
    }

    @Test
    void chuaCoTinNaoThiBanSaoRong() {
        assertEquals(List.of(), lichSu.banSao());
    }

    @Test
    void giuDungThuTuCuTruocMoiSau() {
        themTu1Den(3);
        assertEquals(chatTu(1, 3), lichSu.banSao());
    }

    @Test
    void dungHaiMuoiTinThiGiuDuCa20() {
        themTu1Den(20);
        assertEquals(chatTu(1, 20), lichSu.banSao());
    }

    @Test
    void tinThu21DayTinCuNhatRa() {
        themTu1Den(21);
        assertEquals(chatTu(2, 21), lichSu.banSao());
    }

    @Test
    void themNhieuTinChiConDung20TinCuoi() {
        themTu1Den(50);
        assertEquals(chatTu(31, 50), lichSu.banSao());
    }

    // --- Chỉ lưu tin CHAT ---

    @ParameterizedTest
    @EnumSource(value = LoaiTin.class, names = {"VAO", "RA", "HE_THONG"})
    void tinKhongPhaiChatKhongDuocLuu(LoaiTin loai) {
        lichSu.them(new TinNhan("An", "An đã vào phòng", LUC, loai));
        assertEquals(List.of(), lichSu.banSao());
    }

    @Test
    void tinVaoRaKhongDayTinChatRa() {
        themTu1Den(20);
        lichSu.them(new TinNhan("Binh", "Binh đã vào phòng", LUC, LoaiTin.VAO));
        lichSu.them(new TinNhan("Binh", "Binh đã rời phòng", LUC, LoaiTin.RA));
        assertEquals(chatTu(1, 20), lichSu.banSao());
    }

    // --- Bản sao ---

    @Test
    void banSaoKhongDoiKhiCoTinMoi() {
        themTu1Den(2);
        List<TinNhan> truoc = lichSu.banSao();
        lichSu.them(chat(3));
        assertEquals(chatTu(1, 2), truoc);
    }

    // --- Nhiều luồng ---

    @Test
    void nhieuLuongCungThemVaChepKhongLoiVaKhongVuot20() throws InterruptedException {
        List<Throwable> loi = Collections.synchronizedList(new ArrayList<>());
        List<Thread> luong = new ArrayList<>();
        for (int t = 0; t < 8; t++) {
            luong.add(new Thread(() -> {
                try {
                    for (int i = 0; i < 2000; i++) {
                        lichSu.them(chat(i));
                        int kichThuoc = lichSu.banSao().size();
                        if (kichThuoc > 20) {
                            throw new AssertionError("Bản sao có " + kichThuoc + " tin");
                        }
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

        assertTrue(loi.isEmpty(), "Có lỗi khi nhiều luồng dùng chung: " + loi);
        assertEquals(20, lichSu.banSao().size());
    }
}
