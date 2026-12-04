package de28.luutru;

import de28.model.TinNhan;
import java.nio.file.Path;
import java.util.List;

// F12: ghi và đọc lại nhật ký chat dạng CSV (data/nhat-ky-chat.csv).
public class NhatKyCsv implements NhatKyChat {

    private final Path tep;

    public NhatKyCsv(Path tep) {
        this.tep = tep;
    }

    @Override
    public void ghi(TinNhan t) throws LuuTruException {
        throw new UnsupportedOperationException("Chưa làm");
    }

    public List<TinNhan> docLai() throws LuuTruException {
        throw new UnsupportedOperationException("Chưa làm");
    }
}
