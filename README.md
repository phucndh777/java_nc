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
