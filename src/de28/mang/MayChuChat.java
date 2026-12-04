package de28.mang;

import de28.nghiepvu.PhongChat;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// F08: máy chủ TCP, mỗi khách một luồng trong bể luồng.
public class MayChuChat {

    private final int cong;
    private final PhongChat phong;
    private final ExecutorService beLuong = Executors.newCachedThreadPool();

    /** ServerSocket đang nghe; volatile vì dung() được gọi từ luồng khác với chay(). */
    private volatile ServerSocket dangNghe;

    public MayChuChat(int cong, PhongChat phong) {
        this.cong = cong;
        this.phong = phong;
    }

    /**
     * Mở cổng rồi nhận khách tới khi dung() được gọi. Mỗi khách chạy trên một luồng của bể.
     * Cổng đang bị chiếm thì ném IOException (BindException).
     */
    public void chay() throws IOException {
        try (ServerSocket ss = new ServerSocket(cong)) {
            dangNghe = ss;
            while (true) {
                Socket khach;
                try {
                    khach = ss.accept();
                } catch (SocketException e) {
                    if (ss.isClosed()) {
                        return; // dung() đã đóng ServerSocket
                    }
                    throw e;
                }
                beLuong.execute(new PhienKhach(khach, phong));
            }
        } finally {
            beLuong.shutdown();
        }
    }

    /** Đóng ServerSocket để chay() thoát; khách đang ở trong phòng vẫn chạy tới khi rời. */
    public void dung() throws IOException {
        ServerSocket ss = dangNghe;
        if (ss != null) {
            ss.close();
        }
        beLuong.shutdown();
    }
}
