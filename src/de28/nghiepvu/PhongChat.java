package de28.nghiepvu;

import de28.luutru.LuuTruException;
import de28.luutru.NhatKyChat;
import de28.model.KetQua;
import de28.model.LoaiTin;
import de28.model.TinNhan;
import de28.model.YeuCau;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

// F04, F07, F09, F10, F12, M01, M02: điều phối phòng chat (vào, ra, xử lý dòng, phát tin, nhiều phòng).
public class PhongChat {

    /** M02: phòng mọi người ở khi mới vào. */
    public static final String PHONG_CHUNG = "chung";

    /** Mọi người trên máy chủ, ở phòng nào cũng vậy: tên không trùng, tìm người nhận tin riêng (M01). */
    private final DanhSachKetNoi danhSach = new DanhSachKetNoi();
    /** M02: tên phòng viết thường -> phòng. Phòng trống vẫn giữ (đã chốt), nên không bao giờ gỡ. */
    private final ConcurrentHashMap<String, Phong> cacPhong = new ConcurrentHashMap<>();
    /**
     * M02: phòng hiện tại của từng phiên. Chỉ gỡ ở ra(), kể cả khi phiên đã bị gỡ khỏi phòng vì
     * mất kết nối (F07), để thông báo rời phòng đến đúng phòng. Phiên (PhienKhach) so bằng ==.
     */
    private final ConcurrentHashMap<NoiNhan, Phong> phongCua = new ConcurrentHashMap<>();
    private final Phong phongChung = new Phong(PHONG_CHUNG);
    private final ThongKeTin thongKe = new ThongKeTin();
    private final KiemTraTen kiemTraTen = new KiemTraTen();
    private final BoPhanTichLenh boPhanTich = new BoPhanTichLenh();
    private final NhatKyChat nhatKy;

    public PhongChat(NhatKyChat nhatKy) {
        this.nhatKy = nhatKy;
        cacPhong.put(PHONG_CHUNG, phongChung);
    }

    /** F04: kiểm tên rồi giữ chỗ tên; trả tên đã bỏ khoảng trắng hai đầu. M02: người mới ở phòng chung. */
    public KetQua<String> vao(String ten, NoiNhan noi) {
        return switch (kiemTraTen.kiemTra(ten)) {
            case KetQua.ThanhCong<String> hopLe -> dangKy(hopLe.giaTri(), noi);
            case KetQua.ThatBai<String> loi -> loi;
        };
    }

    private KetQua<String> dangKy(String ten, NoiNhan noi) {
        KetQua<String> kq = danhSach.dangKy(ten, noi);
        if (kq instanceof KetQua.ThanhCong<String>) {
            vaoPhong(phongChung, ten, noi);
        }
        return kq;
    }

    private void vaoPhong(Phong p, String ten, NoiNhan noi) {
        phongCua.put(noi, p);
        p.thanhVien().dangKy(ten, noi); // luôn được: tên đã không trùng trên toàn máy chủ
    }

    /**
     * F08: khách rời máy chủ. Gỡ đúng phiên này (so ==, không theo tên) rồi báo người cùng phòng.
     * Phiên đã bị gỡ trước đó vì chết (F07) thì vẫn báo, vì đây là lần báo duy nhất.
     */
    public void ra(String ten, NoiNhan noi) {
        Phong p = phongCua.remove(noi);
        if (p == null) {
            return; // phiên này chưa từng vào, hoặc đã ra rồi: không báo lần nữa
        }
        danhSach.xoaNoi(noi);
        p.thanhVien().xoaNoi(noi);
        phatTin(p, new TinNhan(ten, ten + " đã rời phòng", LocalDateTime.now(), LoaiTin.RA));
    }

    /**
     * F08: xử lý một dòng của khách đã vào phòng. Tin chat thì phát cho người cùng phòng;
     * kết quả phân tích được trả lại để phiên biết làm tiếp (thoát, báo lỗi, ...).
     */
    public KetQua<YeuCau> xuLy(String ten, String dong) {
        KetQua<YeuCau> kq = boPhanTich.phanTich(dong);
        if (kq instanceof KetQua.ThanhCong<YeuCau> hopLe && hopLe.giaTri() instanceof YeuCau.GuiTin guiTin) {
            phatTin(new TinNhan(ten, guiTin.noiDung(), LocalDateTime.now(), LoaiTin.CHAT));
        }
        return kq;
    }

    /** F07: phát tin trong phòng của người gửi (M02). */
    public void phatTin(TinNhan t) {
        phatTin(phongCuaTen(t.nguoiGui()), t);
    }

    /**
     * F07: lưu tin vào lịch sử của phòng rồi gửi tới mọi người trong phòng, kể cả người gửi.
     * Ai gửi không được (khách đã mất kết nối) thì gỡ khỏi máy chủ; người khác vẫn nhận.
     */
    private void phatTin(Phong p, TinNhan t) {
        p.lichSu().them(t);
        thongKe.ghiNhan(t); // F10: ghi trước khi gửi, để ai đã nhận tin thì /stats đã tính tin đó
        try {
            nhatKy.ghi(t); // F12
        } catch (LuuTruException e) {
            // Lỗi tệp không được làm hỏng phòng chat: tin vẫn phát, chỉ báo người vận hành máy chủ.
            System.err.println("Lỗi ghi nhật ký: " + e.getMessage());
        }
        String dong = t.dinhDang();
        for (NoiNhan noi : p.thanhVien().tatCa()) {
            if (!noi.gui(dong)) {
                goKhachChet(noi);
            }
        }
    }

    /** F07: khách đã mất kết nối: gỡ tên khỏi máy chủ và khỏi phòng; phongCua giữ lại cho ra(). */
    private void goKhachChet(NoiNhan noi) {
        danhSach.xoaNoi(noi);
        Phong p = phongCua.get(noi);
        if (p != null) { // null khi phiên đó vừa ra() xong ở luồng khác
            p.thanhVien().xoaNoi(noi);
        }
    }

    /**
     * M02: phòng của người tên này. Không còn ai tên đó (vừa bị gỡ vì mất kết nối) thì lấy phòng chung.
     */
    private Phong phongCuaTen(String ten) {
        return switch (danhSach.tim(ten)) {
            case KetQua.ThanhCong<DanhSachKetNoi.KetNoi> thay -> phongCua.getOrDefault(thay.giaTri().noi(), phongChung);
            case KetQua.ThatBai<DanhSachKetNoi.KetNoi> khongCo -> phongChung;
        };
    }

    /**
     * F09: trả lời lệnh /who, ví dụ "Đang ở trong phòng (2 người): An, Binh".
     * M02: chỉ người cùng phòng với người hỏi. Tên sắp A→Z không phân biệt hoa thường để kết quả ổn định.
     */
    public String nguoiDangO(String tenNguoiHoi) {
        List<String> ten = phongCuaTen(tenNguoiHoi).thanhVien().danhSachTen();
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
     * M02: người nhận ở phòng nào cũng được.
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
            goKhachChet(nhan.noi()); // như F07: khách đã mất kết nối thì gỡ khỏi phòng
            return new KetQua.ThatBai<>("Không có ai tên " + nhan.ten() + " trong phòng");
        }
        noiGui.gui(dong);
        return new KetQua.ThanhCong<>(nhan.ten());
    }

    /**
     * M02: /join tên-phòng. Tên phòng theo luật tên người (F04), không phân biệt hoa thường; phòng chưa có
     * thì tạo (computeIfAbsent: nhiều người cùng tạo một tên chỉ ra một phòng). Phòng cũ nghe "đã rời phòng",
     * người chuyển nhận dòng xác nhận và lịch sử phòng mới, rồi cả phòng mới nghe "đã vào phòng".
     * Trả tên phòng đúng như lúc tạo.
     */
    public KetQua<String> doiPhong(String ten, NoiNhan noi, String tenPhong) {
        return switch (kiemTraTen.kiemTra(tenPhong)) {
            case KetQua.ThatBai<String> loi -> new KetQua.ThatBai<>("Tên phòng không hợp lệ: " + loi.lyDo());
            case KetQua.ThanhCong<String> hopLe -> chuyenSang(ten, noi, hopLe.giaTri());
        };
    }

    private KetQua<String> chuyenSang(String ten, NoiNhan noi, String tenPhong) {
        Phong moi = cacPhong.computeIfAbsent(tenPhong.toLowerCase(Locale.ROOT), k -> new Phong(tenPhong));
        Phong cu = phongCua.getOrDefault(noi, phongChung);
        if (moi == cu) {
            return new KetQua.ThatBai<>("Bạn đang ở phòng " + cu.ten());
        }
        cu.thanhVien().xoaNoi(noi);
        vaoPhong(moi, ten, noi);
        phatTin(cu, new TinNhan(ten, ten + " đã rời phòng", LocalDateTime.now(), LoaiTin.RA));
        noi.gui("Bạn đã sang phòng " + moi.ten());
        for (TinNhan t : moi.lichSu().banSao()) {
            noi.gui(t.dinhDang());
        }
        phatTin(moi, new TinNhan(ten, ten + " đã vào phòng", LocalDateTime.now(), LoaiTin.VAO));
        return new KetQua.ThanhCong<>(moi.ten());
    }

    /** F10: trả lời lệnh /stats, ví dụ "Thống kê số tin: An 2, Binh 1". M02: tính mọi phòng. */
    public String thongKe() {
        return thongKe.bangThongKe();
    }

    /** F07: gửi lịch sử phòng cho người vừa vào, rồi báo cả phòng "An đã vào phòng". */
    public void chaoNguoiMoi(String ten, NoiNhan noi) {
        Phong p = phongCua.getOrDefault(noi, phongChung);
        for (TinNhan cu : p.lichSu().banSao()) {
            noi.gui(cu.dinhDang());
        }
        phatTin(p, new TinNhan(ten, ten + " đã vào phòng", LocalDateTime.now(), LoaiTin.VAO));
    }
}
