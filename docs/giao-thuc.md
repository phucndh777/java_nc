# Giao thức phòng chat (Đề 28)

Giao thức văn bản qua TCP, mã hoá UTF-8, **mỗi thông điệp là một dòng** kết thúc bằng xuống dòng.
Máy chủ đọc bằng `BufferedReader.readLine()`, gửi bằng `PrintWriter` tự đẩy (autoFlush).

## 1. Khách gửi lên máy chủ (sau khi đã đặt tên)

Phân tích bởi `BoPhanTichLenh.phanTich` (F03). Hai đầu dòng được bỏ khoảng trắng trước khi xét.
Tên lệnh **không phân biệt hoa thường** (`/who`, `/WHO`, `/Who` như nhau).

| Khách gửi | Ví dụ | Kết quả phân tích | Máy chủ làm |
|---|---|---|---|
| Dòng thường (không bắt đầu bằng `/`) | `xin chào` | `GuiTin("xin chào")` | Phát tin tới mọi người (F07) |
| Dòng thường dài quá 500 ký tự | | `ThatBai("Tin dài quá 500 ký tự")` | Báo lỗi cho riêng khách đó, giữ kết nối |
| Dòng rỗng hoặc chỉ khoảng trắng | ` ` | `BoQua` | Không làm gì |
| `/who` | `/who` | `Who` | Trả danh sách người đang ở (F09) |
| `/stats` | `/stats` | `Stats` | Trả số tin theo người (F10) |
| `/quit` | `/quit` | `Thoat` | Phát thông báo rời phòng, đóng kết nối (F08) |
| Lệnh không có trong bảng | `/abc`, `/`, `/whoami` | `ThatBai("Lệnh không tồn tại: /abc")` | Báo lỗi, **giữ kết nối** |
| Lệnh trên kèm tham số | `/who abc` | `ThatBai("Lệnh /who không nhận tham số")` | Báo lỗi, giữ kết nối |

Mọi dòng bắt đầu bằng `/` đều được coi là lệnh; vì vậy `/xin chào` là lệnh không tồn tại, không phải tin chat.

## 2. Máy chủ gửi xuống khách

| Khi nào | Nội dung dòng | Chức năng |
|---|---|---|
| Vừa kết nối, mời đặt tên | *(chốt ở F04)* | F04 |
| Tin chat, tin vào/ra | `TinNhan.dinhDang()`: `[HH:mm] Ten: noi dung` hoặc `[HH:mm] *** An đã vào phòng` | F01, F07 |
| Lỗi (`KetQua.ThatBai`) | *(dạng dòng lỗi chốt ở F08)* | F08 |
| Trả lời `/who`, `/stats` | *(chốt ở F09, F10)* | F09, F10 |

Các ô *chốt ở…* được điền khi làm chức năng tương ứng.
