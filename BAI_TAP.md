# Bài tập: nâng cấp DesktopPet (version 2)

Chào em! Đây là 3 bài tập nhỏ, làm **tuần tự**, trên code của `version2`. Mỗi bài dạy một kỹ năng thật sự dùng ngoài đời. Cả ba xong là app của em đủ dùng hằng ngày.

> **Quy tắc quan trọng nhất:** tự viết code. Có thể hỏi bạn bè, đọc tài liệu, hỏi AI để *hiểu khái niệm*, nhưng đừng dán nguyên lời giải rồi chạy. Cuối mỗi bài có câu hỏi tự kiểm tra. Nếu em không trả lời được, nghĩa là chưa hiểu bài.

## Mục lục

0. [Chuẩn bị](#0-chuẩn-bị)
1. [Bài 1: Sửa quy tắc ngày/đêm](#bài-1-sửa-quy-tắc-ngàyđêm) ⭐ (30–45 phút)
2. [Bài 2: Kéo thả để di chuyển nhân vật](#bài-2-kéo-thả-để-di-chuyển-nhân-vật) ⭐⭐⭐ (2–3 giờ)
3. [Bài 3: Nhớ vị trí giữa các lần chạy](#bài-3-nhớ-vị-trí-giữa-các-lần-chạy) ⭐⭐ (1–2 giờ)
4. [Cách nộp bài](#cách-nộp-bài)
5. [Bài nâng cao (tùy chọn)](#bài-nâng-cao-tùy-chọn)

---

## 0. Chuẩn bị

### 0.1. Chạy được dự án

```bash
cd version2
mvn test           # phải thấy BUILD SUCCESS
mvn javafx:run     # nhân vật hiện ở góc dưới phải màn hình
```

Cần JDK 21 và Maven. Nếu chưa chạy được, xem [DANH_GIA_DU_AN.md](DANH_GIA_DU_AN.md) mục 2.

### 0.2. Đọc code trước khi sửa

Đọc theo thứ tự này (mỗi file đều có comment giải thích). Đừng bỏ qua, vì đọc code người khác là kỹ năng quan trọng.

1. `AppConfig.java`: các hằng số.
2. `pet/TimeOfDay.java` và `pet/PetState.java`: hai `enum`.
3. `pet/PetView.java`: nơi xử lý chuột (**em sẽ sửa nhiều ở đây**).
4. `DesktopPetApp.java`: dựng cửa sổ.

Tự trả lời trước khi làm bài:
- Khi em click vào nhân vật, hàm nào chạy? Trạng thái đổi từ gì sang gì?
- Vì sao `show(...)` là nơi *duy nhất* đổi trạng thái lặp?

### 0.3. Tạo nhánh làm việc

Mỗi bài một nhánh (hoặc ít nhất một commit riêng):

```bash
git checkout main
git pull
git checkout -b feature/night-rule
```

---

## Bài 1: Sửa quy tắc ngày/đêm

### Vấn đề

Hiện `TimeOfDay.at(...)` chỉ nói: *trước 19h là ngày, từ 19h là đêm*. Vậy **2 giờ sáng vẫn là "ban ngày"**, nhân vật đang thức giữa đêm. Chắc chắn không đúng ý.

### Yêu cầu

Ban đêm là từ **19:00 đến trước 06:00** sáng hôm sau. Còn lại là ban ngày.

| Giờ | Kết quả mong đợi |
|---|---|
| 00:00 | NIGHT |
| 02:00 | NIGHT |
| 05:59 | NIGHT |
| 06:00 | DAY |
| 12:00 | DAY |
| 18:59 | DAY |
| 19:00 | NIGHT |
| 23:30 | NIGHT |

### Gợi ý hướng đi

1. Thêm một hằng số cho giờ kết thúc đêm vào `AppConfig` (đặt tên theo kiểu `NIGHT_START_HOUR`). **Không viết số 6 thẳng vào `TimeOfDay`**. Vì sao? Xem lại mục "magic number" trong tài liệu đánh giá.
2. Sửa điều kiện trong `TimeOfDay.at`.
3. Sửa và thêm test trong `TimeOfDayTest.java`.

<details>
<summary>Gợi ý 1: nghĩ về logic (bấm để mở nếu bí)</summary>

Đêm "vắt qua" nửa đêm nên không thể viết `7pm <= giờ < 6am` như toán thông thường (không có số nào vừa ≥ 19 vừa < 6). Hãy nghĩ: giờ là **đêm** khi *(giờ ≥ 19)* **hoặc** *(giờ < 6)*. Hãy chú ý chọn đúng `||` hay `&&`.

</details>

### Kiểm tra bằng test (bắt buộc)

- Test có tên `afterMidnightIsDayInCurrentRules` đang ghi lại hành vi **cũ**. Em phải sửa hoặc xóa nó, vì kết quả mong đợi bây giờ khác.
- Viết test cho **cả 8 mốc giờ** trong bảng trên. Đặc biệt chú ý các **ranh giới** (05:59 / 06:00 / 18:59 / 19:00). Phần lớn lỗi nằm đúng ở ranh giới.

Chạy `mvn test` phải xanh.

### Kiểm tra bằng mắt

Tạm đặt `NIGHT_START_HOUR` thành một giờ gần giờ hiện tại để thấy nhân vật đi ngủ, hoặc tạm đổi giờ kết thúc đêm. **Nhớ trả lại giá trị đúng trước khi commit.**

### Tự kiểm tra

1. Vì sao `TimeOfDay.at` nhận `LocalTime` thay vì tự gọi `LocalTime.now()`?
2. Nếu sau này muốn thêm buổi `EVENING`, em phải sửa những chỗ nào? Compiler giúp em tìm ra chúng thế nào?

---

## Bài 2: Kéo thả để di chuyển nhân vật

### Vấn đề

Cửa sổ luôn nằm ở góc dưới phải. Người dùng không dời được. Nhưng **kéo chuột đang dùng để "vuốt ve"** nên không thể dùng luôn thao tác kéo.

### Yêu cầu

- **Giữ phím Alt** (trên Mac là phím **Option**) rồi kéo chuột trên cửa sổ → **cửa sổ di chuyển theo chuột**.
- Khi đang di chuyển bằng Alt, nhân vật **không** chạy hoạt hình "vuốt ve".
- Kéo chuột **không** giữ Alt vẫn vuốt ve như cũ.
- Di chuyển phải **mượt**, không giật hay nhảy lung tung.
- Click thường (không kéo) vẫn bật/tắt menu như cũ.

### Kiến thức cần tìm hiểu

| Khái niệm | Tìm ở đâu |
|---|---|
| `MouseEvent.isAltDown()` | Javadoc JavaFX |
| `MouseEvent.getScreenX()` / `getSceneX()` | Javadoc. **Hiểu khác nhau thế nào là chìa khóa của bài này** |
| Lấy cửa sổ từ một node: `getScene().getWindow()` | Javadoc `Node`, `Scene`, `Window` |
| `Window.getX()`, `setX()`, `setY()` | Javadoc `Window` |
| Sự kiện chuột đi **nổi lên** từ node con lên node cha (*event bubbling*) | Tìm "JavaFX event bubbling" |

### Các bước gợi ý

1. **Vẽ ra giấy** quá trình: nhấn chuột → kéo → thả. Cần nhớ cái gì lúc nhấn chuột để lúc kéo biết đặt cửa sổ ở đâu?
2. Thêm xử lý `setOnMousePressed` trong `PetView` để **ghi nhớ** khoảng cách giữa con trỏ chuột và góc trên-trái của cửa sổ.
3. Trong xử lý kéo, nếu `isAltDown()` thì tính vị trí mới cho cửa sổ và gọi `setX/setY`.
4. Đảm bảo khi Alt đang giữ thì **không** gọi `startPetting()`.
5. Kiểm tra lại: thả chuột thì trạng thái có đúng không? Hàm `stopPetting` đang làm gì?

<details>
<summary>Gợi ý 2: vì sao cửa sổ bị "rung" hoặc bay mất? (bấm để mở)</summary>

Nếu em dùng `getSceneX()` / `getX()` (tọa độ **trong cửa sổ**) thì mỗi lần cửa sổ dịch, hệ tọa độ dịch theo, nên giá trị chuột tính ra cứ nhảy, gây rung. Hãy dùng `getScreenX()` / `getScreenY()` (tọa độ **trên màn hình**, không đổi khi cửa sổ dịch). Công thức:

- Lúc nhấn: `offset = vị trí chuột trên màn hình − vị trí cửa sổ`
- Lúc kéo: `vị trí cửa sổ mới = vị trí chuột trên màn hình − offset`

</details>

<details>
<summary>Gợi ý 3: handler đặt ở đâu? (bấm để mở)</summary>

Nhân vật nhận chuột ở vòng tròn `hitArea`, nhưng em muốn kéo được từ bất kỳ đâu trong cửa sổ. Sự kiện chuột **nổi lên** từ node con lên node cha, nên handler gắn vào `PetView` (chính là node cha) vẫn nhận được sự kiện từ vòng tròn. Chỉ cần cẩn thận để hai handler (cha và con) không làm việc chồng chéo nhau. `e.consume()` có thể hữu ích.

</details>

### Những lỗi hay gặp

| Triệu chứng | Nguyên nhân thường gặp |
|---|---|
| Cửa sổ nhảy tới góc màn hình khi bắt đầu kéo | Quên trừ `offset`, đặt thẳng vị trí chuột vào cửa sổ |
| Cửa sổ rung giật | Dùng `getSceneX` thay vì `getScreenX` |
| Vừa kéo vừa chạy hoạt hình vuốt ve | `startPetting()` vẫn bị gọi khi Alt giữ |
| Kéo xong click lần sau lại bật menu | `isStillSincePress()` đã xử lý, nhưng xem lại thứ tự sự kiện |
| Không có phản ứng nào với Alt trên Mac | Trên Mac phím này là **Option (⌥)** |

### Mẹo debug

In giá trị ra để thấy cái gì đang xảy ra, ví dụ trong handler kéo:

```java
System.out.println("screenX=" + e.getScreenX() + " windowX=" + window.getX());
```

Xóa các dòng `println` này trước khi commit.

### Tự kiểm tra

1. `getSceneX()` và `getScreenX()` khác nhau thế nào? Vì sao đổi sang cái kia thì hết rung?
2. Tại sao sự kiện kéo ở vòng tròn lại tới được handler của `PetView`?
3. Phần nào của bài này có thể viết test tự động, phần nào chỉ kiểm tra được bằng mắt? (Gợi ý: phép tính vị trí mới có thể tách thành một hàm thuần túy.)

---

## Bài 3: Nhớ vị trí giữa các lần chạy

### Vấn đề

Làm xong bài 2, em kéo nhân vật ra giữa màn hình. Tắt app rồi mở lại, nó **về góc dưới phải**. Bực mình.

### Yêu cầu

- Khi người dùng di chuyển xong, **lưu vị trí** cửa sổ.
- Lần mở app sau, **đặt cửa sổ đúng vị trí đã lưu**.
- Lần đầu chạy (chưa có vị trí lưu) thì dùng góc dưới phải như hiện tại.
- **Trường hợp đặc biệt:** nếu vị trí đã lưu nằm ngoài mọi màn hình (ví dụ lần trước dùng màn hình phụ, giờ đã rút ra) thì **bỏ qua** và dùng góc dưới phải. Nếu không, nhân vật sẽ "mất tích" ngoài màn hình.

### Kiến thức cần tìm hiểu

| Khái niệm | Gợi ý |
|---|---|
| `java.util.prefs.Preferences` | Cách đơn giản nhất của Java để lưu cài đặt nhỏ cho từng người dùng |
| `Preferences.userNodeForPackage(...)` | Lấy "ngăn lưu trữ" riêng cho ứng dụng |
| `putDouble` / `getDouble(key, giáTrịMặcĐịnh)` | Ghi / đọc số thực |
| `Screen.getScreensForRectangle(x, y, w, h)` | Kiểm tra một hình chữ nhật có nằm trên màn hình nào không |

### Các bước gợi ý

1. **Tạo một class mới** để lo việc lưu/đọc vị trí, ví dụ `WindowPositionStore` (đặt cùng gói với `DesktopPetApp`). Đừng nhét hết vào `DesktopPetApp`: nhớ nguyên tắc *một class một việc*.
2. Class đó có hai hàm: một hàm lưu `(x, y)`, một hàm đọc (có thể không có giá trị nào để đọc, vậy kiểu trả về nên là gì? Tìm hiểu `Optional`).
3. Trong `DesktopPetApp.start`, đọc vị trí đã lưu. Nếu có và hợp lệ thì dùng, ngược lại gọi `placeBottomRight`.
4. Lưu vị trí khi nào? (xem gợi ý bên dưới)

<details>
<summary>Gợi ý 4: làm sao biết "chưa có giá trị lưu"? (bấm để mở)</summary>

`getDouble(key, defaultValue)` luôn trả về một số. Hãy truyền vào một giá trị mặc định mà **không thể là vị trí thật**, ví dụ `Double.NaN`, rồi kiểm tra bằng `Double.isNaN(...)`. Lưu ý: `NaN == NaN` luôn là `false`, nên phải dùng `Double.isNaN`.

</details>

<details>
<summary>Gợi ý 5: lưu vị trí khi nào? (bấm để mở)</summary>

Có hai thời điểm hợp lý:
- Khi **thả chuột sau khi di chuyển** (bài 2). Lưu ngay sẽ an toàn nhất.
- Khi app tắt (`stop()` trong `DesktopPetApp`).

Nhưng hãy thử: khi chạy bằng `mvn javafx:run` rồi nhấn `Ctrl+C` trong terminal, `stop()` có được gọi không? Em hãy tự kiểm chứng bằng cách in một dòng ra. Kết quả sẽ cho em biết vì sao nên lưu ở thời điểm đầu tiên.

</details>

<details>
<summary>Gợi ý 6: viết test cho class này (bấm để mở)</summary>

Nếu class nhận một đối tượng `Preferences` qua **constructor**, thay vì tự lấy trong thân class, thì trong test em có thể đưa vào một ngăn lưu trữ riêng (đặt tên khác) và xóa nó sau mỗi test (`removeNode()`). Nhờ vậy test không đụng vào cài đặt thật. Đây là kỹ thuật *dependency injection* ở dạng đơn giản nhất.

</details>

### Kiểm tra

- Kéo nhân vật đi chỗ khác, tắt app, mở lại → nhân vật ở đúng chỗ đã kéo.
- Xóa vị trí đã lưu (tự nghĩ cách: gọi `remove` hoặc `removeNode` ở một lệnh tạm) → mở lại thấy góc dưới phải.
- Viết test: lưu rồi đọc ra giá trị đúng; chưa lưu thì đọc ra "không có".
- Tự thử trường hợp vị trí ngoài màn hình, ví dụ lưu `(99999, 99999)` rồi mở lại. Nhân vật phải vẫn hiện được.

### Tự kiểm tra

1. Vì sao dùng `Preferences` chứ không tự ghi file `.txt`? Ưu và nhược của mỗi cách?
2. Vì sao kiểm tra "vị trí có trên màn hình không" lại cần thiết?
3. Vì sao class này nhận `Preferences` qua constructor giúp test dễ hơn?

---

## Cách nộp bài

### Trước khi nộp, tự kiểm tra từng mục

- [ ] `mvn test` xanh (BUILD SUCCESS).
- [ ] Đã chạy `mvn javafx:run` và thử bằng tay từng yêu cầu.
- [ ] **Không còn** `System.out.println` debug.
- [ ] Không còn số lạ viết thẳng trong code (đã đặt tên hằng số).
- [ ] Mọi hàm/class em thêm mới đều có comment tiếng Anh giải thích **vì sao** (không chỉ "làm gì"), như các file có sẵn.
- [ ] Đã trả lại các giá trị tạm đổi khi thử (giờ đêm...).
- [ ] Không commit thư mục `target/` hay file `.class`.

### Commit

Mỗi bài một commit (hoặc nhiều), thông điệp ngắn gọn, mô tả **thay đổi gì**:

```
Fix night rule: night is 19:00-06:00
Add Alt+drag to move the window
Remember window position between runs
```

### Mở Pull Request

Trong mô tả PR, hãy viết ngắn:
1. Em đã làm gì (3 bài).
2. Em gặp khó khăn ở đâu và giải quyết thế nào.
3. Trả lời **một** câu "Tự kiểm tra" mà em thấy khó nhất.

---

## Bài nâng cao (tùy chọn)

Làm khi đã xong ba bài trên và còn hứng thú. Mỗi bài tự chọn cách làm.

| Mức | Bài | Học được gì |
|---|---|---|
| ⭐⭐ | **Di chuyển bằng icon trong menu**: dùng `moveIcon.png` có sẵn, kéo icon để dời cửa sổ (không cần giữ Alt) | Tạo class UI mới, giống `ExitIcon` |
| ⭐⭐⭐ | **Hành vi tự phát**: thỉnh thoảng nhân vật tự đổi động tác (ví dụ ngáp), không cần chuột | Thêm `Timeline`, thêm trạng thái vào `PetState` |
| ⭐⭐⭐ | **Tách logic trạng thái thành class thuần Java** để viết test (ví dụ "click xong về HOVER hay IDLE?") | Tách logic khỏi giao diện, thiết kế dễ test |
| ⭐⭐⭐⭐ | **Chọn nhân vật từ menu** (cần thêm một bộ ảnh thứ hai) | `PetSprites`, đọc thư mục, thiết kế menu |
| ⭐⭐⭐⭐ | **Nhân vật tự đi dạo** dọc đáy màn hình | Hoạt hình + tọa độ + trạng thái |

---

*Chúc em làm bài vui! Bí thì cứ đọc lại comment trong code trước, rất nhiều câu trả lời nằm ở đó.*
