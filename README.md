# AJP201 – Đề 28: Phòng chat nhóm TCP

Nhiều người trò chuyện qua một máy chủ TCP: đặt tên khi vào, phát tin tới mọi người,
lệnh `/who`, thông báo vào ra, 20 tin gần nhất cho người mới, thống kê số tin theo người.

- Bảng chức năng: [docs/danh-sach-chuc-nang.md](docs/danh-sach-chuc-nang.md)
- Sơ đồ: [docs/so-do/](docs/so-do/)

## Cây thư mục

```
AJP201-De28-PhongChat/
├─ src/de28/
│  ├─ model/      KetQua, TinNhan, LoaiTin, YeuCau
│  ├─ nghiepvu/   NoiNhan, DanhSachKetNoi, LichSuTin, ThongKeTin,
│  │              KiemTraTen, BoPhanTichLenh, Phong, PhongChat
│  ├─ luutru/     NhatKyChat, NhatKyCsv, LuuTruException
│  ├─ mang/       MayChuChat, PhienKhach, MayKhachChat
│  └─ giaodien/   ChayMayChu, ChayMayKhach, ThamSo
├─ test/de28/     kiểm thử JUnit 5
├─ lib/           junit-platform-console-standalone-1.11.4.jar
├─ data/          nhật ký chat khi chạy
├─ docs/          bảng chức năng, sơ đồ
├─ dong-goi.bat   đóng gói may-chu.jar, may-khach.jar
├─ kiemthu.bat    chạy toàn bộ kiểm thử bằng một lệnh
└─ README.md
```

Tầng nghiệp vụ (`de28.nghiepvu`) không dùng `java.net`; tầng mạng cài interface `NoiNhan`.

## Yêu cầu

JDK 21 (máy này: `C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot`).
Nếu `java -version` chưa ra 21, đặt `JAVA_HOME` tới thư mục trên và thêm `%JAVA_HOME%\bin` vào đầu `PATH`.

## Biên dịch (PowerShell, tại thư mục gốc dự án)

```powershell
Remove-Item -Recurse -Force bin -ErrorAction SilentlyContinue
javac -encoding UTF-8 --release 21 -d bin (Get-ChildItem -Recurse src -Filter *.java).FullName
```

## Kiểm thử (JUnit 5)

Thư viện: `lib/junit-platform-console-standalone-1.11.4.jar` (đã có trong repo). Test nằm trong `test/`.

Cách nhanh nhất, một lệnh (biên dịch vào `out\kiemthu`, không đụng `bin`):

```powershell
.\kiemthu.bat
```

Dòng cuối là `KẾT QUẢ: MỌI KIỂM THỬ ĐỀU ĐẠT` (mã thoát 0) hoặc `KẾT QUẢ: CÓ KIỂM THỬ THẤT BẠI`
(mã thoát 1, các test đỏ có dấu ✘); biên dịch lỗi thì báo `Biên dịch thất bại` (mã thoát 1).
Nếu có `JAVA_HOME` thì dùng JDK ở đó.

Hoặc gõ tay: biên dịch cả `src/` và `test/` rồi chạy toàn bộ test:

```powershell
Remove-Item -Recurse -Force bin -ErrorAction SilentlyContinue
javac -encoding UTF-8 --release 21 -cp lib/junit-platform-console-standalone-1.11.4.jar -d bin (Get-ChildItem -Recurse src, test -Filter *.java).FullName
java -jar lib/junit-platform-console-standalone-1.11.4.jar execute -cp bin --scan-class-path
```

Kết quả đạt khi dòng cuối có `0 tests failed` và mã thoát là 0.
Trong VS Code: mở **Testing view** (biểu tượng bình thí nghiệm ở thanh bên trái); cấu hình nằm ở `.vscode/settings.json`.

## Đóng gói jar

```powershell
.\dong-goi.bat
```

Tạo `may-chu.jar` và `may-khach.jar` ở thư mục gốc (cần JDK 21; nếu có `JAVA_HOME` thì dùng JDK ở đó).

## Chạy

Máy chủ (tham số: cổng, mặc định 5000):

```powershell
java -jar may-chu.jar 5000
```

Máy khách (tham số: máy chủ, cổng, mặc định `localhost 5000`; mở thêm cửa sổ cho mỗi người):

```powershell
java -jar may-khach.jar localhost 5000
```

Chưa đóng gói thì chạy từ `bin` sau khi biên dịch:
`java -cp bin de28.giaodien.ChayMayChu 5000` và `java -cp bin de28.giaodien.ChayMayKhach localhost 5000`.

- Cổng gõ sai (không phải số nguyên từ 1 đến 65535) → báo lỗi kèm cách dùng rồi dừng.
- Cổng đang bị chiếm → `Lỗi: Cổng 5000 đang bị chiếm…`; chọn cổng khác.
- Máy chủ chưa bật → máy khách báo `Không kết nối được tới máy chủ …`.
- Tiếng Việt hiện thành `?` trong cửa sổ lệnh: chạy `chcp 65001` trước khi mở máy chủ hoặc máy khách
  (mỗi cửa sổ một lần). Tin gửi qua mạng luôn là UTF-8, nên chỉ phần in ra màn hình bị ảnh hưởng.
- Dừng máy chủ: Ctrl+C. Rời phòng: gõ `/quit` (kể cả lúc đang được hỏi tên).

## Nhật ký chat

Máy chủ ghi mọi tin (chat, vào, ra) vào `data/nhat-ky-chat.csv`, tính từ thư mục đang đứng khi chạy
lệnh `java` (thư mục `data/` tự tạo nếu chưa có). Các cột: `thoiDiem,nguoiGui,loai,noiDung`; nội dung có
dấu phẩy, ngoặc kép hoặc xuống dòng được bọc ngoặc kép theo chuẩn CSV.

- Bật máy chủ lần sau: tệp được đọc lại để `/stats` tính cả tin của các lần chạy trước
  (`Đã nạp N tin từ nhật ký …`). Tệp hỏng → báo lỗi, thống kê bắt đầu từ 0, máy chủ vẫn chạy.
- Không ghi được tệp (bị khoá, chỉ đọc, ổ đầy) → chat vẫn chạy, máy chủ in `Lỗi ghi nhật ký: …`.
- Muốn thống kê lại từ đầu: tắt máy chủ rồi xoá tệp.

## Lệnh giao thức

| Khách gửi | Ý nghĩa |
|---|---|
| dòng thường | phát tin tới mọi người |
| `/who` | danh sách người đang ở |
| `/stats` | số tin theo người |
| `/w tên nội dung` | tin riêng: chỉ người nhận và người gửi thấy |
| `/join tên-phòng` | sang phòng khác (chưa có thì tạo); mới vào ở phòng `chung` |
| `/quit` | rời phòng |
