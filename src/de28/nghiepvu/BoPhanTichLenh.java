package de28.nghiepvu;

import de28.model.KetQua;
import de28.model.TinNhan;
import de28.model.YeuCau;
import java.util.Locale;

// F03: phân tích một dòng khách gửi thành YeuCau theo giao thức (docs/giao-thuc.md).
public class BoPhanTichLenh {

    public KetQua<YeuCau> phanTich(String dong) {
        String gon = dong.strip();
        if (gon.isEmpty()) {
            return new KetQua.ThanhCong<>(new YeuCau.BoQua());
        }
        if (gon.startsWith("/")) {
            return phanTichLenh(gon);
        }
        if (gon.length() > TinNhan.DO_DAI_TOI_DA) {
            return new KetQua.ThatBai<>("Tin dài quá " + TinNhan.DO_DAI_TOI_DA + " ký tự");
        }
        return new KetQua.ThanhCong<>(new YeuCau.GuiTin(gon));
    }

    private KetQua<YeuCau> phanTichLenh(String gon) {
        String[] phan = gon.split("\\s+", 2);
        String tenLenh = phan[0];
        boolean coThamSo = phan.length > 1;

        YeuCau yeuCau = switch (tenLenh.toLowerCase(Locale.ROOT)) {
            case "/who" -> new YeuCau.Who();
            case "/stats" -> new YeuCau.Stats();
            case "/quit" -> new YeuCau.Thoat();
            default -> null;
        };
        if (yeuCau == null) {
            return new KetQua.ThatBai<>("Lệnh không tồn tại: " + tenLenh);
        }
        if (coThamSo) {
            return new KetQua.ThatBai<>("Lệnh " + tenLenh + " không nhận tham số");
        }
        return new KetQua.ThanhCong<>(yeuCau);
    }
}
