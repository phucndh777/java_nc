package de28.nghiepvu;

import de28.model.TinNhan;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

// F06: giữ tối đa gioiHan tin gần nhất cho người mới vào.
public class LichSuTin {

    private final Deque<TinNhan> tin = new ArrayDeque<>();
    private final int gioiHan;

    public LichSuTin(int gioiHan) {
        this.gioiHan = gioiHan;
    }

    public void them(TinNhan t) {
        throw new UnsupportedOperationException("Chưa làm");
    }

    public List<TinNhan> banSao() {
        throw new UnsupportedOperationException("Chưa làm");
    }
}
