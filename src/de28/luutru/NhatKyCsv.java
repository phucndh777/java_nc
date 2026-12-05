package de28.luutru;

import de28.model.LoaiTin;
import de28.model.TinNhan;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// F12: ghi và đọc lại nhật ký chat dạng CSV (data/nhat-ky-chat.csv).
public class NhatKyCsv implements NhatKyChat {

    private static final String TIEU_DE = "thoiDiem,nguoiGui,loai,noiDung";

    private final Path tep;

    public NhatKyCsv(Path tep) {
        this.tep = tep;
    }

    /**
     * Ghi nối một dòng vào cuối tệp; tệp mới thì ghi dòng tiêu đề trước, thư mục chưa có thì tạo.
     * synchronized: nhiều phiên khách cùng ghi, các dòng không được chen vào nhau.
     */
    @Override
    public synchronized void ghi(TinNhan t) throws LuuTruException {
        try {
            Path thuMuc = tep.toAbsolutePath().getParent();
            if (thuMuc != null) {
                Files.createDirectories(thuMuc);
            }
            boolean tepMoi = Files.notExists(tep) || Files.size(tep) == 0;
            try (BufferedWriter ghiRa = Files.newBufferedWriter(tep, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
                if (tepMoi) {
                    ghiRa.write(TIEU_DE);
                    ghiRa.newLine();
                }
                ghiRa.write(t.thoiDiem() + "," + oCsv(t.nguoiGui()) + "," + t.loai() + "," + oCsv(t.noiDung()));
                ghiRa.newLine();
            }
        } catch (IOException e) {
            throw new LuuTruException("Không ghi được nhật ký " + tep, e);
        }
    }

    /** Đọc lại mọi tin trong tệp (bỏ dòng tiêu đề). Tệp chưa có thì trả danh sách rỗng. */
    public synchronized List<TinNhan> docLai() throws LuuTruException {
        List<TinNhan> tin = new ArrayList<>();
        try (BufferedReader docVao = Files.newBufferedReader(tep, StandardCharsets.UTF_8)) {
            docBanGhi(docVao); // bỏ dòng tiêu đề
            int soDong = 1;
            List<String> cot;
            while ((cot = docBanGhi(docVao)) != null) {
                soDong++;
                tin.add(thanhTin(cot, soDong));
            }
        } catch (NoSuchFileException e) {
            return tin;
        } catch (IOException e) {
            throw new LuuTruException("Không đọc được nhật ký " + tep, e);
        }
        return tin;
    }

    private TinNhan thanhTin(List<String> cot, int soDong) throws LuuTruException {
        if (cot.size() != 4) {
            throw new LuuTruException("Nhật ký " + tep + " hỏng ở dòng " + soDong
                    + ": cần 4 cột, có " + cot.size(), null);
        }
        try {
            return new TinNhan(cot.get(1), cot.get(3), LocalDateTime.parse(cot.get(0)), LoaiTin.valueOf(cot.get(2)));
        } catch (RuntimeException e) { // DateTimeParseException, IllegalArgumentException
            throw new LuuTruException("Nhật ký " + tep + " hỏng ở dòng " + soDong + ": " + e.getMessage(), e);
        }
    }

    /** Ô CSV: có dấu phẩy, ngoặc kép hoặc xuống dòng thì bọc ngoặc kép và nhân đôi ngoặc kép bên trong. */
    private static String oCsv(String giaTri) {
        if (giaTri.contains(",") || giaTri.contains("\"") || giaTri.contains("\n") || giaTri.contains("\r")) {
            return "\"" + giaTri.replace("\"", "\"\"") + "\"";
        }
        return giaTri;
    }

    /**
     * Đọc một bản ghi CSV (có thể trải nhiều dòng nếu ô có xuống dòng trong ngoặc kép).
     * Trả null khi đã hết tệp.
     */
    private static List<String> docBanGhi(BufferedReader docVao) throws IOException {
        int c = docVao.read();
        if (c == -1) {
            return null;
        }
        List<String> cot = new ArrayList<>();
        StringBuilder o = new StringBuilder();
        boolean trongNgoac = false;
        while (c != -1) {
            if (trongNgoac) {
                if (c == '"') {
                    docVao.mark(1);
                    int sau = docVao.read();
                    if (sau == '"') {
                        o.append('"');           // "" trong ngoặc là một dấu ngoặc kép
                    } else {
                        trongNgoac = false;      // hết ô trong ngoặc
                        docVao.reset();
                    }
                } else {
                    o.append((char) c);
                }
            } else if (c == '"') {
                trongNgoac = true;
            } else if (c == ',') {
                cot.add(o.toString());
                o.setLength(0);
            } else if (c == '\n') {
                break;
            } else if (c != '\r') {
                o.append((char) c);
            }
            c = docVao.read();
        }
        cot.add(o.toString());
        return cot;
    }
}
