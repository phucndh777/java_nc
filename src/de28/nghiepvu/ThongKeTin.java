package de28.nghiepvu;

import de28.model.LoaiTin;
import de28.model.TinNhan;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// F10: thống kê số tin theo người bằng Streams.
public class ThongKeTin {

    // Mọi tin đã phát (không giới hạn 20 như lịch sử); nhiều phiên ghi cùng lúc nên dùng synchronized.
    private final List<TinNhan> daNhan = new ArrayList<>();

    public synchronized void ghiNhan(TinNhan t) {
        daNhan.add(t);
    }

    /** Số tin CHAT theo người gửi; tin vào/ra/hệ thống không tính. Người đã rời vẫn được tính. */
    public synchronized Map<String, Long> soTinTheoNguoi() {
        return daNhan.stream()
                .filter(t -> t.loai() == LoaiTin.CHAT)
                .collect(Collectors.groupingBy(TinNhan::nguoiGui, Collectors.counting()));
    }

    /**
     * Một dòng cho lệnh /stats, ví dụ "Thống kê số tin: An 2, Binh 1".
     * Sắp giảm dần theo số tin; bằng nhau thì theo tên A→Z không phân biệt hoa thường.
     */
    public String bangThongKe() {
        Map<String, Long> dem = soTinTheoNguoi();
        if (dem.isEmpty()) {
            return "Thống kê số tin: chưa có tin nào";
        }
        Comparator<Map.Entry<String, Long>> nhieuTinTruoc = Map.Entry.comparingByValue(Comparator.reverseOrder());
        Comparator<Map.Entry<String, Long>> theoTen = Map.Entry.comparingByKey(String.CASE_INSENSITIVE_ORDER);
        return dem.entrySet().stream()
                .sorted(nhieuTinTruoc.thenComparing(theoTen))
                .map(e -> e.getKey() + " " + e.getValue())
                .collect(Collectors.joining(", ", "Thống kê số tin: ", ""));
    }
}
