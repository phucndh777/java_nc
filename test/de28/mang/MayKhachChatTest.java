package de28.mang;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de28.nghiepvu.PhongChat;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PipedReader;
import java.io.PipedWriter;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.StringReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

// F11: máy khách console; bàn phím và màn hình được thay bằng chuỗi để test.
@Timeout(30)
class MayKhachChatTest {

    private static final String MOI = "Nhập tên của bạn:";

    /** Chạy máy khách tới khi kết thúc; trả các dòng đã in ra màn hình. */
    private static List<String> chayKhach(int cong, BufferedReader banPhim) {
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        PrintStream manHinh = new PrintStream(bo, true, StandardCharsets.UTF_8);
        new MayKhachChat("localhost", cong).chay(banPhim, manHinh);
        return bo.toString(StandardCharsets.UTF_8).lines().toList();
    }

    private static List<String> chayKhach(int cong, String banPhim) {
        return chayKhach(cong, new BufferedReader(new StringReader(banPhim)));
    }

    private static int congTrong() throws IOException {
        try (ServerSocket tam = new ServerSocket(0)) {
            return tam.getLocalPort();
        }
    }

    private static void assertDuoi(String duoi, String dong) {
        assertTrue(dong.endsWith(duoi), "Mong đợi dòng kết thúc bằng [" + duoi + "] nhưng là: " + dong);
    }

    /** Chạy một máy chủ thật trong suốt khối `viec`, rồi tắt. */
    private interface ViecVoiCong {
        void chay(int cong) throws Exception;
    }

    private static void voiMayChuThat(ViecVoiCong viec) throws Exception {
        int cong = congTrong();
        MayChuChat mayChu = new MayChuChat(cong, new PhongChat(t -> { }));
        Thread luong = new Thread(() -> {
            try {
                mayChu.chay();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
        luong.start();
        try {
            choMayChuMo(cong);
            viec.chay(cong);
        } finally {
            mayChu.dung();
            luong.join(5000);
        }
    }

    private static void choMayChuMo(int cong) throws Exception {
        for (int lan = 0; lan < 100; lan++) {
            try (Socket thu = new Socket("localhost", cong)) {
                if (thu.isConnected()) {
                    return;
                }
            } catch (IOException e) {
                Thread.sleep(20);
            }
        }
        throw new IOException("Máy chủ thử không mở được cổng " + cong);
    }

    // --- Máy chủ chưa bật ---

    @Test
    void mayChuChuaBatThiBaoLoiRo() throws IOException {
        int cong = congTrong();

        List<String> manHinh = chayKhach(cong, "");

        assertEquals(1, manHinh.size(), "" + manHinh);
        assertTrue(manHinh.get(0).startsWith("Không kết nối được tới máy chủ localhost:" + cong), manHinh.get(0));
    }

    // --- Chat rồi /quit với máy chủ thật ---

    @Test
    void chatRoiQuitThiThoatEm() throws Exception {
        voiMayChuThat(cong -> {
            List<String> manHinh = chayKhach(cong, "An\nxin chào\n/quit\n");

            assertEquals(5, manHinh.size(), "" + manHinh);
            assertEquals(MOI, manHinh.get(0));
            assertEquals("Chào mừng An vào phòng!", manHinh.get(1));
            assertDuoi("*** An đã vào phòng", manHinh.get(2));
            assertDuoi("] An: xin chào", manHinh.get(3));
            assertEquals("Tạm biệt!", manHinh.get(4));

            // Phiên đã kết thúc hẳn: tên An được giải phóng cho người sau.
            List<String> lanSau = chayKhach(cong, "An\n/quit\n");
            assertEquals("Chào mừng An vào phòng!", lanSau.get(1));
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"/QUIT", "  /quit  ", "/Quit"})
    void quitKhongPhanBietHoaThuongVaKhoangTrang(String quit) throws Exception {
        voiMayChuThat(cong -> {
            List<String> manHinh = chayKhach(cong, "An\n" + quit + "\n");
            assertEquals("Tạm biệt!", manHinh.get(manHinh.size() - 1), "" + manHinh);
        });
    }

    @Test
    void quitKemThamSoKhongThoat() throws Exception {
        voiMayChuThat(cong -> {
            List<String> manHinh = chayKhach(cong, "An\n/quit ngay\n/quit\n");

            assertTrue(manHinh.contains("Lỗi: Lệnh /quit không nhận tham số"), "" + manHinh);
            assertEquals("Tạm biệt!", manHinh.get(manHinh.size() - 1));
        });
    }

    @Test
    void hetBanPhimThiCoiNhuQuit() throws Exception {
        voiMayChuThat(cong -> {
            List<String> manHinh = chayKhach(cong, "An\n");
            assertEquals("Tạm biệt!", manHinh.get(manHinh.size() - 1), "" + manHinh);
        });
    }

    // --- Máy chủ tắt giữa chừng ---

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void mayChuTatGiuaChungThiKhachKetThucSach(boolean reset) throws Exception {
        try (ServerSocket mayChuGia = new ServerSocket(0);
                PipedWriter goPhim = new PipedWriter();
                PipedReader banPhim = new PipedReader(goPhim)) {
            Thread luongMayChu = new Thread(() -> {
                try (Socket khach = mayChuGia.accept()) {
                    if (reset) {
                        // Tắt kiểu mất mạng (RST): khách gặp SocketException. Không gửi gì trước,
                        // vì khi nhận RST, hệ điều hành được phép bỏ dữ liệu khách chưa kịp đọc
                        // (trước đây gửi lời mời rồi RST nên test thỉnh thoảng đỏ trên Windows).
                        khach.setSoLinger(true, 0);
                    } else {
                        PrintWriter ra = new PrintWriter(
                                new OutputStreamWriter(khach.getOutputStream(), StandardCharsets.UTF_8), true);
                        ra.println(MOI);
                    }
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
            luongMayChu.start();

            // Bàn phím không bao giờ hết: người dùng chưa gõ gì mà máy chủ đã tắt.
            List<String> manHinh = chayKhach(mayChuGia.getLocalPort(), new BufferedReader(banPhim));

            List<String> mongDoi = reset
                    ? List.of("Máy chủ đã đóng kết nối.")
                    : List.of(MOI, "Máy chủ đã đóng kết nối.");
            assertEquals(mongDoi, manHinh);
            luongMayChu.join(5000);
        }
    }
}
