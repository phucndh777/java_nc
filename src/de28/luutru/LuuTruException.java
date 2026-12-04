package de28.luutru;

// F12: ngoại lệ tự định nghĩa cho lỗi đọc ghi tệp (không dùng cho lỗi nghiệp vụ).
public class LuuTruException extends Exception {

    private static final long serialVersionUID = 1L;

    public LuuTruException(String thongBao, Throwable nguyenNhan) {
        super(thongBao, nguyenNhan);
    }
}
