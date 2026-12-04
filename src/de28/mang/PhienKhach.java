package de28.mang;

import de28.nghiepvu.NoiNhan;
import de28.nghiepvu.PhongChat;
import java.io.PrintWriter;
import java.net.Socket;

// F04, F07, F08: phiên của một khách trên máy chủ (đặt tên, vòng đọc, dọn dẹp khi rời).
public class PhienKhach implements Runnable, NoiNhan {

    private final Socket socket;
    private final PhongChat phong;
    private PrintWriter ra;
    private String ten;

    public PhienKhach(Socket socket, PhongChat phong) {
        this.socket = socket;
        this.phong = phong;
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("Chưa làm");
    }

    @Override
    public String ten() {
        throw new UnsupportedOperationException("Chưa làm");
    }

    @Override
    public boolean gui(String dong) {
        throw new UnsupportedOperationException("Chưa làm");
    }
}
