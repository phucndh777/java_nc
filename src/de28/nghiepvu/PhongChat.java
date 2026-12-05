package de28.nghiepvu;

import de28.luutru.LuuTruException;
import de28.luutru.NhatKyChat;
import de28.model.KetQua;
import de28.model.LoaiTin;
import de28.model.TinNhan;
import de28.model.YeuCau;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

// F04, F07, F09, F10, F12, M01: điều phối phòng chat (vào, ra, xử lý dòng, phát tin).
public class PhongChat {

    private final DanhSachKetNoi danhSach = new DanhSachKetNoi();
    private final LichSuTin lichSu = new LichSuTin(20);
    private final ThongKeTin thongKe = new ThongKeTin();
    private final KiemTraTen kiemTraTen = new KiemTraTen();
    private final BoPhanTichLenh boPhanTich = new BoPhanTichLenh();
    private final NhatKyChat nhatKy;

    public PhongChat(NhatKyChat nhatKy) {
        this.nhatKy = nhatKy;
    }

    /** F04: kiểm tên rồi giữ chỗ tên; trả tên đã bỏ khoảng trắng hai đầu. */
    public KetQua<String> vao(String ten, NoiNhan noi) {
        return switch (kiemTraTen.kiemTra(ten)) {
            case KetQua.ThanhCong<String> hopLe -> danhSach.dangKy(hopLe.giaTri(), noi);
            case KetQua.ThatBai<String> loi -> loi;
        };
    }

    /**
     * F08: khách rời phòng. Gỡ đúng phiên này (so ==, không theo tên) rồi báo cả phòng.
     * Phiên đã bị gỡ trước đó vì chết (F07) thì vẫn báo, vì đây là lần báo duy nhất.
     */
    public void ra(String ten, NoiNhan noi) {
        danhSach.xoaNoi(noi);
        phatTin(new TinNhan(ten, ten + " đã rời phòng", LocalDateTime.now(), LoaiTin.RA));
    }

    /**
     * F08: xử lý một dòng của khách đã vào phòng. Tin chat thì phát cho cả phòng;
     * kết quả phân tích được trả lại để phiên biết làm tiếp (thoát, báo lỗi, ...).
     */
    public KetQua<YeuCau> xuLy(String ten, String dong) {
        KetQua<YeuCau> kq = boPhanTich.phanTich(dong);
        if (kq instanceof KetQua.ThanhCong<YeuCau> hopLe && hopLe.giaTri() instanceof YeuCau.GuiTin guiTin) {
            phatTin(new TinNhan(ten, guiTin.noiDung(), LocalDateTime.now(), LoaiTin.CHAT));
        }
        return kq;
    }

    /**
     * F07: lưu tin vào lịch sử rồi gửi tới mọi người trong phòng, kể cả người gửi.
     * Ai gửi không được (khách đã mất kết nối) thì gỡ khỏi phòng; người khác vẫn nhận.
     */
    public void phatTin(TinNhan t) {
        lichSu.them(t);
        thongKe.ghiNhan(t); // F10: ghi trước khi gửi, để ai đã nhận tin thì /stats đã tính tin đó
        try {
            nhatKy.ghi(t); // F12
        } catch (LuuTruException e) {
            // Lỗi tệp không được làm hỏng phòng chat: tin vẫn phát, chỉ báo người vận hành máy chủ.
            System.err.println("Lỗi ghi nhật ký: " + e.getMessage());
        }
        String dong = t.dinhDang();
        for (NoiNhan noi : danhSach.tatCa()) {
            if (!noi.gui(dong)) {
                danhSach.xoaNoi(noi);
            }
        }
    }

    /**
     * F09: trả lời lệnh /who, ví dụ "Đang ở trong phòng (2 người): An, Binh".
     * Tên sắp A→Z không phân biệt hoa thường để kết quả ổn định.
     */
    public String nguoiDangO() {
        List<String> ten = danhSach.danhSachTen();
        return ten.stream()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .collect(Collectors.joining(", ", "Đang ở trong phòng (" + ten.size() + " người): ", ""));
    }

    /**
     * F12: nạp tin của các lần chạy trước (đọc từ nhật ký) vào thống kê F10.
     * Chỉ thống kê: không gửi cho ai, không vào lịch sử 20 tin, không ghi lại vào nhật ký.
     */
    public void napThongKe(List<TinNhan> tinCu) {
        for (TinNhan t : tinCu) {
            thongKe.ghiNhan(t);
        }
    }

    /**
     * M01: tin riêng; chỉ người nhận và người gửi nhận dòng "(riêng) An → Binh: ...".
     * Không đi qua phatTin nên không vào lịch sử, thống kê hay nhật ký. Trả tên người nhận (đúng như lúc đặt).
     */
    public KetQua<String> guiRieng(String nguoiGui, NoiNhan noiGui, String tenNhan, String noiDung) {
        return switch (danhSach.tim(tenNhan)) {
            case KetQua.ThatBai<DanhSachKetNoi.KetNoi> loi -> new KetQua.ThatBai<>(loi.lyDo());
            case KetQua.ThanhCong<DanhSachKetNoi.KetNoi> thay -> guiToi(nguoiGui, noiGui, thay.giaTri(), noiDung);
        };
    }

    private KetQua<String> guiToi(String nguoiGui, NoiNhan noiGui, DanhSachKetNoi.KetNoi nhan, String noiDung) {
        if (nhan.noi() == noiGui) {
            return new KetQua.ThatBai<>("Không thể gửi tin riêng cho chính mình");
        }
        String dong = new TinNhan(nguoiGui, noiDung, LocalDateTime.now(), LoaiTin.RIENG).dinhDangRieng(nhan.ten());
        if (!nhan.noi().gui(dong)) {
            danhSach.xoaNoi(nhan.noi()); // như F07: khách đã mất kết nối thì gỡ khỏi phòng
            return new KetQua.ThatBai<>("Không có ai tên " + nhan.ten() + " trong phòng");
        }
        noiGui.gui(dong);
        return new KetQua.ThanhCong<>(nhan.ten());
    }

    /** F10: trả lời lệnh /stats, ví dụ "Thống kê số tin: An 2, Binh 1". */
    public String thongKe() {
        return thongKe.bangThongKe();
    }

    /** F07: gửi lịch sử cho người vừa vào, rồi báo cả phòng "An đã vào phòng". */
    public void chaoNguoiMoi(String ten, NoiNhan noi) {
        for (TinNhan cu : lichSu.banSao()) {
            noi.gui(cu.dinhDang());
        }
        phatTin(new TinNhan(ten, ten + " đã vào phòng", LocalDateTime.now(), LoaiTin.VAO));
    }
}
