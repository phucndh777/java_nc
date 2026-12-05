package de28.nghiepvu;

// M02: một phòng chat: tên (đúng như lúc tạo), những người đang ở và 20 tin CHAT gần nhất của riêng phòng.
record Phong(String ten, DanhSachKetNoi thanhVien, LichSuTin lichSu) {

    static final int SO_TIN_LICH_SU = 20;

    Phong(String ten) {
        this(ten, new DanhSachKetNoi(), new LichSuTin(SO_TIN_LICH_SU));
    }
}
