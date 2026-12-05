package de28.nghiepvu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de28.luutru.LuuTruException;
import de28.model.LoaiTin;
import de28.model.TinNhan;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

// F12: PhongChat ghi mọi tin đã phát vào nhật ký; lỗi ghi không làm hỏng phòng chat;
// tin cũ nạp lại được vào thống kê (F10).
class PhongChatNhatKyTest {

    /** Nơi nhận ghi lại mọi dòng đã gửi tới nó. */
    private static final class NoiGhi implements NoiNhan {
        private final String ten;
        final List<String> daNhan = new ArrayList<>();

        NoiGhi(String ten) {
            this.ten = ten;
        }

        @Override
        public String ten() {
            return ten;
        }

        @Override
        public boolean gui(String dong) {
            daNhan.add(dong);
            return true;
        }
    }

    @Test
    void moiTinDaPhatDeuDuocGhiNhatKy() {
        List<TinNhan> daGhi = new ArrayList<>();
        PhongChat phong = new PhongChat(daGhi::add);
        NoiGhi an = new NoiGhi("An");

        phong.vao("An", an);
        phong.chaoNguoiMoi("An", an);
        phong.xuLy("An", "xin chào");
        phong.xuLy("An", "/who");
        phong.ra("An", an);

        List<LoaiTin> loai = new ArrayList<>();
        for (TinNhan t : daGhi) {
            loai.add(t.loai());
        }
        assertEquals(List.of(LoaiTin.VAO, LoaiTin.CHAT, LoaiTin.RA), loai);
        assertEquals("xin chào", daGhi.get(1).noiDung());
    }

    @Test
    void ghiNhatKyLoiThiTinVanDenVaBaoLoiRaManHinhMayChu() {
        PhongChat phong = new PhongChat(t -> {
            throw new LuuTruException("Không ghi được tệp thử.csv", new java.io.IOException("ổ đầy"));
        });
        NoiGhi an = new NoiGhi("An");
        phong.vao("An", an);

        ByteArrayOutputStream loi = new ByteArrayOutputStream();
        PrintStream errCu = System.err;
        System.setErr(new PrintStream(loi, true, StandardCharsets.UTF_8));
        try {
            phong.xuLy("An", "vẫn tới nơi");
        } finally {
            System.setErr(errCu);
        }

        assertTrue(an.daNhan.get(an.daNhan.size() - 1).endsWith("] An: vẫn tới nơi"), "" + an.daNhan);
        String daIn = loi.toString(StandardCharsets.UTF_8);
        assertTrue(daIn.contains("Lỗi ghi nhật ký: Không ghi được tệp thử.csv"), daIn);
    }

    @Test
    void napLaiTinCuVaoThongKe() {
        PhongChat phong = new PhongChat(t -> { });
        LocalDateTime hom = LocalDateTime.of(2026, 12, 4, 20, 0);
        phong.napThongKe(List.of(
                new TinNhan("An", "cũ một", hom, LoaiTin.CHAT),
                new TinNhan("An", "cũ hai", hom, LoaiTin.CHAT),
                new TinNhan("Binh", "Binh đã vào phòng", hom, LoaiTin.VAO)));

        NoiGhi binh = new NoiGhi("Binh");
        phong.vao("Binh", binh);
        phong.xuLy("Binh", "mới");

        assertEquals("Thống kê số tin: An 2, Binh 1", phong.thongKe());
    }

    @Test
    void napLaiKhongGhiLaiVaoNhatKyVaKhongGuiChoAi() {
        List<TinNhan> daGhi = new ArrayList<>();
        PhongChat phong = new PhongChat(daGhi::add);
        NoiGhi an = new NoiGhi("An");
        phong.vao("An", an);

        phong.napThongKe(List.of(new TinNhan("Cu", "cũ", LocalDateTime.of(2026, 12, 4, 20, 0), LoaiTin.CHAT)));

        assertEquals(List.of(), daGhi, "Tin cũ đã nằm trong tệp, không được ghi lại lần nữa");
        assertEquals(List.of(), an.daNhan);
    }
}
