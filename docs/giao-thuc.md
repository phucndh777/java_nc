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
| `/w tên nội dung` | `/w Binh chào riêng` | `GuiRieng("Binh", "chào riêng")` | Gửi tin riêng cho Binh (M01) |
| `/w` thiếu tên hoặc nội dung | `/w`, `/w Binh` | `ThatBai("Cách dùng: /w tên nội dung")` | Báo lỗi, giữ kết nối |
| `/join tên-phòng` | `/join game` | `Join("game")` | Chuyển sang phòng game, chưa có thì tạo (M02) |
| `/join` thiếu tên phòng | `/join` | `ThatBai("Cách dùng: /join tên-phòng")` | Báo lỗi, giữ kết nối |
| Lệnh không có trong bảng | `/abc`, `/`, `/whoami` | `ThatBai("Lệnh không tồn tại: /abc")` | Báo lỗi, **giữ kết nối** |
| Lệnh trên kèm tham số | `/who abc` | `ThatBai("Lệnh /who không nhận tham số")` | Báo lỗi, giữ kết nối |

Mọi dòng bắt đầu bằng `/` đều được coi là lệnh; vì vậy `/xin chào` là lệnh không tồn tại, không phải tin chat.

## 2. Máy chủ gửi xuống khách

| Khi nào | Nội dung dòng | Chức năng |
|---|---|---|
| Vừa kết nối, và sau mỗi lần tên bị từ chối | `Nhập tên của bạn:` | F04 |
| Tên được nhận | `Chào mừng An vào phòng!` | F04 |
| Tin chat, tin vào/ra | `TinNhan.dinhDang()`: `[HH:mm] Ten: noi dung` hoặc `[HH:mm] *** An đã vào phòng` | F01, F07 |
| Lỗi (`KetQua.ThatBai`) | `Lỗi: ` + lý do, ví dụ `Lỗi: Tên An đã có người dùng`, `Lỗi: Lệnh không tồn tại: /abc` | F04, F08 |
| Có người rời phòng (`/quit`, đóng cửa sổ, mất mạng) | `[HH:mm] *** An đã rời phòng` (gửi cho những người còn lại) | F08 |
| Trả lời `/who` (chỉ gửi cho người hỏi) | `Đang ở trong phòng (2 người): An, Binh` | F09 |
| Trả lời `/stats` (chỉ gửi cho người hỏi) | `Thống kê số tin: An 2, Binh 1` | F10 |
| Tin riêng (gửi cho người nhận và người gửi) | `[HH:mm] (riêng) An → Binh: chào riêng` | M01 |
| `/join` thành công (chỉ gửi cho người chuyển) | `Bạn đã sang phòng game` | M02 |

### Đặt tên (F04)

Khách gửi một dòng là tên. Máy chủ bỏ khoảng trắng hai đầu rồi kiểm (`KiemTraTen`):
1–20 ký tự, chỉ gồm chữ (kể cả tiếng Việt có dấu), số và `_`; tên không phân biệt hoa thường
khi so trùng (`An` trùng `an`). Sai hoặc trùng → `Lỗi: …` rồi hỏi lại, không giới hạn số lần.
Khách ngắt kết nối hoặc gửi `/quit` (không phân biệt hoa thường) khi đang hỏi tên → máy chủ
đóng kết nối, không giữ tên nào, không thông báo ra (F13: trước đó `/quit` bị coi là tên sai nên
máy khách F11 treo).

```
S: Nhập tên của bạn:
C: An Binh
S: Lỗi: Tên chỉ gồm chữ, số và dấu _
S: Nhập tên của bạn:
C: An
S: Chào mừng An vào phòng!
```

### Vào phòng và phát tin (F07)

Ngay sau dòng chào, máy chủ gửi riêng cho người mới tối đa 20 tin CHAT gần nhất (cũ trước),
rồi báo cả phòng (kể cả người mới) dòng `[HH:mm] *** An đã vào phòng`.
Mỗi tin chat được gửi tới **mọi người trong phòng, kể cả người gửi**. Khách nào ghi không được
(`checkError()` trả true) thì bị gỡ khỏi phòng, những người khác vẫn nhận tin.

```
S: Chào mừng Binh vào phòng!
S: [09:00] An: xin chào          (lịch sử)
S: [09:01] An: có ai không       (lịch sử)
S: [09:05] *** Binh đã vào phòng
```

### Vòng đọc và rời phòng (F08)

Sau khi vào phòng, mỗi dòng khách gửi được `BoPhanTichLenh` phân tích (mục 1). Lỗi được báo riêng
cho khách đó bằng `Lỗi: …` và **kết nối vẫn giữ**. `/quit`, đóng cửa sổ (`readLine()` trả `null`)
hay mất mạng (`SocketException`) đều kết thúc phiên: máy chủ gỡ tên, báo những người còn lại
`*** An đã rời phòng` **đúng một lần**, rồi đóng socket. Khách rời khi chưa đặt tên xong thì không có
thông báo ra.

```
C(An): /abc
S(An): Lỗi: Lệnh không tồn tại: /abc
C(An): /quit
S(Binh): [09:10] *** An đã rời phòng
```

### Lệnh /who (F09)

Máy chủ trả **một dòng, chỉ cho người hỏi**: số người rồi các tên (đúng như lúc đặt), sắp A→Z không
phân biệt hoa thường, cách nhau bằng `, `. Người hỏi cũng có trong danh sách; chỉ có một mình thì
`Đang ở trong phòng (1 người): An`. Người đã rời hoặc chưa đặt tên xong không có trong danh sách.
`/who` kèm tham số → `Lỗi: Lệnh /who không nhận tham số`.

```
C(Binh): /who
S(Binh): Đang ở trong phòng (3 người): An, Binh, chi
```

### Lệnh /stats (F10)

Máy chủ trả **một dòng, chỉ cho người hỏi**: số tin chat của từng người, đếm trên **mọi tin đã
phát** từ lúc máy chủ bật (không chỉ 20 tin của lịch sử). Tin vào/ra và các lệnh không tính;
người đã rời vẫn được tính. Sắp giảm dần theo số tin, bằng nhau thì theo tên A→Z không phân biệt
hoa thường. Chưa có tin chat nào thì `Thống kê số tin: chưa có tin nào`.
`/stats` kèm tham số → `Lỗi: Lệnh /stats không nhận tham số`.

```
C(Binh): /stats
S(Binh): Thống kê số tin: An 2, Binh 1
```

### Tin riêng /w (M01)

`/w tên nội dung`: từ đầu tiên sau `/w` là tên người nhận (không phân biệt hoa thường), phần còn lại
là nội dung (tối đa 500 ký tự). Dòng `[HH:mm] (riêng) An → Binh: nội dung` được gửi cho **người nhận và
người gửi**, không ai khác; tên người nhận hiện đúng như lúc đặt. Tin riêng **không** vào lịch sử 20 tin,
**không** tính vào `/stats` và **không** ghi vào nhật ký CSV.

| Tình huống | Người gửi nhận |
|---|---|
| Không có ai tên đó (chưa vào, đã rời, vừa mất kết nối) | `Lỗi: Không có ai tên Dung trong phòng` |
| Gửi cho chính mình | `Lỗi: Không thể gửi tin riêng cho chính mình` |
| Thiếu tên hoặc nội dung | `Lỗi: Cách dùng: /w tên nội dung` |

```
C(An):   /w binh tối nay đi ăn không?
S(Binh): [20:15] (riêng) An → Binh: tối nay đi ăn không?
S(An):   [20:15] (riêng) An → Binh: tối nay đi ăn không?
```

### Nhiều phòng /join (M02)

Mới vào, ai cũng ở phòng `chung`. `/join tên-phòng` chuyển sang phòng đó; phòng chưa có thì được tạo.
Tên phòng theo đúng luật tên người (1–20 ký tự chữ, số, `_`), không phân biệt hoa thường
(`/join GAME` vào phòng `game`), và hiện đúng như lúc tạo. Phòng không còn ai **vẫn được giữ** cùng 20 tin
gần nhất của nó.

- Mỗi phòng có danh sách người và **lịch sử 20 tin riêng**. Tin chat, thông báo vào/ra và `/who` chỉ
  trong phòng hiện tại.
- Khi chuyển: phòng cũ nhận `*** An đã rời phòng`; người chuyển nhận `Bạn đã sang phòng game`, rồi tối đa
  20 tin của phòng mới, rồi cả phòng mới (kể cả người chuyển) nhận `*** An đã vào phòng`.
- Tên người vẫn không trùng trên **toàn máy chủ**; `/w` gửi được tới người ở phòng khác; `/stats` và
  nhật ký CSV tính mọi phòng (tệp CSV không có cột phòng).
- Rời máy chủ (`/quit`, mất mạng) chỉ báo người cùng phòng.

| Tình huống | Người gõ nhận |
|---|---|
| `/join` phòng đang ở (`/join chung` khi đang ở `chung`) | `Lỗi: Bạn đang ở phòng chung` |
| Tên phòng sai luật | `Lỗi: Tên phòng không hợp lệ: Tên chỉ gồm chữ, số và dấu _` |
| Thiếu tên phòng | `Lỗi: Cách dùng: /join tên-phòng` |

```
C(An):   /join game
S(Binh): [21:00] *** An đã rời phòng          (Binh ở phòng chung)
S(An):   Bạn đã sang phòng game
S(An):   [20:58] Chi: ai chơi không           (lịch sử phòng game)
S(An):   [21:00] *** An đã vào phòng
S(Chi):  [21:00] *** An đã vào phòng
```
