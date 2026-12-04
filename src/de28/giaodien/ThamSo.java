package de28.giaodien;

import de28.model.KetQua;

// F13: đọc tham số dòng lệnh cho hai lớp chạy. Thiếu tham số thì dùng mặc định; gõ sai thì báo lỗi.
final class ThamSo {

    static final int CONG_MAC_DINH = 5000;
    static final String HOST_MAC_DINH = "localhost";

    private ThamSo() {
    }

    /** Cổng ở vị trí viTri: thiếu thì 5000; không phải số nguyên từ 1 đến 65535 thì ThatBai. */
    static KetQua<Integer> docCong(String[] args, int viTri) {
        if (args.length <= viTri) {
            return new KetQua.ThanhCong<>(CONG_MAC_DINH);
        }
        String daGo = args[viTri];
        try {
            int cong = Integer.parseInt(daGo.strip());
            if (cong >= 1 && cong <= 65535) {
                return new KetQua.ThanhCong<>(cong);
            }
        } catch (NumberFormatException e) {
            // Không phải số nguyên (hoặc vượt int): báo lỗi chung ở dưới.
        }
        return new KetQua.ThatBai<>("Cổng phải là số nguyên từ 1 đến 65535: " + daGo);
    }

    /** Máy chủ ở vị trí viTri: thiếu hoặc chỉ có khoảng trắng thì localhost. */
    static String docHost(String[] args, int viTri) {
        if (args.length <= viTri || args[viTri].isBlank()) {
            return HOST_MAC_DINH;
        }
        return args[viTri].strip();
    }
}
