package de28.giaodien;

import de28.mang.MayKhachChat;
import de28.model.KetQua;
import java.io.BufferedReader;
import java.io.Console;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.Charset;

// F13: điểm vào máy khách (tham số: host cổng, mặc định localhost 5000).
public class ChayMayKhach {

    static final String CACH_DUNG =
            "Cách dùng: java -jar may-khach.jar [máy chủ] [cổng]   (mặc định: localhost 5000)";

    public static void main(String[] args) {
        // Đọc bàn phím theo bảng mã của cửa sổ lệnh để gõ được tiếng Việt.
        Console console = System.console();
        Charset bangMa = console != null ? console.charset() : Charset.defaultCharset();
        // Không đóng bằng try-with-resources: đây là System.in của cả chương trình, và luồng nền
        // của MayKhachChat có thể vẫn đang chờ readLine() trên nó; close() khi đó sẽ bị treo.
        BufferedReader banPhim = new BufferedReader(new InputStreamReader(System.in, bangMa));
        chay(args, banPhim, System.out);
    }

    /** Đọc host, cổng rồi chạy máy khách (F11). Cổng sai thì báo lỗi kèm cách dùng, không kết nối. */
    static void chay(String[] args, BufferedReader banPhim, PrintStream manHinh) {
        switch (ThamSo.docCong(args, 1)) {
            case KetQua.ThatBai<Integer> loi -> {
                manHinh.println("Lỗi: " + loi.lyDo());
                manHinh.println(CACH_DUNG);
            }
            case KetQua.ThanhCong<Integer> hopLe ->
                    new MayKhachChat(ThamSo.docHost(args, 0), hopLe.giaTri()).chay(banPhim, manHinh);
        }
    }
}
