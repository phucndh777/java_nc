package de28.model;

// F02: kiểu kết quả dùng chung, mọi phép nghiệp vụ trả về KetQua.
public sealed interface KetQua<T> permits KetQua.ThanhCong, KetQua.ThatBai {

    record ThanhCong<T>(T giaTri) implements KetQua<T> {
    }

    record ThatBai<T>(String lyDo) implements KetQua<T> {
    }
}
