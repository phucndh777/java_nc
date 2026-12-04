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
│  │              KiemTraTen, BoPhanTichLenh, PhongChat
│  ├─ luutru/     NhatKyChat, NhatKyCsv, LuuTruException
│  ├─ mang/       MayChuChat, PhienKhach, MayKhachChat
│  └─ giaodien/   ChayMayChu, ChayMayKhach
├─ test/de28/     kiểm thử JUnit 5
├─ lib/           junit-platform-console-standalone-1.11.4.jar
├─ data/          nhật ký chat khi chạy
├─ docs/          bảng chức năng, sơ đồ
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
Biên dịch cả `src/` và `test/` rồi chạy toàn bộ test:

```powershell
Remove-Item -Recurse -Force bin -ErrorAction SilentlyContinue
javac -encoding UTF-8 --release 21 -cp lib/junit-platform-console-standalone-1.11.4.jar -d bin (Get-ChildItem -Recurse src, test -Filter *.java).FullName
java -jar lib/junit-platform-console-standalone-1.11.4.jar execute -cp bin --scan-class-path
```

Kết quả đạt khi dòng cuối có `0 tests failed` và mã thoát là 0.
Trong VS Code: mở **Testing view** (biểu tượng bình thí nghiệm ở thanh bên trái); cấu hình nằm ở `.vscode/settings.json`.

## Chạy

Máy chủ (cổng mặc định 5000):

```powershell
java -cp bin de28.giaodien.ChayMayChu 5000
```

Máy khách (mở thêm cửa sổ cho mỗi người):

```powershell
java -cp bin de28.giaodien.ChayMayKhach localhost 5000
```

## Lệnh giao thức

| Khách gửi | Ý nghĩa |
|---|---|
| dòng thường | phát tin tới mọi người |
| `/who` | danh sách người đang ở |
| `/stats` | số tin theo người |
| `/quit` | rời phòng |
