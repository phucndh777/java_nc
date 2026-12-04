package de28.giaodien;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de28.mang.MayChuChat;
import de28.nghiepvu.PhongChat;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

// F13: điểm vào máy khách: đọc host, cổng rồi chạy MayKhachChat (F11).
@Timeout(30)
class ChayMayKhachTest {

    private static List<String> chay(String banPhim, String... args) {
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        ChayMayKhach.chay(args, new BufferedReader(new StringReader(banPhim)),
                new PrintStream(bo, true, StandardCharsets.UTF_8));
        return bo.toString(StandardCharsets.UTF_8).lines().toList();
    }

    private static int congTrong() throws IOException {
        try (ServerSocket tam = new ServerSocket(0)) {
            return tam.getLocalPort();
        }
    }

    @Test
    void congSaiThiBaoLoiCachDungVaKhongKetNoi() {
        List<String> manHinh = chay("", "localhost", "abc");

        assertEquals(List.of(
                "Lỗi: Cổng phải là số nguyên từ 1 đến 65535: abc",
                "Cách dùng: java -jar may-khach.jar [máy chủ] [cổng]   (mặc định: localhost 5000)"), manHinh);
    }

    @Test
    void hostVaCongDuocTruyenChoMayKhach() throws IOException {
        int cong = congTrong(); // không có máy chủ nào ở cổng này

        List<String> manHinh = chay("", "localhost", "" + cong);

        assertEquals(1, manHinh.size(), "" + manHinh);
        assertTrue(manHinh.get(0).startsWith("Không kết nối được tới máy chủ localhost:" + cong), manHinh.get(0));
    }

    @Test
    void chayVoiMayChuThat() throws Exception {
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

            List<String> manHinh = chay("An\n/quit\n", "localhost", "" + cong);

            assertEquals("Chào mừng An vào phòng!", manHinh.get(1), "" + manHinh);
            assertEquals("Tạm biệt!", manHinh.get(manHinh.size() - 1));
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
}
