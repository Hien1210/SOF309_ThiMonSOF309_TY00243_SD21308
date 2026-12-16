    # Danh sách Test Case — Cinema Ticket Mini (SOF309)

Kết quả mong đợi được thiết kế theo [BUSINESS_RULES.md](BUSINESS_RULES.md). Mỗi dòng là một test case. Kết quả thực tế dưới đây được ghi sau khi chạy test ngày 14/12/2026. Các case `Fail` thể hiện sai khác so với đặc tả; không sửa kết quả mong đợi theo mã nguồn.

## 1. Bảng tổng hợp

| Bộ kiểm thử | Yêu cầu tối thiểu | Đã thiết kế | Đã chạy | Ghi chú |
| :--- | :---: | :---: | :---: | :--- |
| JUnit 5 (`com.demo.junit`) | 12 | 12 | 12 | 11 Pass, 1 Fail |
| TestNG (`com.demo.testng`) | 8 | 8 | 8 | 7 Pass, 1 Fail; riêng 4 case `smoke` đều Pass |
| Selenium POM (`com.demo.selenium`) | 8 | 8 | 8 | 7 Pass, 1 Fail; 8 ảnh chụp |
| **Tổng cộng** | **28** | **28** | **28** | **25 Pass, 3 Fail** |

**Chuẩn bị dữ liệu:** JUnit gọi `DataStore.getInstance().reset()` trước mỗi case. TestNG mock request, response, session, dispatcher và service liên quan. Selenium dùng phiên trình duyệt riêng; username/email và mã suất chiếu tạo mới có hậu tố động để tránh trùng khi chạy lại. Mã mới theo dạng `MV-<6 chữ số>`. Case sửa/xóa tự tạo suất chiếu riêng trong bước chuẩn bị, không dựa vào case khác.

## 2. JUnit 5 — Service (`src/test/java/com/demo/junit/`)

| ID | Quy tắc | Tên test case | Điều kiện / Input | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_01 | BR-AUTH-01 | Đăng nhập với username được chuẩn hóa | `login(" ADMIN ", "Admin123")` | Trả về `User` tên `admin`, role `ADMIN`, `active=true` | Trả đúng user `admin`, `ADMIN`, active | Pass |
| TC_JU_02 | BR-AUTH-02 | Từ chối tài khoản bị khóa | `login("locked", "Locked123")` | Ném `IllegalStateException("Tài khoản đã bị khóa")` | Ném đúng exception và thông báo | Pass |
| TC_JU_03 | BR-AUTH-04 | Đăng ký hợp lệ | `register(" abc ", " abc@cinema.local ", "Abc123", "Abc123")` | Tạo user mới, username/email đã `trim`, ID tự tăng, role `USER`, `active=true` | Tạo user với dữ liệu đã chuẩn hóa, ID mới, `USER`, active | Pass |
| TC_JU_04 | BR-AUTH-03 | Username dưới độ dài tối thiểu | `register("ab", "ab@cinema.local", "Abc123", "Abc123")` | Ném `IllegalArgumentException` với thông báo tiếng Việt về username; không thêm user | Ném lỗi username; số user không đổi | Pass |
| TC_JU_05 | BR-AUTH-03 | Mật khẩu dưới độ dài tối thiểu | `register("user5", "user5@cinema.local", "Abc12", "Abc12")` | `isValidPassword("Abc12")` trả `false`; đăng ký ném `IllegalArgumentException`; không thêm user | Trả `false`, ném lỗi mật khẩu, số user không đổi | Pass |
| TC_JU_06 | BR-SHOW-02, BR-SHOW-05 | Tạo suất chiếu với mã chuẩn hóa và 0 ghế | `create(" mv-006 ", "Inside Out 2", 100000, 0, "Animation")` | Tạo bản ghi mới, mã lưu `MV-006`, `seats=0` | Tạo `MV-006`, 0 ghế; số bản ghi tăng 1 | Pass |
| TC_JU_07 | BR-SHOW-02 | Từ chối mã suất chiếu trùng | `create("mv-001", "Phim mới", 100000, 10, "Drama")` khi đã có `MV-001` | Ném `IllegalArgumentException` về mã trùng; số bản ghi không đổi | Ném lỗi mã trùng; số bản ghi không đổi | Pass |
| TC_JU_08 | BR-SHOW-02, BR-SHOW-07 | Cập nhật bằng mã của chính bản ghi | `update(1, "MV-001", "Mai cập nhật", 100000, 50, "Romance")` | ID 1 được cập nhật; không báo trùng mã; tổng số bản ghi không đổi | ID 1 có dữ liệu mới; số bản ghi không đổi | Pass |
| TC_JU_09 | BR-SHOW-08 | Tìm phim không phân biệt hoa thường | `search("dUnE")` trên dữ liệu mẫu | Chỉ trả về `MV-002` (`Dune Part Two`) | Trả đúng 1 bản ghi `MV-002` | Pass |
| TC_JU_10 | BR-PRICE-01 | Từ chối đầu vào tính tiền không hợp lệ | `calculateTotal(0, 1, null)` và `calculateTotal(100000, 0, null)` | Cả hai lời gọi đều ném `IllegalArgumentException` | Cả hai đều ném `IllegalArgumentException` | Pass |
| TC_JU_11 | BR-PRICE-02 | Kiểm tra biên 3 và 4 vé | Giá `100000`, không có mã; tính lần lượt 3 và 4 vé | 3 vé trả `300000`; 4 vé giảm 10%, trả `360000` | Trả lần lượt `300000` và `360000` | Pass |
| TC_JU_12 | BR-PRICE-03 | Áp trần giảm giá `MEMBER10` | `calculateTotal(1000000, 1, "MEMBER10")` | Giảm tối đa `80000`; tổng phải trả **`920000`** | Trả **`900000`**, đã giảm `100000` vượt trần | Fail |

## 3. TestNG — Servlet (`src/test/java/com/demo/testng/`)

| ID | Group | Quy tắc | Tên test case | Điều kiện / Mock và thao tác | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_NG_01 | `smoke` | BR-AUTH-01 | Mở trang đăng nhập khi chưa có session | `LoginServlet.doGet`; `req.getSession(false)` trả `null` | Forward đến `/WEB-INF/views/login.jsp` | Forward đúng JSP | Pass |
| TC_NG_02 | `regression` | BR-AUTH-01 | Người đã đăng nhập mở lại trang đăng nhập | `LoginServlet.doGet`; session có `currentUser` | Redirect `/shows`; không forward trang đăng nhập | Không redirect; vẫn forward `login.jsp` | Fail |
| TC_NG_03 | `smoke` | BR-AUTH-01 | Đăng nhập thành công | `LoginServlet.doPost`; mock `AuthService.login` trả user hợp lệ; mock session được tạo | Lưu `currentUser` vào session và redirect `/shows` | Lưu `currentUser`, redirect `/shows` | Pass |
| TC_NG_04 | `regression` | BR-AUTH-02 | Đăng nhập sai mật khẩu | `LoginServlet.doPost`; mock `AuthService.login` trả `null` | Đặt thuộc tính `error`, forward `login.jsp`; không đăng nhập | Đặt `error`, forward login; không tạo session | Pass |
| TC_NG_05 | `smoke` | BR-AUTH-04 | Đăng ký hợp lệ | `RegisterServlet.doPost`; mock `AuthService.register` trả user mới | Đặt thuộc tính `success`, forward `/WEB-INF/views/login.jsp` | Đặt `success`, forward đúng JSP | Pass |
| TC_NG_06 | `regression` | BR-AUTH-03 | Đăng ký username trùng | `RegisterServlet.doPost`; mock service ném `IllegalArgumentException`; request có username/email | Đặt `error`, giữ username/email, forward `register.jsp` | Đặt `error`, giữ username/email, forward register | Pass |
| TC_NG_07 | `smoke` | BR-AUTH-05 | Đăng xuất bằng GET | `LogoutServlet.doGet`; mock session hiện có | Gọi `session.invalidate()` và redirect `/login` | Invalidate session, redirect `/login` | Pass |
| TC_NG_08 | `regression` | BR-SHOW-01 | Chặn đọc suất chiếu khi chưa đăng nhập | `ShowServlet.doGet`; session là `null`; mock `ShowService` | Redirect `/login`; không gọi `findAll()` hoặc `search()` | Redirect `/login`; không gọi service | Pass |

## 4. Selenium POM — Giao diện (`src/test/java/com/demo/selenium/`)

| ID | Quy tắc | Tên test case | Điều kiện và các bước thực hiện | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_SE_01 | BR-AUTH-04 | Đăng ký thành công | Mở `/register`; nhập username/email động hợp lệ và mật khẩu `Abc123` khớp xác nhận; bấm `#btn-register` | Hiển thị form đăng nhập và `#success-msg` | Hiển thị form đăng nhập và thông báo thành công | Pass |
| TC_SE_02 | BR-AUTH-03 | Đăng ký trùng username | Mở `/register`; nhập `ADMIN`, email mới hợp lệ và mật khẩu `Abc123`; bấm `#btn-register` | Ở form đăng ký, thấy `#error-msg`; username/email giữ giá trị đã nhập | Hiển thị lỗi; giữ `ADMIN` và email đã nhập | Pass |
| TC_SE_03 | BR-AUTH-01 | Đăng nhập thành công | Mở `/login`; nhập `admin` / `Admin123`; bấm `#btn-login` | URL đến `/shows`; `#welcome-user` hiển thị `admin` | Đến `/shows`, lời chào có `admin` | Pass |
| TC_SE_04 | BR-AUTH-02 | Đăng nhập sai mật khẩu | Mở `/login`; nhập `admin` / `Sai123`; bấm `#btn-login` | Vẫn thấy form đăng nhập và `#error-msg`; không vào `/shows` | Vẫn ở form login, có thông báo lỗi | Pass |
| TC_SE_05 | BR-SHOW-02–06 | Thêm suất chiếu | Đăng nhập; nhập mã `MV-<6 chữ số>` chưa có, tên phim, giá `100000`, ghế `10`, thể loại `Drama`; bấm `#btn-save` | Có `#success-msg`; bảng có đúng một dòng với mã và dữ liệu mới | Có thông báo; một dòng mới đúng mã, tên, giá, ghế, thể loại | Pass |
| TC_SE_06 | BR-SHOW-07 | Sửa đúng suất chiếu | Đăng nhập; tạo suất riêng; bấm `#btn-edit-{id}`, kiểm tra `#show-id`, đổi tên/giá rồi bấm `#btn-save` | Form điền đúng dữ liệu; đúng ID được cập nhật, không tạo dòng trùng; có `#success-msg` | Form đúng dữ liệu; cập nhật cùng ID, số dòng không đổi, có thông báo | Pass |
| TC_SE_07 | BR-SHOW-07 | Xóa suất chiếu | Đăng nhập; tạo suất riêng; bấm `#btn-delete-{id}` | Có `#success-msg`; dòng với ID/mã vừa xóa biến mất | Có thông báo; dòng đã xóa biến mất | Pass |
| TC_SE_08 | BR-SHOW-08 | Tìm kiếm theo tên phim | Đăng nhập; nhập `Dune` vào `#search-input`; bấm `#btn-search` | Bảng chỉ còn suất mẫu `MV-002` (`Dune Part Two`) | Bảng hiển thị **5 dòng** của lần chạy cuối, không lọc theo `Dune` | Fail |

## 5. Báo cáo và sai khác đã xác nhận

- JUnit 5: báo cáo trong `target/surefire-reports/TEST-com.demo.junit.*.xml` — 12 case, 1 Fail (`TC_JU_12`).
- TestNG: `target/surefire-reports/TEST-TestSuite.xml` và `target/surefire-reports/emailable-report.html` — 8 case, 1 Fail (`TC_NG_02`). Chạy riêng `-Ptestng -Dgroups=smoke` được 4/4 Pass.
- Selenium: `target/surefire-reports/TEST-com.demo.selenium.tests.CinemaSeleniumTest.xml` — 8 case, 1 Fail (`TC_SE_08`). Ảnh của cả 8 case ở `target/selenium-screenshots/`; ảnh Fail là `tcSe08SearchByTitle.png`.
- Ba case Fail đối chiếu lần lượt với `BR-PRICE-03`, `BR-AUTH-01` và `BR-SHOW-08`. Không sửa mã trong `src/main/` để giữ nguyên lỗi làm minh chứng kiểm thử.

### Extent Report (đã bổ sung)

Các báo cáo Extent (Spark) nằm trong `target/extent-report/` (mở bằng trình duyệt):

| Bộ test | File | Kết quả lần chạy gần nhất |
| :--- | :--- | :--- |
| JUnit 5 | `JUnit-ExtentReport.html` | 12 case, 1 Fail (`TC_JU_12`) |
| TestNG | `TestNG-ExtentReport.html` | 8 case, 1 Fail (`TC_NG_02`), có category `smoke` / `regression` |
| Selenium | `Selenium-ExtentReport.html` | 8 case, 1 Fail (`TC_SE_08`), mỗi case kèm ảnh chụp màn hình nhúng Base64 |

Cách tạo lại: `mvn test -Pjunit`, `mvn test -Ptestng` (hoặc `-Dgroups=smoke`), `mvn test -Pselenium` (cần bật `AppServer` cổng 8081 trước). Mã nguồn nằm ở `src/test/java/com/demo/report/` (`ExtentManager`, `ExtentTestNGListener`, `ExtentJUnitExtension`), được nạp tự động qua `META-INF/services` và `junit-platform.properties` nên không cần sửa các lớp test.
