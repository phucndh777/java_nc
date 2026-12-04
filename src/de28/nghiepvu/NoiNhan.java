package de28.nghiepvu;

// F05, F07: nơi nhận tin của một khách; tầng mạng cài đặt, nghiệp vụ không biết socket.
public interface NoiNhan {

    String ten();

    /** Gửi một dòng; trả false nếu khách đã mất kết nối. */
    boolean gui(String dong);
}
