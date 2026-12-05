# Danh sách chức năng: Đ28 Phòng chat nhóm TCP

> **Bản nháp do AI soạn.** Nhóm phải dò lại từng dòng với đề (trang 17 của tệp đề tài) và
> luật chung (mục 1.2). Đề không có mục "Trường hợp biên": cột đó là **suy luận** của AI,
> nhóm cần duyệt, thêm hoặc bỏ.

## 1. Yêu cầu của đề (tóm tắt)

| Phần | Nội dung |
|---|---|
| Mô tả | Nhiều người trò chuyện qua một máy chủ. |
| Ứng dụng mạng | **Đặt tên khi vào**; **phát tin tới mọi người**; lệnh **`/who`**; **thông báo vào ra**. |
| Đồng thời | **Mỗi khách một luồng**; **danh sách kết nối an toàn luồng**; **đóng tài nguyên đúng khi khách rời**. |
| Dữ liệu và Streams | Danh sách người đang ở; **hai mươi tin gần nhất** cho người mới vào; **thống kê số tin theo người bằng Streams**. |
| Kỹ thuật bắt buộc | `ServerSocket`, `ConcurrentHashMap` tên → socket, `Deque` tin gần nhất, `PrintWriter` tự đẩy (autoFlush). |
| Mở rộng | Tin riêng `/w tên` và nhiều phòng `/join`. |
| Luật chung (mục 1.2) | JDK 17+, chỉ thư viện chuẩn; tổ chức theo gói, README, đóng gói jar; lưu dữ liệu bằng tệp văn bản/CSV/tuần tự hoá; **ít nhất một record, một enum, một ngoại lệ tự định nghĩa, try-with-resources khi mở tệp hoặc socket**. Nhóm D: **giao thức phải ghi thành bảng lệnh trong báo cáo**. |

Thiếu một kỹ thuật bắt buộc thì tiêu chí Kỹ thuật tối đa 50%. Mở rộng chỉ tính điểm khi ba mục
Ứng dụng mạng, Đồng thời, Dữ liệu và Streams đã xong.

## 2. Bảng chức năng (sắp theo thứ tự nên làm)

Cột **Nguồn**: `Mạng` / `Đồng thời` / `Dữ liệu` / `Kỹ thuật` = phần bắt buộc của đề;
`Luật chung` = mục 1.2; `Mở rộng` = làm sau cùng.
Cột **Kỹ thuật Java** lấy theo Bảng 1.1 (nội dung từng chương).

| Mã | Chức năng | Nguồn | Trường hợp biên (suy luận) | Kỹ thuật Java (chương) | Phụ thuộc | Người phụ trách |
|---|---|---|---|---|---|---|
| F01 | **Mô hình dữ liệu**: enum `LoaiTin` (CHAT, VAO, RA, HE_THONG; RIENG cho mở rộng); record `TinNhan(nguoiGui, noiDung, thoiDiem, loai)` | Dữ liệu, Luật chung | Constructor gọn của record chặn `null`; nội dung rỗng/chỉ khoảng trắng; tin quá dài (chốt giới hạn) | record, enum (Ch6); java.time `LocalDateTime` (Ch6) | — | TV1 |
| F02 | **Kiểu kết quả dùng chung và ngoại lệ tự định nghĩa** (đã chốt ở bước 2: sealed `KetQua`): `KetQua.ThanhCong` / `KetQua.ThatBai` cho mọi phép nghiệp vụ; `LuuTruException` chỉ cho lỗi đọc ghi tệp (dùng ở F12) | Luật chung | `ThatBai` có lý do null, rỗng hoặc chỉ khoảng trắng → chặn (thông báo lỗi phải rõ để gửi lại cho khách); `ThanhCong` có giá trị null → chặn | sealed interface, record, switch pattern, ngoại lệ tự định nghĩa (Ch6) | F01 | TV1 |
| F03 | **Phân tích dòng khách gửi (giao thức)**: dòng bắt đầu `/` là lệnh (`/who`, `/stats`, `/quit`), còn lại là tin chat. Bảng lệnh giao thức: `docs/giao-thuc.md` | Mạng, Luật chung (nhóm D) | Dòng rỗng/chỉ khoảng trắng → `YeuCau.BoQua`; lệnh không có (`/abc`, `/`, `/xin chào`) → `ThatBai`, **không** ngắt kết nối; `/WHO` = `/who`; thừa khoảng trắng hai đầu → bỏ; lệnh kèm tham số (`/who abc`) → `ThatBai`; tin chat dài quá 500 ký tự → `ThatBai`; dấu `/` ở giữa tin (`1/2`) vẫn là tin. Ký tự `\n` không thể có trong một dòng vì `readLine()` đã cắt | switch expression, sealed record `YeuCau` (Ch6); String (Ch1) | F01, F02 | TV1 |
| F04 | **Đặt tên khi vào**: hỏi tên, kiểm hợp lệ, giữ chỗ tên. Luật tên: bỏ khoảng trắng hai đầu, 1–20 ký tự, chỉ chữ (kể cả có dấu), số, `_` | Mạng | Tên rỗng, có khoảng trắng, quá dài (20 nhận, 21 từ chối), có ký tự `/` hay ký hiệu khác; **tên đã có người dùng** (kể cả khác hoa thường) → `Lỗi: …` rồi hỏi lại; **hai người cùng đặt một tên cùng lúc** → chỉ một người được (dùng `putIfAbsent`, không dùng "kiểm rồi thêm"; test ở F05); khách ngắt kết nối khi đang hỏi tên → `ThatBai`, không giữ tên | ConcurrentHashMap `putIfAbsent` (Ch3, Ch4) | F02, F05 | TV1 |
| F05 | **Danh sách kết nối an toàn luồng**: `ConcurrentHashMap` tên → nơi nhận (`NoiNhan`, tầng mạng bọc `PrintWriter` của socket); thêm (`putIfAbsent`, trùng tên → `ThatBai`), xoá, lấy danh sách tên (sắp A→Z) và nơi nhận (đều là bản chụp) | Đồng thời, Kỹ thuật | Xoá tên không có → không làm gì; **tên khác hoa thường là trùng** (`An`/`an`), hiển thị đúng chữ người đầu tiên gõ; duyệt danh sách để phát tin trong khi có người vào/ra → không `ConcurrentModificationException`; nhiều luồng thêm/xoá cùng lúc không mất người; nhiều luồng cùng đăng ký một tên → đúng một người được | ConcurrentHashMap (Ch3, Ch4) | F01 | TV1 |
| F06 | **Lịch sử 20 tin gần nhất**: `ArrayDeque<TinNhan>`, thêm cuối, quá 20 thì bỏ đầu; lấy bản sao để gửi cho người mới | Dữ liệu, Kỹ thuật | Chưa có tin nào; đúng 20 tin; tin thứ 21 đẩy tin cũ nhất ra; `ArrayDeque` **không** an toàn luồng → `synchronized` khi thêm và khi chép; **chỉ lưu tin CHAT** (tin vào/ra/hệ thống bị bỏ qua, không đẩy tin chat ra); giới hạn ≤ 0 → `IllegalArgumentException` | Deque/ArrayDeque (Ch3); synchronized (Ch4) | F01 | TV1 |
| F07 | **Phát tin tới mọi người (broadcast)** qua `PrintWriter` tự đẩy (`new PrintWriter(out, true)`); người mới vào nhận lịch sử rồi cả phòng nhận `*** An đã vào phòng` | Mạng, Kỹ thuật | Chưa có ai khác trong phòng; **gửi cho cả người gửi**; một khách đã chết → `checkError()` trả true → gỡ đúng khách đó (so `==`, không theo tên), vẫn gửi cho người khác, lần sau không gửi nữa; hai luồng cùng ghi vào một `PrintWriter` → dòng không lẫn; thông báo vào không lưu lịch sử | PrintWriter autoFlush (Ch5); ConcurrentHashMap `values()` (Ch3, Ch4); synchronized (Ch4) | F05, F06 | TV1 |
| F08 | **Máy chủ TCP, mỗi khách một luồng**: `ServerSocket.accept()` vòng lặp, mỗi kết nối một luồng trong `ExecutorService` (`newCachedThreadPool`); vòng đời: đặt tên → gửi 20 tin gần nhất → **thông báo vào** → vòng đọc tin → **thông báo ra** → dọn dẹp; luồng đọc/ghi socket dùng UTF-8 | Mạng, Đồng thời, Kỹ thuật | Khách đóng cửa sổ đột ngột (`readLine()` trả `null`, `SocketException` khi bị reset) → vẫn gỡ tên, thông báo ra, đóng socket (try-with-resources / `finally`); thông báo ra chỉ một lần (kể cả khi F07 đã gỡ khách chết); khách chưa đặt tên xong mà rời → không thông báo ra; lệnh sai → `Lỗi: …`, giữ kết nối; `/who`, `/stats` tạm trả `Lỗi: Lệnh … chưa hỗ trợ` (F09, F10 thay); ≥ 2 khách đồng thời; tắt máy chủ đóng `ServerSocket`; cổng bị chiếm → `chay()` ném `IOException` | ServerSocket, Socket, đa luồng phục vụ nhiều client (Ch5); Thread/Runnable, ExecutorService (Ch4); try-with-resources (Ch6) | F03–F07 | TV1 |
| F09 | **Lệnh `/who`**: trả danh sách người đang ở | Mạng, Dữ liệu | Chỉ có một mình → `Đang ở trong phòng (1 người): An`; sắp xếp theo tên (không phân biệt hoa thường) để kết quả ổn định khi test; chỉ gửi cho người hỏi; người đã rời, tên bị từ chối không có trong danh sách | Streams `sorted`, `Collectors.joining`, Comparator (Ch2, Ch3) | F05, F08 | TV2 |
| F10 | **Thống kê số tin theo người bằng Streams**: đếm trên toàn bộ tin đã nhận (không chỉ 20 tin gần nhất), in bằng lệnh `/stats`, chỉ gửi cho người hỏi (đã chốt) | Dữ liệu | Chưa có tin nào → `Thống kê số tin: chưa có tin nào`; người đã rời vẫn được tính; tin vào/ra không tính; sắp giảm dần theo số tin rồi theo tên (A→Z, không phân biệt hoa thường); nhiều luồng ghi cùng lúc → `synchronized` | `Collectors.groupingBy` + `counting`, Comparator (Ch2, Ch3) | F06, F08 | TV2 |
| F11 | **Máy khách console**: kết nối, một luồng đọc bàn phím gửi đi (luồng nền daemon), một luồng nhận tin in ra; socket UTF-8 | Mạng | Máy chủ chưa bật → `Không kết nối được tới máy chủ host:cổng. Máy chủ đã bật chưa?`; máy chủ tắt giữa chừng (đóng thường hoặc reset) → `Máy chủ đã đóng kết nối.`, khách kết thúc sạch dù bàn phím đang chờ; gõ `/quit` (không phân biệt hoa thường) hoặc hết bàn phím (Ctrl+Z) → gửi `/quit`, máy chủ đóng kết nối, in `Tạm biệt!`, cả hai luồng kết thúc; `/quit ngay` không thoát; không in stack trace | Socket, BufferedReader, PrintWriter (Ch5); Thread (Ch4); try-with-resources (Ch6) | F08 | TV2 |
| F12 | **Ghi nhật ký chat ra tệp** `data/nhat-ky-chat.csv` (thời điểm, người gửi, loại, nội dung); có thể nạp lại để tính F10 | Luật chung (lưu tệp, try-with-resources) | Thư mục `data/` chưa có → tự tạo; nội dung chứa dấu phẩy/ngoặc kép/xuống dòng → thoát CSV; nhiều luồng ghi cùng lúc → `synchronized`; ghi lỗi → tin vẫn phát, máy chủ in `Lỗi ghi nhật ký: …` (đã chốt); bật máy chủ → nạp lại tệp vào thống kê F10 (đã chốt), tệp hỏng → báo lỗi, thống kê bắt đầu từ 0 | `Files.newBufferedWriter` trong try-with-resources, java.time (Ch6); synchronized (Ch4) | F01, F08 | TV2 |
| F13 | **Điểm vào và đóng gói**: lớp chạy máy chủ (cổng), lớp chạy máy khách (host, cổng); README; jar | Luật chung | Cổng đang bị chiếm → `Lỗi: Cổng N đang bị chiếm…`, không stack trace; thiếu tham số → mặc định `localhost 5000`; cổng gõ sai (`abc`, `0`, `70000`, rỗng) → `Lỗi: Cổng phải là số nguyên từ 1 đến 65535: <đã gõ>` kèm cách dùng rồi dừng; hai jar `may-chu.jar`, `may-khach.jar` build bằng `dong-goi.bat`; gõ `/quit` khi đang hỏi tên → máy chủ đóng kết nối (lỗi tìm thấy khi chạy jar) | jar (Ch6); `main` (Ch1) | F08, F11 | Cả hai |
| M01 | **Mở rộng 1: tin riêng `/w tên nội dung`** | Mở rộng | Người nhận không tồn tại/đã rời → `Không có ai tên … trong phòng`; gửi cho chính mình → báo lỗi (đã chốt); thiếu nội dung → `Cách dùng: /w tên nội dung`; người gửi nhận lại cùng dòng `(riêng) An → Binh: …` (đã chốt); tin riêng không vào lịch sử chung, không tính `/stats`, không ghi nhật ký CSV (đã chốt) | ConcurrentHashMap `get` (Ch3, Ch4); enum `LoaiTin.RIENG` (Ch6) | F03, F05, F07 | TV2 |
| M02 | **Mở rộng 2: nhiều phòng `/join tên-phòng`**: `ConcurrentHashMap<String, Phong>`, mỗi phòng có danh sách người và 20 tin riêng | Mở rộng | Mới vào ở phòng `chung`; phòng chưa có → tạo; tên phòng theo luật tên, không phân biệt hoa thường; phòng trống → **giữ** cùng lịch sử (đã chốt); vào phòng đang ở → `Bạn đang ở phòng …` (đã chốt); `/who` chỉ trong phòng hiện tại; thông báo vào/ra đúng phòng; `/w`, `/stats`, nhật ký CSV tính toàn máy chủ (đã chốt) | ConcurrentHashMap `computeIfAbsent` (Ch3, Ch4); Deque (Ch3) | F05–F09 | TV1 + TV2 |

## 3. Kiểm tra độ phủ kỹ thuật bắt buộc

| Kỹ thuật bắt buộc / luật chung | Có ở |
|---|---|
| `ServerSocket` | F08 |
| `ConcurrentHashMap` tên → socket | F05 (F04 dùng `putIfAbsent`) |
| `Deque` tin gần nhất | F06 |
| `PrintWriter` tự đẩy | F07, F11 |
| Mỗi khách một luồng | F08 |
| Thống kê bằng Streams | F10 (F09 dùng thêm) |
| record | F01 |
| enum | F01, F03 |
| Ngoại lệ tự định nghĩa | F02 (`LuuTruException`, ném ở F12) |
| try-with-resources khi mở tệp/socket | F08, F11, F12 |
| Lưu dữ liệu bằng tệp | F12 |
| Bảng lệnh giao thức (nhóm D) | F03 |
| README, jar | F13 |

## 4. Mốc theo lịch (Bảng 1.2, 1.4)

- **Demo tuần 8** (nhóm D: "máy chủ nhận một khách, giao thức đã ghi thành bảng"): F01–F08 chạy với **một** khách, bảng lệnh giao thức xong.
- **Tuần 9–11**: nhiều khách đồng thời, F09–F13, test đồng thời cho F04/F05/F06, rồi M01, M02.

## 5. Điểm nhóm cần tự chốt trước bước 2

1. ~~Cách diễn đạt thất bại dùng chung (F02).~~ Đã chốt: sealed interface `KetQua`.
2. ~~Tin của người gửi có được phát lại cho chính họ không (F07).~~ Đã chốt: có, gửi cho cả người gửi.
3. ~~Lịch sử 20 tin gồm cả tin vào/ra hay chỉ tin chat (F06).~~ Đã chốt: chỉ tin CHAT.
4. ~~Thống kê in ở đâu: lệnh `/stats` cho khách hay console máy chủ (F10).~~ Đã chốt: lệnh `/stats`, chỉ gửi cho người hỏi.
5. ~~Mỗi khách dùng `new Thread` hay `ExecutorService` (F08); đề ghi "mỗi khách một luồng", cả hai cách đều đạt.~~ Đã chốt: `ExecutorService` (`newCachedThreadPool`).
6. Phân công TV1 (máy chủ) / TV2 (khách, thống kê, tệp) ở trên chỉ là gợi ý.
