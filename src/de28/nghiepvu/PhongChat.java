package de28.nghiepvu;

import de28.luutru.NhatKyChat;
import de28.model.KetQua;
import de28.model.TinNhan;
import de28.model.YeuCau;

// F04, F07, F09, F10: điều phối phòng chat (vào, ra, xử lý dòng, phát tin).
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

    public KetQua<String> vao(String ten, NoiNhan noi) {
        throw new UnsupportedOperationException("Chưa làm");
    }

    public void ra(String ten) {
        throw new UnsupportedOperationException("Chưa làm");
    }

    public KetQua<YeuCau> xuLy(String ten, String dong) {
        throw new UnsupportedOperationException("Chưa làm");
    }

    public void phatTin(TinNhan t) {
        throw new UnsupportedOperationException("Chưa làm");
    }
}
