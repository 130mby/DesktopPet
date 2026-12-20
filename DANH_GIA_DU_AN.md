# DesktopPet: đánh giá dự án và hướng dẫn nâng cấp (version 1 → version 2)

## Mục lục

1. [Dự án làm gì?](#1-dự-án-làm-gì)
2. [Cách chạy](#2-cách-chạy)
3. [Version 1 hoạt động như thế nào?](#3-version-1-hoạt-động-như-thế-nào)
4. [Điểm mạnh của version 1](#4-điểm-mạnh-của-version-1)
5. [Điểm yếu của version 1 (và vì sao đó là vấn đề)](#5-điểm-yếu-của-version-1-và-vì-sao-đó-là-vấn-đề)
6. [Version 2 đã thay đổi gì?](#6-version-2-đã-thay-đổi-gì)
7. [Các nguyên tắc best practice rút ra](#7-các-nguyên-tắc-best-practice-rút-ra)
8. [Đã kiểm chứng gì, chưa kiểm chứng gì](#8-đã-kiểm-chứng-gì-chưa-kiểm-chứng-gì)
9. [Hướng phát triển tiếp theo](#9-hướng-phát-triển-tiếp-theo)
10. [Bài tập gợi ý](#10-bài-tập-gợi-ý)
11. [Bảng thuật ngữ](#11-bảng-thuật-ngữ)

---

## 1. Dự án làm gì?

Một **thú cưng ảo trên màn hình**: nhân vật hoạt hình tên **Tara** hiện trong một cửa sổ không viền, trong suốt.

| Thao tác | Phản ứng |
|---|---|
| Để nhân vật yên | Ban ngày đứng yên (`idle0`), từ 19h đi ngủ (`rest`) |
| Rê chuột lên người | Ban ngày: hoạt hình `hover`. Ban đêm: vẫn ngủ |
| Click | Nhân vật "đáp lại" (`call0` / `restCall`) và bật/tắt menu |
| Kéo chuột trên người | "Vuốt ve" (`pet0` / `restPet`) |
| Chuột rời cửa sổ | Menu tự đóng |
| Bấm nút thoát ở menu | Đóng ứng dụng |

**Công nghệ:** Java + JavaFX (thư viện giao diện đồ họa).

**Cấu trúc kho mã:**

```
DesktopPet/
├── DANH_GIA_DU_AN.md      ← tài liệu này
├── version1/              ← bản gốc (đã thêm comment giải thích, KHÔNG đổi hành vi)
│   ├── code/              ← *.java (và *.class đã biên dịch)
│   └── src/               ← ảnh nhân vật, icon
└── version2/              ← bản viết lại theo best practice
    ├── pom.xml            ← khai báo dự án Maven
    └── src/
        ├── main/java/com/desktoppet/...
        ├── main/resources/   ← ảnh nằm ở đây
        └── test/java/...     ← unit test
```

---

## 2. Cách chạy

### Version 2 (khuyên dùng)

Cần: **JDK 21 trở lên** và **Maven**.

```bash
cd version2
mvn test            # chạy unit test
mvn javafx:run      # chạy ứng dụng
```

Maven tự tải JavaFX và JUnit. Không phụ thuộc thư mục đang đứng khi chạy ảnh.

> Muốn chọn nhân vật khác (khi đã thêm thư mục ảnh): `mvn javafx:run -Djavafx.args="--character=ten"`

### Version 1

Cần JDK và JavaFX SDK tải riêng. **Phải đứng trong `version1/code/`** vì đường dẫn ảnh là `../src/...`:

```bash
cd version1/code
javac --module-path <duong-dan-javafx-sdk>/lib --add-modules javafx.controls *.java
java  --module-path <duong-dan-javafx-sdk>/lib --add-modules javafx.controls Launcher
```

Việc phải tự tải JavaFX và tự gõ lệnh dài chính là một lý do version 2 dùng Maven (xem mục 5.8).

---

## 3. Version 1 hoạt động như thế nào?

### 3.1. Bức tranh tổng thể

```
Launcher ─▶ DesktopPet (cửa sổ) ─▶ TaraPane ─▶ CharacterPane (làm gần như mọi thứ)
                                                   ├── MenuPane ─▶ ExitIcon
                                                   └── 7 EventHandler (idle0, rest, hover, call0, restCall, pet0, restPet)
```

**JavaFX chia giao diện thành 3 tầng:** `Stage` (cửa sổ) → `Scene` (nội dung) → các `Node` (ảnh, nút, khung...).

### 3.2. Hoạt hình hoạt động ra sao?

Hoạt hình = **lật các bức ảnh liên tiếp** như phim hoạt hình giấy:

```
idle0/0.png → idle0/1.png → ... → idle0/8.png → quay lại 0.png → ...
```

`Timeline` (bộ đếm của JavaFX) cứ **125 ms** gọi một đoạn code đổi sang ảnh kế tiếp. 1000 ÷ 125 = **8 khung hình/giây**.

### 3.3. Vì sao có "vòng tròn vô hình" ở giữa?

Cửa sổ rộng 250×150 nhưng nhân vật chỉ chiếm phần giữa. Nếu cả cửa sổ đều phản ứng với chuột thì rất khó chịu (chuột lướt qua góc trống cũng làm nhân vật nhảy). Vòng tròn bán kính 40 px (opacity 0, vẫn nhận chuột) giới hạn vùng "chạm vào người".

---

## 4. Điểm mạnh của version 1

| # | Điểm mạnh | Vì sao đáng khen |
|---|---|---|
| 1 | Code ngắn (~290 dòng), có comment, dễ đọc | Người mới vào hiểu được trong một buổi chiều |
| 2 | Chia class có chủ đích (Launcher, App, Pane, Menu, Icon) | Biết tách trách nhiệm là kỹ năng nền tảng |
| 3 | Dùng `Timeline` | Đây là cách **đúng** của JavaFX để làm hoạt hình; chạy trên luồng giao diện nên an toàn |
| 4 | `playAnimation` có `cycles` + `onFinished` | Một hàm dùng được cho cả "lặp mãi" lẫn "phát một lần rồi làm tiếp việc khác" |
| 5 | Dọn `Timeline` cũ trước khi tạo mới | Tránh hai hoạt hình đổi ảnh chồng lên nhau và tránh rò rỉ |
| 6 | `isStillSincePress()` | Tách "click" khỏi "kéo". Nhiều người mới bỏ sót chi tiết này |
| 7 | Vòng tròn tương tác vô hình | Trải nghiệm tự nhiên hơn nhiều so với cả cửa sổ nhạy chuột |
| 8 | Có `Launcher` riêng | Mẹo chuẩn để tránh lỗi *"JavaFX runtime components are missing"* khi đóng gói `.jar` |
| 9 | Chế độ ngày/đêm | Tạo "cá tính" cho nhân vật: tính năng sáng tạo |
| 10 | Menu tự đóng khi chuột rời, tooltip, hiệu ứng nhấn | Chi tiết UX tốt |
| 11 | Ảnh xếp thư mục theo hành động, đánh số liên tiếp | Quy ước rõ ràng; đây chính là nền để version 2 **tự đếm** số khung |

---

## 5. Điểm yếu của version 1 (và vì sao đó là vấn đề)

Ký hiệu: 🔴 nghiêm trọng · 🟡 nên sửa · 🟢 nhỏ.

### 5.1. 🔴 Đường dẫn tương đối `"../src/chara/tara/"`

- **Vấn đề:** Đường dẫn tính từ *"thư mục bạn đang đứng khi gõ lệnh"*. Đứng sai chỗ → không thấy ảnh. Đóng gói `.jar` → hỏng hẳn vì ảnh không còn là file riêng trên đĩa.
- **Vì sao nghiêm trọng:** App chạy được trên máy tác giả nhưng "hỏng" trên máy người khác. Đây là kiểu lỗi "máy em chạy được mà".
- **Cách làm đúng:** Để ảnh trong `src/main/resources/` rồi đọc bằng `getClass().getResource("/chara/tara/...")`. Java tìm trong **classpath**, đi kèm `.jar`.
- **Version 2:** [`Resources.java`](version2/src/main/java/com/desktoppet/Resources.java).

### 5.2. 🔴 Nạp ảnh từ ổ đĩa ở MỖI khung hình

- **Vấn đề:** `new Image(new File(...))` chạy 8 lần mỗi giây, mãi mãi, cho cùng một số ảnh.
- **Vì sao tệ:** Đọc đĩa chậm hơn đọc RAM nhiều lần. Việc này nằm trên *luồng giao diện* nên có thể làm giao diện giật. Ảnh cũng không được tái sử dụng.
- **Cách làm đúng:** Nạp **một lần** lúc khởi động, giữ trong `List<Image>`, rồi chỉ lấy ra dùng.
- **Version 2:** [`Animation.java`](version2/src/main/java/com/desktoppet/pet/Animation.java) và [`PetSprites.java`](version2/src/main/java/com/desktoppet/pet/PetSprites.java).

### 5.3. 🔴 Số khung hình viết cứng (`% 9`, `% 8`, `% 7`, `% 4`, `% 20`)

- **Vấn đề:** Số khung của mỗi hoạt hình bị gõ thẳng vào code. Cả `4` và `20` ở chỗ gọi `playAnimation(call0, 4, ...)` cũng vậy.
- **Vì sao tệ:** Họa sĩ thêm một ảnh mới mà lập trình viên quên sửa số → ảnh mới không bao giờ hiện, hoặc chương trình tìm ảnh không tồn tại. Đây là **một sự thật được lưu ở hai nơi** (số file ảnh *và* con số trong code), nên sớm muộn chúng lệch nhau.
- **Nguyên tắc:** *Single source of truth* (một sự thật, một nơi). Số khung chính là số file ảnh, nên cứ đếm file.
- **Version 2:** `Animation.load` đọc `0.png, 1.png, ...` cho đến khi hết.

### 5.4. 🟡 Lặp code: bảy handler gần giống hệt nhau

- **Vấn đề:** `idle0`, `rest`, `hover`, `call0`, `restCall`, `pet0`, `restPet` chỉ khác tên thư mục và số khung.
- **Nguyên tắc DRY** (*Don't Repeat Yourself*): muốn thêm hoạt hình thứ 8 phải copy-paste lần nữa, và nếu có lỗi thì phải sửa 7 chỗ.
- **Version 2:** một class `Animation` + một `AnimationPlayer` dùng cho mọi hoạt hình.

### 5.5. 🟡 Cờ `boolean clock` và `if (clock) ... else ...` khắp nơi

- **Vấn đề:** Tên `clock` không nói lên nghĩa (true là gì?). Cặp "ngày/đêm" × "trạng thái" bị trộn thành 7 biến phẳng.
- **Cách làm đúng:** Dùng `enum` cho các tập giá trị cố định. `TimeOfDay.NIGHT` tự mô tả.
- **Version 2:** [`TimeOfDay`](version2/src/main/java/com/desktoppet/pet/TimeOfDay.java) × [`PetState`](version2/src/main/java/com/desktoppet/pet/PetState.java) → ra đúng một thư mục ảnh. Không còn `if (clock)`.

### 5.6. 🟡 Lỗi thứ tự khởi tạo (constructor lớp cha chạy trước lớp con)

- **Vấn đề:** Khi `new TaraPane()`: (1) `super()` của `CharacterPane` chạy trước và **đã bắt đầu phát hoạt hình** với `url = ".../null/"`; (2) chỉ sau đó `setUrl(".../tara/")` mới chạy. Khung đầu tiên thử đọc ảnh ở thư mục `null` không tồn tại. Các khung sau tự đúng vì lấy `url` mới. (Trên lý thuyết app "vẫn chạy" nên khó phát hiện.)
- **Bài học:** Đừng để constructor lớp cha làm việc phụ thuộc vào dữ liệu mà lớp con sẽ cấp *sau*. Hãy truyền dữ liệu vào constructor.
- **Version 2:** `PetView(PetSprites sprites)` nhận ảnh đã nạp sẵn ngay trong constructor.

### 5.7. 🟡 `TaraPane` là kế thừa không cần thiết

- **Vấn đề:** Class chỉ để gán một chuỗi. Mỗi nhân vật mới sẽ cần một class mới.
- **Nguyên tắc:** *Composition over inheritance* (ghép hơn kế thừa). Nhân vật khác nhau ở **dữ liệu** (bộ ảnh), không phải ở **hành vi**.
- **Version 2:** Không còn `TaraPane`. Thêm nhân vật = thêm thư mục `resources/chara/<tên>/`.

### 5.8. 🟡 Không có công cụ build, nhiều thứ thiếu

| Thiếu | Hậu quả | Version 2 |
|---|---|---|
| Maven/Gradle | Tự tải JavaFX, tự gõ lệnh dài, không biết cần phiên bản nào | `pom.xml` |
| `.gitignore` | File `.class` bị commit; dễ **lệch** so với mã nguồn | `.gitignore` |
| README | Người mới không biết chạy thế nào | tài liệu này |
| Test | Sửa code không biết có hỏng cũ không | `src/test/...` |
| `package` | Mọi class nằm ở "default package", không tốt cho dự án thật | `com.desktoppet...` |

### 5.9. 🟡 Cửa sổ chưa thật sự trong suốt

- `StageStyle.TRANSPARENT` chỉ cho phép cửa sổ trong suốt. Màu nền mặc định của `Scene` vẫn là **trắng** nên cần `Color.TRANSPARENT` ở Scene.
- *(Mình chưa nhìn thấy cửa sổ version 1 chạy bằng mắt nên đây là suy luận từ cách JavaFX hoạt động.)*

### 5.10. 🟡 Trạng thái dễ lệch

- Click xong luôn về `hover` dù chuột đã rời nhân vật → nhân vật kẹt tư thế "hover" khi không có chuột.
- Ngày/đêm chỉ tính **một lần** lúc mở app → mở lúc 18:59 thì cả đêm vẫn là "ban ngày".
- Vị trí cửa sổ viết cứng `(1030, 520)` → sai trên màn hình nhỏ.
- Cửa sổ không luôn nằm trên cùng → bị cửa sổ khác che.

### 5.11. 🟢 Vấn đề nhỏ

- **Magic number**: `125`, `250`, `150`, `40`, `19`, `-110`... không ai biết nghĩa. → [`AppConfig`](version2/src/main/java/com/desktoppet/AppConfig.java).
- Trường `public` (7 handler) → ai cũng sửa được. Nên `private` mặc định.
- Import `Color` không dùng, hàm `setFrame` không ai gọi, thư mục `idle0ToHover` chưa dùng, đuôi `".png/"` có dấu `/` thừa (Java bỏ qua nên không lỗi).
- Thiếu ảnh thì **im lặng** (nhân vật biến mất, không báo gì). Nguyên tắc *fail fast*: lỗi thì báo ngay và rõ.
- Một class `CharacterPane` làm quá nhiều việc (hoạt hình + chuột + menu + trạng thái + thời gian).

---

## 6. Version 2 đã thay đổi gì?

### 6.1. Sơ đồ class mới

```
Launcher ─▶ DesktopPetApp (dựng cửa sổ)
                │
                ├─ PetSprites.load("tara")  ← nạp ảnh MỘT lần  (dùng Animation, Resources)
                │
                └─ PetView (hành vi nhân vật)
                     ├─ AnimationPlayer  ← chỉ biết "phát lặp / phát một lần"
                     ├─ PetState × TimeOfDay  → tên thư mục ảnh
                     └─ MenuPane ─▶ ExitIcon
```

### 6.2. Bảng đối chiếu v1 → v2

| Version 1 | Version 2 | Vì sao |
|---|---|---|
| `Launcher` | `Launcher` | Giữ nguyên ý tưởng đúng |
| `DesktopPet` | `DesktopPetApp` | Chỉ dựng cửa sổ; thêm trong suốt, luôn nổi, vị trí theo màn hình |
| `CharacterPane` (204 dòng) | `PetView` + `AnimationPlayer` | Mỗi class một việc |
| 7 `EventHandler` | `Animation` + `PetState` + `TimeOfDay` | Hết lặp code, hết số cứng |
| `TaraPane` | `PetSprites.load("tara")` | Dữ liệu, không phải kế thừa |
| `new File("../src/...")` | `Resources.image("/...")` | Chạy ở đâu cũng được; đóng gói được |
| Số rải rác | `AppConfig` | Có tên, chỉnh một chỗ |
| `boolean clock` | `enum TimeOfDay` | Tự mô tả |
| — | `src/test/...` | Có test tự động |
| — | `pom.xml`, `.gitignore` | Build, quản lý phụ thuộc |

### 6.3. Hành vi thay đổi có chủ đích

| Thay đổi | Vì sao |
|---|---|
| Cửa sổ ở **góc dưới phải** màn hình (thay vì 1030,520) | Đúng trên mọi kích thước màn hình |
| **Luôn nổi** trên cùng, nền **trong suốt** | Đúng ý đồ "thú cưng trên màn hình" |
| Tự kiểm tra ngày/đêm **mỗi phút** | Để nhân vật đi ngủ đúng giờ dù mở app từ chiều |
| Sau khi click, quay về HOVER **chỉ khi chuột còn trên người**, nếu không thì IDLE | Hết lỗi kẹt tư thế |
| Menu nằm sát **mép trái** bằng `setAlignment` (thay `setTranslateX(-110)`) | Bỏ số ma thuật |
| Không chép thư mục `idle0ToHover` | Chưa được code nào dùng; còn ở version1 nếu cần |
| Thiếu ảnh → báo lỗi rõ **tên đường dẫn thiếu** rồi thoát | *Fail fast* |

> Phần còn lại (ảnh, tên hành động, các quy tắc 8 khung/giây, 19h là bắt đầu đêm) **giữ nguyên** như version 1.

### 6.4. Version 1 cũng được cập nhật

Mình chỉ **thêm comment** giải thích vào 6 file `.java` của version 1 (kèm lời chỉ ra điểm yếu). **Code không đổi** và vẫn biên dịch được, nên các file `.class` đã commit vẫn khớp.

---

## 7. Các nguyên tắc best practice rút ra

| Nguyên tắc | Nghĩa | Ví dụ trong dự án |
|---|---|---|
| **Single Responsibility** | Mỗi class một việc | `AnimationPlayer` chỉ phát hoạt hình |
| **DRY** | Đừng lặp lại | 7 handler → 1 `Animation` |
| **Single source of truth** | Mỗi sự thật một nơi | Số khung = số file ảnh |
| **Fail fast** | Lỗi thì báo ngay, rõ | `Resources.image` báo đường dẫn thiếu |
| **Composition over inheritance** | Ghép hơn kế thừa | `PetSprites` thay `TaraPane` |
| **Tên có nghĩa** | Đọc tên là hiểu | `isHover`, `TimeOfDay.NIGHT` |
| **Không magic number** | Đặt tên hằng | `AppConfig.FRAME_DURATION` |
| **Encapsulation** | Mặc định `private` | Các trường của `PetView` đều private |
| **Dễ test** | Tách logic khỏi "đồng hồ thật", "màn hình thật" | `TimeOfDay.at(LocalTime)` |
| **Không commit file sinh ra** | `.class`, `target/` | `.gitignore` |
| **Một nơi đổi trạng thái** | Mọi chuyển trạng thái qua `show(...)` | `PetView.show` |

---

## 8. Đã kiểm chứng gì, chưa kiểm chứng gì

**Đã kiểm chứng** (chạy thật bằng JDK 21 và Maven):

- ✅ Version 2 **biên dịch** thành công.
- ✅ **7 unit test** đều đạt (`mvn test`): quy tắc ngày/đêm, ánh xạ thư mục ảnh, và đủ ảnh cho mọi trạng thái.
- ✅ Chạy `mvn javafx:run` trong 40 giây: ứng dụng khởi động, **không có lỗi/exception** nào trong log.
- ✅ Version 1 (sau khi thêm comment) vẫn **biên dịch** được.

**Chưa kiểm chứng**, bạn nên tự thử bằng mắt:

- ⚠️ Chưa nhìn thấy cửa sổ bằng mắt, nên chưa xác nhận: nền có **thật sự trong suốt**, cửa sổ có **luôn nổi**, và vị trí góc dưới phải có đẹp không.
- ⚠️ Chưa thử bằng tay từng thao tác chuột (vào/ra, click, kéo, menu, nút thoát) và việc chuyển ngày → đêm lúc 19h.
- ⚠️ Mới thử trên macOS (Apple Silicon). Windows/Linux có thể khác ở phần cửa sổ trong suốt.

Chuẩn bị kiểm tra nhanh: mở app, rê chuột vào nhân vật, click, kéo, bấm nút thoát ở menu. Muốn thử chế độ đêm mà không chờ đến tối, tạm đổi `NIGHT_START_HOUR` trong `AppConfig` thành `0` rồi chạy lại.

---

## 9. Hướng phát triển tiếp theo

Thứ tự gợi ý: dễ → khó, mỗi bước tự chạy được.

### Giai đoạn A: Củng cố
1. Chạy app bằng mắt, đối chiếu mục 8, sửa nếu có lỗi.
2. Đổi quy tắc đêm thành **19:00–06:00** (hiện sau nửa đêm vẫn là "ngày"). Cập nhật test `afterMidnightIsDayInCurrentRules`.
3. Thêm GitHub Actions chạy `mvn test` mỗi lần đẩy code.

### Giai đoạn B: Tính năng
4. **Kéo thả cửa sổ** (hiện kéo chuột là "vuốt ve"). Gợi ý: giữ phím Alt, hoặc dùng `moveIcon.png` ở menu. Icon đã có sẵn trong `resources/icon/`.
5. **Nhớ vị trí** lần chạy trước (`java.util.prefs.Preferences`).
6. **Chọn nhân vật** từ menu: đọc danh sách thư mục trong `chara/`.
7. **Hành vi ngẫu nhiên**: thỉnh thoảng đổi động tác, đi dạo ở mép màn hình (dùng một `Timeline` thứ hai).
8. Âm thanh, biểu tượng khay hệ thống, nhắc việc/Pomodoro.

### Giai đoạn C: Phát hành
9. `jpackage` để tạo `.app`/`.dmg`/`.exe` cho người không cài Java.
10. Ghi log bằng SLF4J thay cho `java.util.logging`.
11. Thêm `LICENSE` và ảnh chụp màn hình vào README.

---

## 10. Bài tập gợi ý

| Mức | Bài tập | Học được gì |
|---|---|---|
| ⭐ | Đổi `FRAME_DURATION` thành 60 ms rồi chạy | Vai trò của `AppConfig` |
| ⭐ | Thêm một test: `TimeOfDay.at(LocalTime.MIDNIGHT)` | Cách viết test |
| ⭐⭐ | Thêm trạng thái `SLEEPY` trong `PetState` (tự vẽ/mượn ảnh `rest`) | `enum`, mở rộng không sửa nhiều chỗ |
| ⭐⭐ | Thêm nút thứ hai vào menu (ví dụ "ẩn nhân vật") | `VBox`, sự kiện chuột |
| ⭐⭐⭐ | Làm kéo thả cửa sổ bằng phím Alt | Tọa độ chuột/màn hình, `Stage.setX/Y` |
| ⭐⭐⭐ | Thêm nhân vật thứ hai (đủ các thư mục ảnh) và chọn từ menu | Composition, nạp dữ liệu |
| ⭐⭐⭐⭐ | Nhân vật tự đi dạo ngang đáy màn hình | Hoạt hình + tọa độ + trạng thái |

---

## 11. Bảng thuật ngữ

| Thuật ngữ | Giải thích |
|---|---|
| **Class** | "Bản thiết kế" cho đối tượng |
| **Kế thừa (`extends`)** | Class con thừa hưởng thuộc tính + hàm của lớp cha |
| **`enum`** | Kiểu dữ liệu có tập giá trị cố định (`DAY`, `NIGHT`) |
| **`record`** | Class ngắn gọn chỉ chứa dữ liệu bất biến (Java 16+) |
| **Lambda `e -> ...`** | Đoạn code nhỏ truyền đi để chạy sau |
| **`Runnable`** | Đối tượng đại diện "một việc để chạy" (hàm không tham số, không trả về) |
| **`@Override`** | Báo "tôi cố ý ghi đè hàm lớp cha" (gõ sai tên thì báo lỗi) |
| **`static final`** | Hằng số của class, không đổi được |
| **Package** | Thư mục logic gom các class liên quan |
| **Classpath** | Danh sách nơi Java tìm class và tài nguyên |
| **JavaFX: Stage/Scene/Node** | Cửa sổ / nội dung cửa sổ / từng thành phần |
| **`StackPane`** | Khung xếp các con chồng lên nhau, căn giữa |
| **`Timeline`** | Bộ đếm thời gian của JavaFX, chạy trên luồng giao diện |
| **Luồng giao diện (UI thread)** | Luồng duy nhất được phép sửa giao diện JavaFX; việc nặng ở đây sẽ làm app giật |
| **Maven** | Công cụ build: tải thư viện, biên dịch, test, đóng gói. Cấu hình ở `pom.xml` |
| **Unit test** | Code nhỏ kiểm tra tự động một đoạn logic |
| **Magic number** | Con số trong code mà không ai biết nghĩa |
| **DRY** | *Don't Repeat Yourself*: đừng lặp lại |
| **Fail fast** | Có lỗi thì báo ngay, rõ ràng |
| **Refactor** | Viết lại cấu trúc code mà không đổi (hoặc ít đổi) hành vi |
