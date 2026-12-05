package de28.mang;

import de28.model.KetQua;
import de28.model.YeuCau;
import de28.nghiepvu.NoiNhan;
import de28.nghiepvu.PhongChat;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

// F04, F07, F08, F09, F10, M01, M02: phiên của một khách trên máy chủ (đặt tên, vòng đọc, dọn dẹp khi rời).
public class PhienKhach implements Runnable, NoiNhan {

    private final Socket socket;
    private final PhongChat phong;
    private PrintWriter ra;
    private String ten;

    public PhienKhach(Socket socket, PhongChat phong) {
        this.socket = socket;
        this.phong = phong;
    }

    /**
     * F08: vòng đời của một khách: đặt tên → lịch sử và thông báo vào → vòng đọc → thông báo ra.
     * Socket và hai luồng đọc/ghi (UTF-8) đóng bằng try-with-resources. Đã vào phòng thì
     * ra() nằm trong finally nên chạy đúng một lần, dù khách gõ /quit, đóng cửa sổ hay mất mạng.
     */
    @Override
    public void run() {
        Socket s = socket;
        try (s;
                BufferedReader docVao = new BufferedReader(
                        new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
                PrintWriter ghiRa = new PrintWriter(
                        new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true)) {
            switch (hoiTen(docVao, ghiRa)) {
                case KetQua.ThanhCong<String> daVao -> {
                    try {
                        phong.chaoNguoiMoi(ten, this);
                        vongDoc(docVao);
                    } finally {
                        phong.ra(ten, this);
                    }
                }
                case KetQua.ThatBai<String> roiKhiChuaCoTen -> {
                    // Chưa giữ tên nào nên không có gì để gỡ, không thông báo ra.
                }
            }
        } catch (IOException e) {
            // Khách rời đột ngột (SocketException, ...): finally ở trên đã gỡ tên và báo ra.
        }
    }

    /** Đọc từng dòng tới khi khách gõ /quit hoặc đóng kết nối (readLine trả null). */
    private void vongDoc(BufferedReader docVao) throws IOException {
        String dong;
        while ((dong = docVao.readLine()) != null) {
            switch (phong.xuLy(ten, dong)) {
                case KetQua.ThatBai<YeuCau> loi -> gui("Lỗi: " + loi.lyDo());
                case KetQua.ThanhCong<YeuCau> hopLe -> {
                    switch (hopLe.giaTri()) {
                        case YeuCau.Thoat thoat -> {
                            return;
                        }
                        case YeuCau.Who who -> gui(phong.nguoiDangO(ten)); // F09: chỉ gửi cho người hỏi
                        case YeuCau.Join join -> { // M02
                            if (phong.doiPhong(ten, this, join.tenPhong()) instanceof KetQua.ThatBai<String> loi) {
                                gui("Lỗi: " + loi.lyDo());
                            }
                        }
                        case YeuCau.Stats stats -> gui(phong.thongKe()); // F10: chỉ gửi cho người hỏi
                        case YeuCau.GuiRieng guiRieng -> { // M01
                            if (phong.guiRieng(ten, this, guiRieng.nguoiNhan(), guiRieng.noiDung())
                                    instanceof KetQua.ThatBai<String> loi) {
                                gui("Lỗi: " + loi.lyDo());
                            }
                        }
                        case YeuCau.GuiTin guiTin -> {
                            // PhongChat.xuLy đã phát tin cho cả phòng.
                        }
                        case YeuCau.BoQua boQua -> {
                            // Dòng rỗng: không làm gì.
                        }
                    }
                }
            }
        }
    }

    /**
     * F04: hỏi tên tới khi được nhận; tên sai hoặc trùng thì báo lỗi và hỏi lại.
     * Khách ngắt kết nối khi đang hỏi (readLine trả null) hoặc gõ /quit thì trả ThatBai.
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
            // Máy khách (F11) gửi /quit rồi thôi đọc bàn phím; coi là tên sai thì hai bên chờ nhau mãi.
            if (dong.strip().equalsIgnoreCase("/quit")) {
                return new KetQua.ThatBai<>("Khách thoát khi đang hỏi tên");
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
