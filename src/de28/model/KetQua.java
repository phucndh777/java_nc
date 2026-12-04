package de28.model;

import java.util.Objects;

// F02: kiểu kết quả dùng chung, mọi phép nghiệp vụ trả về KetQua.
public sealed interface KetQua<T> permits KetQua.ThanhCong, KetQua.ThatBai {

    record ThanhCong<T>(T giaTri) implements KetQua<T> {
        public ThanhCong {
            Objects.requireNonNull(giaTri, "giaTri");
        }
    }

    record ThatBai<T>(String lyDo) implements KetQua<T> {
        public ThatBai {
            Objects.requireNonNull(lyDo, "lyDo");
            if (lyDo.isBlank()) {
                throw new IllegalArgumentException("ThatBai phải có lý do để báo lại cho khách");
            }
        }
    }
}
