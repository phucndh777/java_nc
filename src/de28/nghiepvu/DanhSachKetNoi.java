package de28.nghiepvu;

import de28.model.KetQua;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

// F05 (và F04 giữ chỗ tên): danh sách kết nối an toàn luồng, tên -> nơi nhận.
public class DanhSachKetNoi {

    /** Tên đúng như khách gõ (để hiển thị) cùng nơi nhận của khách đó. M01: dùng chung trong package. */
    record KetNoi(String ten, NoiNhan noi) {
    }

    /** Khoá là tên viết thường, nên "An" và "an" là trùng. */
    private final ConcurrentHashMap<String, KetNoi> ketNoi = new ConcurrentHashMap<>();

    public KetQua<String> dangKy(String ten, NoiNhan noi) {
        Objects.requireNonNull(ten, "ten");
        Objects.requireNonNull(noi, "noi");
        KetNoi daCo = ketNoi.putIfAbsent(khoa(ten), new KetNoi(ten, noi));
        if (daCo != null) {
            return new KetQua.ThatBai<>("Tên " + ten + " đã có người dùng");
        }
        return new KetQua.ThanhCong<>(ten);
    }

    public void xoa(String ten) {
        ketNoi.remove(khoa(ten));
    }

    /**
     * F07: gỡ đúng nơi nhận này (so bằng ==, không so theo tên), để khách đã chết
     * không kéo theo người mới vừa lấy lại cùng tên.
     */
    public void xoaNoi(NoiNhan noi) {
        ketNoi.values().removeIf(k -> k.noi() == noi);
    }

    /** M01: tìm người đang ở theo tên, không phân biệt hoa thường (ConcurrentHashMap.get). */
    KetQua<KetNoi> tim(String ten) {
        KetNoi k = ketNoi.get(khoa(ten));
        if (k == null) {
            return new KetQua.ThatBai<>("Không có ai tên " + ten + " trong phòng");
        }
        return new KetQua.ThanhCong<>(k);
    }

    /** Bản chụp tên đang ở trong phòng, sắp xếp A→Z không phân biệt hoa thường. */
    public List<String> danhSachTen() {
        List<String> ten = new ArrayList<>();
        for (KetNoi k : ketNoi.values()) {
            ten.add(k.ten());
        }
        ten.sort(String.CASE_INSENSITIVE_ORDER);
        return ten;
    }

    /** Bản chụp nơi nhận để phát tin; duyệt trong khi có người vào/ra vẫn an toàn. */
    public Collection<NoiNhan> tatCa() {
        List<NoiNhan> noi = new ArrayList<>();
        for (KetNoi k : ketNoi.values()) {
            noi.add(k.noi());
        }
        return noi;
    }

    private static String khoa(String ten) {
        return ten.toLowerCase(Locale.ROOT);
    }
}
