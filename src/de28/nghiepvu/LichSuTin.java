package de28.nghiepvu;

import de28.model.LoaiTin;
import de28.model.TinNhan;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

// F06: giữ tối đa gioiHan tin CHAT gần nhất cho người mới vào.
// ArrayDeque không an toàn luồng nên mọi thao tác trên `tin` đều synchronized.
public class LichSuTin {

    private final Deque<TinNhan> tin = new ArrayDeque<>();
    private final int gioiHan;

    public LichSuTin(int gioiHan) {
        if (gioiHan <= 0) {
            throw new IllegalArgumentException("Giới hạn lịch sử phải lớn hơn 0: " + gioiHan);
        }
        this.gioiHan = gioiHan;
    }

    /** Thêm tin CHAT vào cuối; quá giới hạn thì bỏ tin cũ nhất. Tin vào/ra không lưu. */
    public synchronized void them(TinNhan t) {
        if (t.loai() != LoaiTin.CHAT) {
            return;
        }
        tin.addLast(t);
        if (tin.size() > gioiHan) {
            tin.removeFirst();
        }
    }

    /** Bản chụp các tin, cũ trước mới sau, để gửi cho người mới vào. */
    public synchronized List<TinNhan> banSao() {
        return new ArrayList<>(tin);
    }
}
