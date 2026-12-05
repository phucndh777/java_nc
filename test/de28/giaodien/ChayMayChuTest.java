package de28.giaodien;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

// F13: điểm vào máy chủ. Đường chạy bình thường (chặn tới Ctrl+C) được kiểm bằng tay với jar.
@Timeout(30)
class ChayMayChuTest {

    private static String chay(String... args) {
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        ChayMayChu.chay(args, new PrintStream(bo, true, StandardCharsets.UTF_8));
        return bo.toString(StandardCharsets.UTF_8);
    }

    @Test
    void congSaiThiBaoLoiCachDungVaKhongChay() {
        String manHinh = chay("abc");

        assertTrue(manHinh.contains("Lỗi: Cổng phải là số nguyên từ 1 đến 65535: abc"), manHinh);
        assertTrue(manHinh.contains("Cách dùng: java -jar may-chu.jar [cổng]"), manHinh);
    }

    @Test
    void congDangBiChiemThiBaoLoiRoKhongStackTrace() throws Exception {
        try (ServerSocket chiem = new ServerSocket(0)) {
            int cong = chiem.getLocalPort();

            String manHinh = chay("" + cong);

            assertTrue(manHinh.contains("Lỗi: Cổng " + cong + " đang bị chiếm"), manHinh);
            assertTrue(!manHinh.contains("Exception"), "Không in stack trace: " + manHinh);
        }
    }

    // --- F12: nạp lại nhật ký cũ khi bật máy chủ (cổng bị chiếm để chay() trả về ngay) ---

    private static String chayVoiNhatKy(Path tep) throws Exception {
        try (ServerSocket chiem = new ServerSocket(0)) {
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            ChayMayChu.chay(new String[] {"" + chiem.getLocalPort()},
                    new PrintStream(bo, true, StandardCharsets.UTF_8), tep);
            return bo.toString(StandardCharsets.UTF_8);
        }
    }

    @Test
    void nhatKyCuDuocNapVaBaoSoTin(@TempDir Path thuMuc) throws Exception {
        Path tep = thuMuc.resolve("nhat-ky-chat.csv");
        Files.writeString(tep, "thoiDiem,nguoiGui,loai,noiDung\n"
                + "2026-12-04T20:00,An,CHAT,một\n"
                + "2026-12-04T20:01,An,CHAT,hai\n", StandardCharsets.UTF_8);

        String manHinh = chayVoiNhatKy(tep);

        assertTrue(manHinh.contains("Đã nạp 2 tin từ nhật ký " + tep), manHinh);
    }

    @Test
    void chuaCoNhatKyThiKhongBaoGi(@TempDir Path thuMuc) throws Exception {
        String manHinh = chayVoiNhatKy(thuMuc.resolve("nhat-ky-chat.csv"));

        assertTrue(!manHinh.contains("nhật ký"), manHinh);
    }

    @Test
    void nhatKyHongThiBaoLoiVaVanChay(@TempDir Path thuMuc) throws Exception {
        Path tep = thuMuc.resolve("nhat-ky-chat.csv");
        Files.writeString(tep, "thoiDiem,nguoiGui,loai,noiDung\nrác\n", StandardCharsets.UTF_8);

        String manHinh = chayVoiNhatKy(tep);

        assertTrue(manHinh.contains("Lỗi: Không đọc được nhật ký cũ"), manHinh);
        assertTrue(manHinh.contains("thống kê bắt đầu từ 0"), manHinh);
        assertTrue(manHinh.contains("Đang mở máy chủ chat"), "Vẫn chạy tiếp: " + manHinh);
    }
}
