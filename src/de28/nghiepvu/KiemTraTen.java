package de28.nghiepvu;

import de28.model.KetQua;
import java.util.Objects;

// F04: kiểm tên hợp lệ khi vào phòng.
public class KiemTraTen {

    public static final int DO_DAI_TOI_DA = 20;

    /** Bỏ khoảng trắng hai đầu; tên hợp lệ gồm 1–20 ký tự chữ, số hoặc dấu _. */
    public KetQua<String> kiemTra(String ten) {
        Objects.requireNonNull(ten, "ten");
        String gon = ten.strip();
        if (gon.isEmpty()) {
            return new KetQua.ThatBai<>("Tên không được để trống");
        }
        if (gon.length() > DO_DAI_TOI_DA) {
            return new KetQua.ThatBai<>("Tên dài quá " + DO_DAI_TOI_DA + " ký tự");
        }
        for (int i = 0; i < gon.length(); i++) {
            char c = gon.charAt(i);
            if (!Character.isLetterOrDigit(c) && c != '_') {
                return new KetQua.ThatBai<>("Tên chỉ gồm chữ, số và dấu _");
            }
        }
        return new KetQua.ThanhCong<>(gon);
    }
}
