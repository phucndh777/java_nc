package de28.mang;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de28.nghiepvu.PhongChat;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

// F07: PhienKhach.gui ghi một dòng qua PrintWriter tự đẩy; trả false khi khách đã mất kết nối.
class PhienKhachGuiTest {

    private final PhongChat phong = new PhongChat(t -> { });
    private final PhienKhach phien = new PhienKhach(null, phong);

    /** Cho phiên đặt tên An với luồng ra `ra` (từ đây gui() ghi vào `ra`). */
    private void datTenAn(PrintWriter ra) throws IOException {
        phien.hoiTen(new BufferedReader(new StringReader("An\n")), ra);
    }

    @Test
    void guiGhiDungMotDong() throws IOException {
        StringWriter daGui = new StringWriter();
        datTenAn(new PrintWriter(daGui, true));

        assertTrue(phien.gui("[09:00] Binh: chào An"));

        List<String> dong = daGui.toString().lines().toList();
        assertEquals("[09:00] Binh: chào An", dong.get(dong.size() - 1));
    }

    @Test
    void luongRaHongThiGuiTraFalse() throws IOException {
        OutputStream hong = new OutputStream() {
            @Override
            public void write(int b) throws IOException {
                throw new IOException("Mất kết nối");
            }
        };
        datTenAn(new PrintWriter(hong, true));

        assertFalse(phien.gui("tin bất kỳ"));
    }

    @Test
    void khachThatDaDongSocketThiGuiTraFalse() throws Exception {
        try (ServerSocket mayChu = new ServerSocket(0)) {
            Socket phiaMayChu;
            try (Socket khach = new Socket("localhost", mayChu.getLocalPort())) {
                phiaMayChu = mayChu.accept();
                assertTrue(khach.isConnected());
            } // ra khỏi khối này thì khách đã đóng socket
            try (phiaMayChu) {
                PrintWriter ra = new PrintWriter(
                        new OutputStreamWriter(phiaMayChu.getOutputStream(), StandardCharsets.UTF_8), true);
                datTenAn(ra);

                // TCP chỉ biết bên kia đã đóng sau một vài lần ghi, nên thử ghi lặp lại có giới hạn.
                boolean guiDuoc = true;
                for (int i = 0; i < 200 && guiDuoc; i++) {
                    guiDuoc = phien.gui("tin " + i);
                    Thread.sleep(10);
                }
                assertFalse(guiDuoc, "Ghi tới khách đã đóng socket phải có lúc báo lỗi");
            }
        }
    }

    @Test
    void nhieuLuongCungGuiKhongLanDong() throws Exception {
        StringWriter daGui = new StringWriter();
        datTenAn(new PrintWriter(daGui, true));
        int truocDo = daGui.toString().lines().toList().size();

        String dem = "x".repeat(200);
        List<Thread> luong = new ArrayList<>();
        for (int t = 0; t < 8; t++) {
            int so = t;
            luong.add(new Thread(() -> {
                for (int i = 0; i < 200; i++) {
                    phien.gui("L" + so + "_" + i + dem);
                }
            }));
        }
        for (Thread t : luong) {
            t.start();
        }
        for (Thread t : luong) {
            t.join();
        }

        List<String> dong = daGui.toString().lines().toList();
        List<String> moi = dong.subList(truocDo, dong.size());
        assertEquals(1600, moi.size());
        Set<String> khongTrung = new HashSet<>(moi);
        assertEquals(1600, khongTrung.size());
        for (String d : moi) {
            assertTrue(d.matches("L\\d_\\d+x{200}"), "Dòng bị lẫn: " + d);
        }
    }
}
