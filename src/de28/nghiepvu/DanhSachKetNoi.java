package de28.nghiepvu;

import de28.model.KetQua;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

// F05 (và F04 giữ chỗ tên): danh sách kết nối an toàn luồng, tên -> nơi nhận.
public class DanhSachKetNoi {

    private final ConcurrentHashMap<String, NoiNhan> ketNoi = new ConcurrentHashMap<>();

    public KetQua<String> dangKy(String ten, NoiNhan noi) {
        throw new UnsupportedOperationException("Chưa làm");
    }

    public void xoa(String ten) {
        throw new UnsupportedOperationException("Chưa làm");
    }

    public List<String> danhSachTen() {
        throw new UnsupportedOperationException("Chưa làm");
    }

    public Collection<NoiNhan> tatCa() {
        throw new UnsupportedOperationException("Chưa làm");
    }
}
