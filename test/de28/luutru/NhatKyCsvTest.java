package de28.luutru;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de28.model.LoaiTin;
import de28.model.TinNhan;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

// F12: ghi nhật ký chat ra CSV (thời điểm, người gửi, loại, nội dung) và đọc lại.
class NhatKyCsvTest {

    private static final LocalDateTime LUC = LocalDateTime.of(2026, 12, 5, 9, 30, 15);

    @TempDir
    Path thuMuc;

    private Path tep() {
        return thuMuc.resolve("nhat-ky-chat.csv");
    }

    private static TinNhan chat(String nguoi, String noiDung) {
        return new TinNhan(nguoi, noiDung, LUC, LoaiTin.CHAT);
    }

    private List<String> cacDong() throws IOException {
        return Files.readAllLines(tep(), StandardCharsets.UTF_8);
    }

    @Test
    void ghiRoiDocLaiDuMoiLoaiTin() throws Exception {
        NhatKyCsv nhatKy = new NhatKyCsv(tep());
        List<TinNhan> tin = List.of(
                new TinNhan("An", "An đã vào phòng", LUC, LoaiTin.VAO),
                chat("An", "xin chào"),
                new TinNhan("An", "An đã rời phòng", LUC.plusSeconds(1), LoaiTin.RA));
        for (TinNhan t : tin) {
            nhatKy.ghi(t);
        }

        assertEquals(tin, nhatKy.docLai());
    }

    @Test
    void dongDauLaTieuDeVaChiGhiMotLan() throws Exception {
        NhatKyCsv nhatKy = new NhatKyCsv(tep());
        nhatKy.ghi(chat("An", "một"));
        nhatKy.ghi(chat("Binh", "hai"));

        assertEquals(List.of(
                "thoiDiem,nguoiGui,loai,noiDung",
                "2026-12-05T09:30:15,An,CHAT,một",
                "2026-12-05T09:30:15,Binh,CHAT,hai"), cacDong());
    }

    @Test
    void lanChaySauGhiNoiTiepKhongGhiDeVaKhongLapTieuDe() throws Exception {
        new NhatKyCsv(tep()).ghi(chat("An", "lần một"));
        new NhatKyCsv(tep()).ghi(chat("An", "lần hai"));

        assertEquals(3, cacDong().size(), "" + cacDong());
        assertEquals(List.of(chat("An", "lần một"), chat("An", "lần hai")), new NhatKyCsv(tep()).docLai());
    }

    @Test
    void thuMucChuaCoThiTaoRa() throws Exception {
        Path sau = thuMuc.resolve("data").resolve("con").resolve("nhat-ky-chat.csv");
        NhatKyCsv nhatKy = new NhatKyCsv(sau);

        nhatKy.ghi(chat("An", "chào"));

        assertTrue(Files.exists(sau));
        assertEquals(List.of(chat("An", "chào")), nhatKy.docLai());
    }

    @Test
    void tepChuaCoThiDocLaiRong() throws Exception {
        assertEquals(List.of(), new NhatKyCsv(tep()).docLai());
    }

    @Test
    void noiDungCoDauPhayVaNgoacKepDuocThoatCsv() throws Exception {
        NhatKyCsv nhatKy = new NhatKyCsv(tep());
        TinNhan kho = chat("An", "chào, mọi người \"thân mến\"");

        nhatKy.ghi(kho);

        assertEquals("2026-12-05T09:30:15,An,CHAT,\"chào, mọi người \"\"thân mến\"\"\"", cacDong().get(1));
        assertEquals(List.of(kho), nhatKy.docLai());
    }

    @Test
    void noiDungCoXuongDongVanDocLaiDung() throws Exception {
        NhatKyCsv nhatKy = new NhatKyCsv(tep());
        TinNhan haiDong = chat("An", "dòng một\ndòng hai");
        nhatKy.ghi(haiDong);
        nhatKy.ghi(chat("Binh", "sau"));

        assertEquals(List.of(haiDong, chat("Binh", "sau")), nhatKy.docLai());
    }

    @Test
    void nhieuLuongGhiCungLucKhongMatHayVoDong() throws Exception {
        NhatKyCsv nhatKy = new NhatKyCsv(tep());
        List<Thread> luong = new ArrayList<>();
        List<Throwable> loi = java.util.Collections.synchronizedList(new ArrayList<>());
        for (int i = 0; i < 8; i++) {
            String nguoi = "K" + i;
            luong.add(new Thread(() -> {
                for (int j = 0; j < 100; j++) {
                    try {
                        nhatKy.ghi(chat(nguoi, "tin, số " + j));
                    } catch (LuuTruException e) {
                        loi.add(e);
                    }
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
        assertEquals(800, nhatKy.docLai().size());
        assertEquals(801, cacDong().size());
    }

    @Test
    void tepHongThiBaoLuuTruExceptionKemSoDong() throws Exception {
        Files.writeString(tep(), "thoiDiem,nguoiGui,loai,noiDung\n"
                + "2026-12-05T09:30:15,An,CHAT,tốt\n"
                + "không phải thời điểm,An,CHAT,hỏng\n", StandardCharsets.UTF_8);

        LuuTruException loi = assertThrows(LuuTruException.class, () -> new NhatKyCsv(tep()).docLai());
        assertTrue(loi.getMessage().contains("dòng 3"), loi.getMessage());
    }

    @Test
    void dongThieuCotThiBaoLuuTruException() throws Exception {
        Files.writeString(tep(), "thoiDiem,nguoiGui,loai,noiDung\n2026-12-05T09:30:15,An,CHAT\n",
                StandardCharsets.UTF_8);

        assertThrows(LuuTruException.class, () -> new NhatKyCsv(tep()).docLai());
    }

    @Test
    void khongGhiDuocThiBaoLuuTruException() throws Exception {
        Path laThuMuc = Files.createDirectory(thuMuc.resolve("la-thu-muc.csv"));

        LuuTruException loi = assertThrows(LuuTruException.class,
                () -> new NhatKyCsv(laThuMuc).ghi(chat("An", "chào")));
        assertTrue(loi.getMessage().contains("la-thu-muc.csv"), loi.getMessage());
    }
}
