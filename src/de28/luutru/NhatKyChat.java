package de28.luutru;

import de28.model.TinNhan;

// F12: nơi ghi nhật ký chat; nghiệp vụ chỉ biết interface này.
public interface NhatKyChat {

    void ghi(TinNhan t) throws LuuTruException;
}
