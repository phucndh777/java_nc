package de28.mang;

import de28.nghiepvu.PhongChat;
import java.util.concurrent.ExecutorService;

// F08: máy chủ TCP, mỗi khách một luồng trong bể luồng.
public class MayChuChat {

    private final int cong;
    private final PhongChat phong;
    private ExecutorService beLuong;

    public MayChuChat(int cong, PhongChat phong) {
        this.cong = cong;
        this.phong = phong;
    }

    public void chay() {
        throw new UnsupportedOperationException("Chưa làm");
    }

    public void dung() {
        throw new UnsupportedOperationException("Chưa làm");
    }
}
