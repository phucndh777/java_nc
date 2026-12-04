package de28.model;

// F03: yêu cầu đã phân tích từ một dòng khách gửi.
public sealed interface YeuCau
        permits YeuCau.GuiTin, YeuCau.Who, YeuCau.Stats, YeuCau.Thoat {

    record GuiTin(String noiDung) implements YeuCau {
    }

    record Who() implements YeuCau {
    }

    record Stats() implements YeuCau {
    }

    record Thoat() implements YeuCau {
    }
}
