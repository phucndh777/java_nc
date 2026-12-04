package de28.mang;

import de28.model.KetQua;
import de28.nghiepvu.NoiNhan;
import de28.nghiepvu.PhongChat;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;

// F04, F07, F08: phiên của một khách trên máy chủ (đặt tên, vòng đọc, dọn dẹp khi rời).
public class PhienKhach implements Runnable, NoiNhan {

    private final Socket socket;
    private final PhongChat phong;
    private PrintWriter ra;
    private String ten;

    public PhienKhach(Socket socket, PhongChat phong) {
        this.socket = socket;
        this.phong = phong;
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("Chưa làm");
    }

    /**
     * F04: hỏi tên tới khi được nhận; tên sai hoặc trùng thì báo lỗi và hỏi lại.
     * Khách ngắt kết nối khi đang hỏi (readLine trả null) thì trả ThatBai.
     */
    KetQua<String> hoiTen(BufferedReader docVao, PrintWriter ghiRa) throws IOException {
        // Gán trước khi vào phòng: vừa giữ chỗ tên xong là luồng khác đã có thể gọi gui().
        ra = ghiRa;
        while (true) {
            ghiRa.println("Nhập tên của bạn:");
            String dong = docVao.readLine();
            if (dong == null) {
                return new KetQua.ThatBai<>("Khách ngắt kết nối khi đang hỏi tên");
            }
            KetQua<String> kq = phong.vao(dong, this);
            switch (kq) {
                case KetQua.ThanhCong<String> daVao -> {
                    ten = daVao.giaTri();
                    ghiRa.println("Chào mừng " + ten + " vào phòng!");
                    return kq;
                }
                case KetQua.ThatBai<String> loi -> ghiRa.println("Lỗi: " + loi.lyDo());
            }
        }
    }

    @Override
    public String ten() {
        return ten;
    }

    /**
     * F07: gửi một dòng qua PrintWriter tự đẩy (autoFlush). PrintWriter không ném IOException
     * mà ghi nhận lỗi; checkError() trả true nghĩa là khách đã mất kết nối.
     * synchronized để println và checkError của một lần gửi không bị luồng khác chen vào.
     */
    @Override
    public synchronized boolean gui(String dong) {
        ra.println(dong);
        return !ra.checkError();
    }
}
