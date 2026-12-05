package de28.mang;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de28.nghiepvu.PhongChat;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ConnectException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

// F08: máy chủ thật trên một cổng trống, khách thật kết nối bằng socket (UTF-8).
@Timeout(30)
class MayChuChatTest {

    private static final String MOI = "Nhập tên của bạn:";

    /** Một khách thử: socket thật, đọc/ghi UTF-8, đợi tối đa 5 giây mỗi dòng. */
    private static final class KhachThu implements AutoCloseable {
        private final Socket socket;
        private final BufferedReader vao;
        private final PrintWriter ra;

        KhachThu(Socket socket) throws IOException {
            this.socket = socket;
            socket.setSoTimeout(5000);
            vao = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            ra = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
        }

        String doc() throws IOException {
            return vao.readLine();
        }

        void gui(String dong) {
            ra.println(dong);
        }

        @Override
        public void close() throws IOException {
            socket.close();
        }

        /** Đóng kiểu "reset" (RST) như mất mạng: phía máy chủ gặp SocketException thay vì readLine() trả null. */
        void dongReset() throws IOException {
            socket.setSoLinger(true, 0);
            socket.close();
        }
    }

    private int cong;
    private MayChuChat mayChu;
    private Thread luongMayChu;
    private final List<Throwable> loiMayChu = Collections.synchronizedList(new ArrayList<>());
    private final List<KhachThu> khach = new ArrayList<>();

    @BeforeEach
    void batMayChu() throws IOException {
        try (ServerSocket tam = new ServerSocket(0)) {
            cong = tam.getLocalPort();
        }
        mayChu = new MayChuChat(cong, new PhongChat(t -> { }));
        luongMayChu = new Thread(() -> {
            try {
                mayChu.chay();
            } catch (Throwable e) {
                loiMayChu.add(e);
            }
        });
        luongMayChu.start();
    }

    @AfterEach
    void tatMayChu() throws Exception {
        for (KhachThu k : khach) {
            k.close();
        }
        mayChu.dung();
        luongMayChu.join(5000);
    }

    /** Kết nối tới máy chủ; thử lại vài lần vì máy chủ có thể chưa kịp mở cổng. */
    private KhachThu ketNoi() throws Exception {
        for (int lan = 0; ; lan++) {
            try {
                KhachThu k = new KhachThu(new Socket("localhost", cong));
                khach.add(k);
                return k;
            } catch (ConnectException e) {
                if (lan >= 100) {
                    throw e;
                }
                Thread.sleep(20);
            }
        }
    }

    /** Kết nối, đặt tên, đọc hết dòng chào và thông báo vào (khi lịch sử rỗng). */
    private KhachThu vaoPhong(String ten) throws Exception {
        KhachThu k = ketNoi();
        assertEquals(MOI, k.doc());
        k.gui(ten);
        assertEquals("Chào mừng " + ten + " vào phòng!", k.doc());
        assertDuoi("*** " + ten + " đã vào phòng", k.doc());
        return k;
    }

    private static void assertDuoi(String duoi, String dong) {
        assertTrue(dong != null && dong.endsWith(duoi), "Mong đợi dòng kết thúc bằng [" + duoi + "] nhưng là: " + dong);
    }

    // --- Chat giữa nhiều khách ---

    @Test
    void haiKhachChatVoiNhau() throws Exception {
        KhachThu an = vaoPhong("An");
        KhachThu binh = vaoPhong("Binh");
        assertDuoi("*** Binh đã vào phòng", an.doc());

        an.gui("xin chào mọi người");

        assertDuoi("] An: xin chào mọi người", an.doc());
        assertDuoi("] An: xin chào mọi người", binh.doc());
    }

    @Test
    void nguoiMoiNhanLichSuTruocThongBaoVao() throws Exception {
        KhachThu an = vaoPhong("An");
        an.gui("một");
        an.doc();
        an.gui("hai");
        an.doc();

        KhachThu binh = ketNoi();
        assertEquals(MOI, binh.doc());
        binh.gui("Binh");
        assertEquals("Chào mừng Binh vào phòng!", binh.doc());
        assertDuoi("] An: một", binh.doc());
        assertDuoi("] An: hai", binh.doc());
        assertDuoi("*** Binh đã vào phòng", binh.doc());
    }

    @Test
    void namKhachCungChatKhongMatTin() throws Exception {
        List<KhachThu> ds = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            KhachThu moi = vaoPhong("K" + i);
            for (KhachThu cu : ds) {
                assertDuoi("*** K" + i + " đã vào phòng", cu.doc());
            }
            ds.add(moi);
        }

        List<Thread> luong = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            KhachThu k = ds.get(i);
            luong.add(new Thread(() -> {
                for (int j = 0; j < 20; j++) {
                    k.gui("tin " + j);
                }
            }));
        }
        for (Thread t : luong) {
            t.start();
        }
        for (Thread t : luong) {
            t.join();
        }

        for (KhachThu k : ds) {
            Map<String, Integer> demTheoNguoi = new HashMap<>();
            for (int n = 0; n < 100; n++) {
                String dong = k.doc();
                String nguoi = dong.substring(dong.indexOf("] ") + 2, dong.indexOf(':', dong.indexOf("] ")));
                demTheoNguoi.merge(nguoi, 1, Integer::sum);
            }
            assertEquals(Map.of("K0", 20, "K1", 20, "K2", 20, "K3", 20, "K4", 20), demTheoNguoi);
        }
    }

    // --- Rời phòng ---

    @Test
    void quitThongBaoRaVaDongKetNoi() throws Exception {
        KhachThu an = vaoPhong("An");
        KhachThu binh = vaoPhong("Binh");
        an.doc();

        an.gui("/quit");

        assertDuoi("*** An đã rời phòng", binh.doc());
        assertNull(an.doc(), "Máy chủ phải đóng kết nối của An");
    }

    @Test
    void dongDotNgotVanThongBaoRaVaGiaiPhongTen() throws Exception {
        KhachThu an = vaoPhong("An");
        KhachThu binh = vaoPhong("Binh");
        an.doc();

        an.close();

        assertDuoi("*** An đã rời phòng", binh.doc());
        vaoPhong("An");
        assertDuoi("*** An đã vào phòng", binh.doc());
    }

    @Test
    void matMangDotNgotSocketExceptionVanThongBaoRa() throws Exception {
        KhachThu an = vaoPhong("An");
        KhachThu binh = vaoPhong("Binh");
        an.doc();

        an.dongReset();

        assertDuoi("*** An đã rời phòng", binh.doc());
        vaoPhong("An");
        assertDuoi("*** An đã vào phòng", binh.doc());
    }

    @Test
    void thongBaoRaChiMotLan() throws Exception {
        KhachThu an = vaoPhong("An");
        KhachThu binh = vaoPhong("Binh");
        an.doc();

        an.gui("/quit");
        assertDuoi("*** An đã rời phòng", binh.doc());
        Thread.sleep(200);

        binh.gui("còn mình mình");
        assertDuoi("] Binh: còn mình mình", binh.doc());
    }

    @Test
    void roiKhiChuaDatTenKhongThongBaoRa() throws Exception {
        KhachThu binh = vaoPhong("Binh");
        KhachThu la = ketNoi();
        assertEquals(MOI, la.doc());

        la.close();
        Thread.sleep(200);

        binh.gui("có ai không");
        assertDuoi("] Binh: có ai không", binh.doc());
    }

    // --- Lỗi của khách: báo lỗi, giữ kết nối ---

    @Test
    void lenhSaiBaoLoiVaGiuKetNoi() throws Exception {
        KhachThu an = vaoPhong("An");

        an.gui("/abc");
        assertEquals("Lỗi: Lệnh không tồn tại: /abc", an.doc());

        an.gui("vẫn ở đây");
        assertDuoi("] An: vẫn ở đây", an.doc());
    }

    // --- F09: /who ---

    @Test
    void whoChiTraLoiNguoiHoi() throws Exception {
        KhachThu an = vaoPhong("An");
        KhachThu binh = vaoPhong("Binh");
        assertDuoi("*** Binh đã vào phòng", an.doc());

        binh.gui("/WHO");
        assertEquals("Đang ở trong phòng (2 người): An, Binh", binh.doc());

        // An không nhận dòng /who: dòng tiếp theo của An là tin chat này.
        an.gui("tiếp");
        assertDuoi("] An: tiếp", an.doc());
    }

    @Test
    void whoKemThamSoBaoLoi() throws Exception {
        KhachThu an = vaoPhong("An");

        an.gui("/who abc");
        assertEquals("Lỗi: Lệnh /who không nhận tham số", an.doc());
    }

    // --- F10: /stats ---

    @Test
    void statsChiTraLoiNguoiHoi() throws Exception {
        KhachThu an = vaoPhong("An");
        KhachThu binh = vaoPhong("Binh");
        assertDuoi("*** Binh đã vào phòng", an.doc());
        an.gui("một");
        an.gui("hai");
        binh.gui("ba");
        for (int i = 0; i < 3; i++) {
            an.doc();
            binh.doc();
        }

        binh.gui("/STATS");
        assertEquals("Thống kê số tin: An 2, Binh 1", binh.doc());

        // An không nhận dòng /stats: dòng tiếp theo của An là tin chat này.
        an.gui("tiếp");
        assertDuoi("] An: tiếp", an.doc());
    }

    // --- M01: tin riêng ---

    @Test
    void tinRiengChiToiNguoiNhanVaNguoiGui() throws Exception {
        KhachThu an = vaoPhong("An");
        KhachThu binh = vaoPhong("Binh");
        assertDuoi("*** Binh đã vào phòng", an.doc());
        KhachThu chi = vaoPhong("Chi");
        assertDuoi("*** Chi đã vào phòng", an.doc());
        assertDuoi("*** Chi đã vào phòng", binh.doc());

        an.gui("/w binh chào riêng nhé");

        assertDuoi("] (riêng) An → Binh: chào riêng nhé", binh.doc());
        assertDuoi("] (riêng) An → Binh: chào riêng nhé", an.doc());
        // Chi không nhận tin riêng: dòng tiếp theo của Chi là tin chat này.
        chi.gui("có gì vui");
        assertDuoi("] Chi: có gì vui", chi.doc());
    }

    @Test
    void tinRiengLoiBaoChoNguoiGui() throws Exception {
        KhachThu an = vaoPhong("An");

        an.gui("/w Dung alo");
        assertEquals("Lỗi: Không có ai tên Dung trong phòng", an.doc());
        an.gui("/w An alo");
        assertEquals("Lỗi: Không thể gửi tin riêng cho chính mình", an.doc());
        an.gui("/w Dung");
        assertEquals("Lỗi: Cách dùng: /w tên nội dung", an.doc());
    }

    // --- M02: nhiều phòng ---

    @Test
    void joinSangPhongKhacThiChatTachRieng() throws Exception {
        KhachThu an = vaoPhong("An");
        KhachThu binh = vaoPhong("Binh");
        assertDuoi("*** Binh đã vào phòng", an.doc());

        an.gui("/join game");
        assertEquals("Bạn đã sang phòng game", an.doc());
        assertDuoi("*** An đã vào phòng", an.doc());
        assertDuoi("*** An đã rời phòng", binh.doc());

        an.gui("/join game");
        assertEquals("Lỗi: Bạn đang ở phòng game", an.doc());
        an.gui("/join");
        assertEquals("Lỗi: Cách dùng: /join tên-phòng", an.doc());
        an.gui("/who");
        assertEquals("Đang ở trong phòng (1 người): An", an.doc());

        an.gui("ở phòng game");
        assertDuoi("] An: ở phòng game", an.doc());
        // Binh không nhận tin của phòng game: dòng tiếp theo của Binh là tin của chính Binh.
        binh.gui("ở phòng chung");
        assertDuoi("] Binh: ở phòng chung", binh.doc());
    }

    @Test
    void dongRongKhongLamGi() throws Exception {
        KhachThu an = vaoPhong("An");

        an.gui("");
        an.gui("   ");
        an.gui("thật");

        assertDuoi("] An: thật", an.doc());
    }

    // --- Tắt máy chủ, cổng bị chiếm ---

    @Test
    void dungMayChuDongServerSocket() throws Exception {
        vaoPhong("An");

        mayChu.dung();
        luongMayChu.join(5000);

        assertFalse(luongMayChu.isAlive(), "chay() phải kết thúc sau dung()");
        assertEquals(List.of(), loiMayChu);
        assertThrows(IOException.class, () -> new Socket("localhost", cong).close());
    }

    @Test
    void congDangBiChiemThiChayNemIOException() throws Exception {
        try (ServerSocket chiem = new ServerSocket(0)) {
            MayChuChat thuHai = new MayChuChat(chiem.getLocalPort(), new PhongChat(t -> { }));
            assertThrows(IOException.class, thuHai::chay);
        }
    }
}
