package de28.giaodien;

import de28.mang.MayChuChat;
import de28.model.KetQua;
import de28.nghiepvu.PhongChat;
import java.io.IOException;
import java.io.PrintStream;
import java.net.BindException;

// F13: điểm vào máy chủ (tham số: cổng, mặc định 5000).
public class ChayMayChu {

    static final String CACH_DUNG = "Cách dùng: java -jar may-chu.jar [cổng]   (mặc định: 5000)";

    public static void main(String[] args) {
        chay(args, System.out);
    }

    /** Đọc cổng rồi chạy máy chủ tới khi bị dừng (Ctrl+C). Mọi lỗi in thành một câu rõ, không stack trace. */
    static void chay(String[] args, PrintStream manHinh) {
        switch (ThamSo.docCong(args, 0)) {
            case KetQua.ThatBai<Integer> loi -> {
                manHinh.println("Lỗi: " + loi.lyDo());
                manHinh.println(CACH_DUNG);
            }
            case KetQua.ThanhCong<Integer> hopLe -> chayMayChu(hopLe.giaTri(), manHinh);
        }
    }

    private static void chayMayChu(int cong, PrintStream manHinh) {
        // F12 chưa làm: tạm dùng nhật ký không ghi gì.
        MayChuChat mayChu = new MayChuChat(cong, new PhongChat(t -> { }));
        manHinh.println("Đang mở máy chủ chat ở cổng " + cong + " (Ctrl+C để dừng)...");
        try {
            mayChu.chay();
        } catch (BindException e) {
            manHinh.println("Lỗi: Cổng " + cong + " đang bị chiếm (có máy chủ khác đang chạy?). Hãy chọn cổng khác.");
        } catch (IOException e) {
            manHinh.println("Lỗi: Máy chủ dừng vì lỗi mạng: " + e.getMessage());
        }
    }
}
