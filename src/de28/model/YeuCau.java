package de28.model;

// F03: yêu cầu đã phân tích từ một dòng khách gửi.
public sealed interface YeuCau
        permits YeuCau.GuiTin, YeuCau.GuiRieng, YeuCau.Join, YeuCau.Who, YeuCau.Stats, YeuCau.Thoat, YeuCau.BoQua {

    record GuiTin(String noiDung) implements YeuCau {
    }

    /** M01: /w tên nội dung. */
    record GuiRieng(String nguoiNhan, String noiDung) implements YeuCau {
    }

    /** M02: /join tên-phòng. */
    record Join(String tenPhong) implements YeuCau {
    }

    record Who() implements YeuCau {
    }

    record Stats() implements YeuCau {
    }

    record Thoat() implements YeuCau {
    }

    /** Dòng rỗng hoặc chỉ khoảng trắng: máy chủ không làm gì. */
    record BoQua() implements YeuCau {
    }
}
