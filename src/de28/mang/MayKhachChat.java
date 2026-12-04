package de28.mang;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;

// F11: máy khách console, một luồng đọc bàn phím và một luồng nhận tin.
public class MayKhachChat {

    private final String host;
    private final int cong;

    public MayKhachChat(String host, int cong) {
        this.host = host;
        this.cong = cong;
    }

    /**
     * Kết nối rồi chạy tới khi kết thúc: luồng nền đọc bàn phím gửi lên máy chủ, luồng hiện tại
     * nhận tin in ra màn hình. Mọi tình huống kết thúc đều in một câu rõ ràng, không ném ngoại lệ.
     */
    public void chay(BufferedReader banPhim, PrintStream manHinh) {
        try (Socket socket = new Socket(host, cong);
                BufferedReader tuMayChu = new BufferedReader(
                        new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                PrintWriter lenMayChu = new PrintWriter(
                        new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)) {
            AtomicBoolean daThoat = new AtomicBoolean(false);
            // Luồng nền (daemon): readLine() trên bàn phím không ngắt được, nên khi máy chủ
            // đóng kết nối thì chay() vẫn kết thúc được mà không phải chờ người dùng gõ phím.
            Thread luongBanPhim = new Thread(() -> docBanPhim(banPhim, lenMayChu, daThoat));
            luongBanPhim.setDaemon(true);
            luongBanPhim.start();

            nhanTin(tuMayChu, manHinh);
            manHinh.println(daThoat.get() ? "Tạm biệt!" : "Máy chủ đã đóng kết nối.");
        } catch (IOException e) {
            manHinh.println("Không kết nối được tới máy chủ " + host + ":" + cong + ". Máy chủ đã bật chưa?");
        }
    }

    /** In mọi dòng máy chủ gửi tới khi máy chủ đóng kết nối (null) hoặc mất kết nối (IOException). */
    private static void nhanTin(BufferedReader tuMayChu, PrintStream manHinh) {
        try {
            String dong;
            while ((dong = tuMayChu.readLine()) != null) {
                manHinh.println(dong);
            }
        } catch (IOException e) {
            // Mất kết nối đột ngột: xử lý như máy chủ đã đóng kết nối.
        }
    }

    /**
     * Gửi từng dòng gõ lên máy chủ. Gõ /quit (không phân biệt hoa thường, bỏ khoảng trắng hai đầu)
     * hoặc hết bàn phím (Ctrl+Z) thì gửi /quit rồi thôi đọc; máy chủ sẽ đóng kết nối (F08).
     */
    private static void docBanPhim(BufferedReader banPhim, PrintWriter lenMayChu, AtomicBoolean daThoat) {
        try {
            String dong;
            while ((dong = banPhim.readLine()) != null) {
                if (dong.strip().equalsIgnoreCase("/quit")) {
                    break;
                }
                lenMayChu.println(dong);
            }
        } catch (IOException e) {
            // Không đọc được bàn phím nữa: coi như người dùng thoát.
        }
        daThoat.set(true); // đặt trước khi gửi, để lúc máy chủ đóng kết nối thì cờ đã bật
        lenMayChu.println("/quit");
    }
}
