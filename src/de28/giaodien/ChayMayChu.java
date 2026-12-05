package de28.giaodien;

import de28.luutru.LuuTruException;
import de28.luutru.NhatKyCsv;
import de28.mang.MayChuChat;
import de28.model.KetQua;
import de28.model.TinNhan;
import de28.nghiepvu.PhongChat;
import java.io.IOException;
import java.io.PrintStream;
import java.net.BindException;
import java.nio.file.Path;
import java.util.List;

// F13: điểm vào máy chủ (tham số: cổng, mặc định 5000); F12: nhật ký data/nhat-ky-chat.csv.
public class ChayMayChu {

    static final String CACH_DUNG = "Cách dùng: java -jar may-chu.jar [cổng]   (mặc định: 5000)";

    /** F12: nhật ký chat, đường dẫn tính từ thư mục đang đứng khi chạy lệnh java. */
    static final Path TEP_NHAT_KY = Path.of("data", "nhat-ky-chat.csv");

    public static void main(String[] args) {
        chay(args, System.out);
    }

    /** Đọc cổng rồi chạy máy chủ tới khi bị dừng (Ctrl+C). Mọi lỗi in thành một câu rõ, không stack trace. */
    static void chay(String[] args, PrintStream manHinh) {
        chay(args, manHinh, TEP_NHAT_KY);
    }

    /** Như trên, với tệp nhật ký cho trước (test dùng thư mục tạm). */
    static void chay(String[] args, PrintStream manHinh, Path tepNhatKy) {
        switch (ThamSo.docCong(args, 0)) {
            case KetQua.ThatBai<Integer> loi -> {
                manHinh.println("Lỗi: " + loi.lyDo());
                manHinh.println(CACH_DUNG);
            }
            case KetQua.ThanhCong<Integer> hopLe -> chayMayChu(hopLe.giaTri(), manHinh, tepNhatKy);
        }
    }

    private static void chayMayChu(int cong, PrintStream manHinh, Path tepNhatKy) {
        NhatKyCsv nhatKy = new NhatKyCsv(tepNhatKy);
        PhongChat phong = new PhongChat(nhatKy);
        // F12: nạp tin của các lần chạy trước để /stats (F10) tính cả chúng.
        try {
            List<TinNhan> tinCu = nhatKy.docLai();
            if (!tinCu.isEmpty()) {
                phong.napThongKe(tinCu);
                manHinh.println("Đã nạp " + tinCu.size() + " tin từ nhật ký " + tepNhatKy);
            }
        } catch (LuuTruException e) {
            manHinh.println("Lỗi: Không đọc được nhật ký cũ (" + e.getMessage() + "); thống kê bắt đầu từ 0.");
        }
        MayChuChat mayChu = new MayChuChat(cong, phong);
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
