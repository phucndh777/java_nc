package de28.giaodien;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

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
}
