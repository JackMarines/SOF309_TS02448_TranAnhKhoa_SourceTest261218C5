# Danh sách Test Case — Pet Spa Mini (SOF309)

Test case được thiết kế từ `BUSINESS_RULES.md` bằng phân vùng tương đương (EP), giá trị biên (BVA) và negative test (NEG). Expected Result lấy từ đặc tả, không lấy từ hành vi của code DEV. Khi code DEV chạy khác đặc tả thì test case được ghi là Fail và báo thành bug trong `docs/bug-report.md`; thư mục `src/main/` không bị sửa.

Kết quả trong file này là kết quả chạy thật ngày 18/12/2026 bằng `mvn test -Pjunit`, `mvn test -Ptestng`, `mvn test -Ptestng -Dgroups=smoke` và `mvn test -Pselenium`. Dữ liệu từng dòng (a), (b), (c)... nằm trong chính class test tương ứng.

## 1. Bảng tổng hợp

| Bộ kiểm thử | Yêu cầu | Số TC | Số lượt chạy (dòng dữ liệu) | Pass | Fail |
| :--- | :---: | :---: | :---: | :---: | :---: |
| JUnit 5 (`com.demo.junit`) | ≥ 12 | 15 | 141 | 138 | 3 |
| TestNG (`com.demo.testng`) | ≥ 8, ≥ 3 smoke | 10 (4 smoke) | 39 (smoke: 12) | 37 (smoke: 12) | 2 (smoke: 0) |
| Selenium POM (`com.demo.selenium`) | ≥ 8 | 10 | 23 | 22 | 1 |
| Tổng | ≥ 28 | 35 | 203 | 197 | 6 |

Quy ước:

* Mỗi TC là một class test, chạy theo nhiều dòng dữ liệu bằng `@ParameterizedTest` hoặc `@DataProvider`. Một TC chỉ Pass khi mọi dòng Pass.
* `DataStore.getInstance().reset()` chạy trước từng dòng (JUnit `@BeforeEach`, TestNG `@BeforeMethod`, Selenium `@BeforeEach` khi server nhúng).
* Với TC Negative, ngoài việc báo lỗi, test còn kiểm tra dữ liệu không bị đổi (số user, số gói).
* Dữ liệu gốc: user `admin/Admin123` (ADMIN), `staff/Staff123` (USER), `locked/Locked123` (bị khóa); gói `PK-001`..`PK-005` (`PK-005` có `dailySlots = 0`).
* TestNG mock `getContextPath()` trả về chuỗi rỗng nên `sendRedirect("/packages")` là chuỗi đầy đủ.
* Selenium sinh dữ liệu riêng cho mỗi lần chạy: username `u<timestamp>`, mã gói `PK-<6 số cuối timestamp>`.

---

## 2. JUnit 5 Test Cases (`AuthService`, `PackageService`, `SpaBillService`)

Chạy: `mvn test -Pjunit`. Code: `src/test/java/com/demo/junit/{authservice,packageservice,spabillservice}/`.

### 2.1. AuthService

| ID | Tên Test Case | Điều kiện / Input | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_01 | [EP] Đăng nhập thành công (BR-AUTH-01) | (a) `admin / Admin123`<br>(b) `staff / Staff123`<br>(c) `"  admin  " / Admin123` (username có khoảng trắng) | Trả về `User` đúng username, role `ADMIN` / `USER` / `ADMIN`, `active = true` | 3/3 dòng đúng | Pass |
| TC_JU_02 | [EP+NEG] Đăng nhập thất bại (BR-AUTH-01) | (a) username `null`<br>(b) username rỗng<br>(c) username toàn khoảng trắng<br>(d) password `null`<br>(e) password rỗng<br>(f) `ghost_user / Admin123`<br>(g) `admin / Sai12345`<br>(h) `admin / admin123`<br>(i) `locked / Sai12345`<br>(j) `locked / Locked123` | (a)–(i) trả về `null`<br>(j) ném `IllegalStateException` có chữ "khóa" | 10/10 dòng đúng | Pass |
| TC_JU_03 | [BVA+EP] `isValidPassword` (BR-AUTH-02) | (a) `Abc123` (6 ký tự)<br>(b) `Ab123` (5)<br>(c) 32 ký tự<br>(d) 33 ký tự<br>(e) `abc123`<br>(f) `abcdef`<br>(g) `123456`<br>(h) `Abc 123`<br>(i) `Abc123` + tab<br>(j) 6 dấu cách<br>(k) rỗng<br>(l) `null` | `true` ở (a), (c), (e); `false` ở các dòng còn lại | 12/12 dòng đúng | Pass |
| TC_JU_04 | [EP+BVA] Đăng ký thành công (BR-AUTH-03) | (a) username 3 ký tự<br>(b) username 20 ký tự<br>(c) `Mix_User9`<br>(d) mật khẩu 32 ký tự<br>(e) username và email có khoảng trắng hai đầu | Trả về `User` có `role = USER`, `active = true`, `id = 4`, dữ liệu đã trim; tìm lại được trong `DataStore`; đăng nhập lại được | 5/5 dòng đúng | Pass |
| TC_JU_05 | [EP+BVA+NEG] Đăng ký thất bại (BR-AUTH-03) | 25 dòng: username sai (2, 21 ký tự, có dấu cách, có `-`, rỗng, `null`), email sai (`abc`, `abc@`, `abc@fpt`, `@fpt.edu.vn`, có dấu cách, `null`), mật khẩu sai (5, 33 ký tự, thiếu số, thiếu chữ, có dấu cách, `null`), xác nhận mật khẩu sai, trùng username, trùng email | Ném `IllegalArgumentException` đúng thông báo của từng trường; số user trong `DataStore` không đổi | 25/25 dòng đúng | Pass |

### 2.2. PackageService

| ID | Tên Test Case | Điều kiện / Input | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_06 | [EP+BVA] Thêm gói hợp lệ (BR-PKG-02..06) | (a) mã viết thường<br>(b) biên dưới: code 3, name 2, giá 1, slots 0, petType 2<br>(c) biên trên: code 15, name 100, giá 20.000.000, slots 100, petType 40<br>(d) mã, tên, loại thú cưng có khoảng trắng hai đầu | Gói được lưu; mã chuyển thành chữ hoa; chuỗi được trim | 4/4 dòng đúng | Pass |
| TC_JU_07 | [BVA+NEG] Thêm gói không hợp lệ (BR-PKG-02..06) | (a)–(f) code: `null`, rỗng, 2 ký tự, 16 ký tự, có `_`, có dấu cách<br>(g)–(j) name: `null`, 1 ký tự, toàn dấu cách, 101 ký tự<br>(k)–(m) giá: 0, -1, 20.000.001<br>(n)–(o) slots: -1, 101<br>(p)–(s) petType: 1 ký tự, rỗng, `null`, 41 ký tự | Ném `IllegalArgumentException`; số gói trong `DataStore` không đổi | 19/19 dòng đúng | Pass |
| TC_JU_08 | [NEG] Trùng mã và id không tồn tại (BR-PKG-02, BR-PKG-07) | Thêm mã trùng gói có sẵn (không phân biệt hoa thường); đổi mã sang mã của gói khác; sửa id không tồn tại; xóa id không tồn tại | Ném `IllegalArgumentException`; dữ liệu không đổi | 6/6 dòng đúng | Pass |
| TC_JU_09 | [EP+BVA] Cập nhật gói (BR-PKG-02..07) | (a) giữ nguyên mã của chính mình<br>(b) đổi sang mã chưa dùng (viết thường)<br>(c) biên trên: giá 20.000.000, slots 100<br>(d) biên dưới: giá 1, slots 0 | Gói được cập nhật đúng bản ghi; mã chuyển thành chữ hoa | 5/5 dòng đúng | Pass |
| TC_JU_10 | [EP] Tìm kiếm (BR-PKG-07) | (a) `pk-003`<br>(b) `CHÓ`<br>(c) `mèo`<br>(d) `PK-00`<br>(e) `spa`<br>(f) `"  tắm  "`<br>(g) `xyz-khong-co`<br>cùng các dòng từ khóa trống | Tìm theo mã, tên, loại thú cưng, không phân biệt hoa thường: (a)–(g) trả về 1, 3, 2, 5, 1, 1, 0 gói | 10/10 dòng đúng | Pass |
| TC_JU_11 | [MOCK] Xóa gói, cô lập `DataStore` bằng Mockito (BR-PKG-07) | Xóa gói có sẵn; thêm hợp lệ với mock `DataStore`; thêm sai với mock; `deletePackage` của mock trả `false` | Thêm hợp lệ gọi `savePackage` đúng 1 lần; thêm sai không gọi `savePackage`; xóa thất bại ném `IllegalArgumentException` | 4/4 dòng đúng | Pass |

### 2.3. SpaBillService

| ID | Tên Test Case | Điều kiện / Input | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_12 | [BVA+NEG] Kiểm tra đầu vào (BR-SPA-01) | (a) giá 0<br>(b) giá -1<br>(c) giá -0.01<br>(d) 0 bé<br>(e) -1 bé<br>(f) 21 bé<br>(g) giá sai và số bé sai | Ném `IllegalArgumentException` với "Giá gói cơ bản phải lớn hơn 0" hoặc "Số lượng thú cưng phải từ 1 đến 20"; (g) báo lỗi giá trước | 7/7 dòng đúng | Pass |
| TC_JU_13 | [EP+BVA] Giảm giá theo số bé (BR-SPA-02, BR-SPA-04) | 100.000 x 1, 2, 4, 5, 20 bé; mã rỗng; mã toàn dấu cách; 99.999,5 x 1 | 100.000; 180.000; 360.000; 425.000; 1.700.000; 270.000; 270.000; 100.000 (làm tròn `Math.round`) | 8/8 dòng đúng | Pass |
| TC_JU_14 | [BVA] Mã PAW15 (BR-SPA-03) | (a) afterGroup = 600.000<br>(b) 599.999 x 1<br>(c) 300.000 x 2 (afterGroup 540.000)<br>(d) 220.000 x 3 (afterGroup 594.000)<br>(e) 130.000 x 5 (afterGroup 552.500)<br>(f) 250.000 x 3<br>(g) 160.000 x 5<br>(h) giảm đúng trần 300.000<br>(i) vượt trần<br>(j) `" paw15 "`<br>(k) 20 bé x 200.000 | PAW15 chỉ giảm khi afterGroup ≥ 600.000, giảm 15% afterGroup, trần 300.000. Kết quả: 510.000; 599.999; **540.000**; **594.000**; **552.500**; 573.750; 578.000; 1.700.000; 2.200.000; 850.000; 3.100.000 | 8/11 dòng đúng. (c) thực tế 459.000, (d) 504.900, (e) 469.625: code vẫn giảm PAW15 dù afterGroup < 600.000 vì `SpaBillService.java:48` so ngưỡng với `subtotal` | **Fail** (BUG-01) |
| TC_JU_15 | [EP+NEG] Mã VIPPET25 và mã không hợp lệ (BR-SPA-03) | (a) 100.000 x 1<br>(b) 1.000 x 1 (không có mức tối thiểu)<br>(c) giảm đúng trần 600.000<br>(d) vượt trần<br>(e) 300.000 x 4<br>(f) `" vippet25 "`<br>(g) 333.333 x 1 (làm tròn)<br>cùng các dòng mã sai | (a)–(g): 75.000; 750; 1.800.000; 2.400.000; 810.000; 300.000; 250.000. Mã sai: ném `IllegalArgumentException` "Mã thành viên không hợp lệ: ..." | 12/12 dòng đúng | Pass |

---

## 3. TestNG Test Cases (`LoginServlet`, `RegisterServlet`, `LogoutServlet`, `PackageServlet`)

Chạy tất cả: `mvn test -Ptestng`. Chỉ nhóm smoke: `mvn test -Ptestng -Dgroups=smoke`. Code: `src/test/java/com/demo/testng/{loginservlet,registerservlet,logoutservlet,packageservlet}/`. Request, response, session được giả lập bằng Mockito trong `BaseServletTestNG`.

| ID | Group | Tên Test Case | Điều kiện / Mock | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_NG_01 | `smoke`, `regression` | `LoginServlet.doGet` khi chưa đăng nhập (BR-AUTH-04.1) | (a) `getSession(false) == null`<br>(b) session có nhưng `currentUser == null`<br>(c) thêm `?registered=true` | Forward `/WEB-INF/views/login.jsp`, không redirect; (c) có thông báo `success` | 3/3 dòng đúng | Pass |
| TC_NG_02 | `smoke`, `regression` | `LoginServlet.doPost` đăng nhập hợp lệ (BR-AUTH-04.2) | Tài khoản `admin` và `staff` đúng mật khẩu | Lưu `currentUser` vào session, redirect `/packages` | 2/2 dòng đúng | Pass |
| TC_NG_03 | `regression` | `LoginServlet.doPost` sai thông tin hoặc tài khoản khóa (BR-AUTH-04.2) | 5 dòng: thông tin sai và tài khoản `locked` | Gán `error`, forward lại `login.jsp`, không lưu session | 5/5 dòng đúng | Pass |
| TC_NG_04 | `regression` | `LoginServlet.doGet` khi đã đăng nhập (BR-AUTH-04.1) | Session có `currentUser` | Redirect `/packages`, không hiện lại form | 1/1 dòng đúng | Pass |
| TC_NG_05 | `smoke`, `regression` | `RegisterServlet.doPost` hợp lệ (BR-AUTH-04.4) | 2 bộ dữ liệu đăng ký hợp lệ | Lưu tài khoản, redirect `/login?registered=true` | 2/2 dòng đúng | Pass |
| TC_NG_06 | `regression` | `RegisterServlet`: `doGet` và `doPost` không hợp lệ (BR-AUTH-04.3, 04.4) | `doGet`; các dòng `doPost` với dữ liệu sai | `doGet` forward `register.jsp`; `doPost` gán `error`, forward lại `register.jsp` | 7/7 dòng đúng | Pass |
| TC_NG_07 | `regression` | `LogoutServlet.doGet` (BR-AUTH-04.5) | (a) có session<br>(b) không có session | (a) `invalidate()` rồi redirect `/login`<br>(b) vẫn redirect `/login` | 2/2 dòng đúng | Pass |
| TC_NG_08 | `regression` | Chặn truy cập `/packages` khi chưa đăng nhập, cả GET và POST (BR-PKG-01) | GET và POST, mỗi loại với hai tình huống: không có session, session không có `currentUser` | Redirect `/login`; dữ liệu không đổi | 2/4 dòng đúng. Hai dòng POST: `doPost` không kiểm tra đăng nhập nên không redirect (`PackageServlet.java`) | **Fail** (BUG-02) |
| TC_NG_09 | `smoke`, `regression` | `PackageServlet.doGet` đã đăng nhập: liệt kê và tìm kiếm (BR-PKG-01, BR-PKG-07) | Từ khóa `null`, rỗng, `pk-001`, `CHÓ`, `zzz-khong-co` | Gán attribute `packages` với 5, 5, 1, 3, 0 gói; forward `packages.jsp` | 5/5 dòng đúng | Pass |
| TC_NG_10 | `regression` | `PackageServlet.doPost` đã đăng nhập: thêm, sửa, xóa (BR-PKG-02..07) | 8 dòng: thêm, sửa, xóa thành công và các trường hợp lỗi | Thành công: redirect `/packages`; lỗi: gán `error`, forward lại `packages.jsp` | 8/8 dòng đúng | Pass |

---

## 4. Selenium POM Test Cases (`login.jsp`, `register.jsp`, `packages.jsp`)

Chạy: `mvn test -Pselenium` (thêm `-Dheadless=true` để chạy ẩn). Code: `src/test/java/com/demo/selenium/{base,pages,tests}/`. Ảnh chụp: `target/screenshots/`; report: `target/extent-reports/selenium-report.html`.

| ID | Tên Test Case | Các bước thực hiện | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_SE_01 | Đăng nhập thành công (BR-AUTH-01, 04) | (a) `admin / Admin123`<br>(b) `staff / Staff123`: mở `/login`, nhập, bấm `#btn-login` | Chuyển sang `/packages`, `#welcome-user` có tên đăng nhập | 2/2 dòng đúng | Pass |
| TC_SE_02 | Đăng nhập thất bại (BR-AUTH-01, 04) | (a) sai mật khẩu<br>(b) tài khoản không tồn tại<br>(c) tài khoản `locked` | Ở lại `/login`, `#error-msg` báo đúng nội dung | 3/3 dòng đúng | Pass |
| TC_SE_03 | Chặn truy cập và đăng xuất (BR-PKG-01, BR-AUTH-04.5) | (a) mở `/packages` khi chưa đăng nhập<br>(b) đăng nhập, đăng xuất, mở lại `/packages` | Cả hai trường hợp bị chuyển về `/login` | 2/2 dòng đúng | Pass |
| TC_SE_04 | Đăng ký thành công rồi đăng nhập (BR-AUTH-03, 04) | Điền form đăng ký với username mới, bấm `#btn-register`, rồi đăng nhập bằng tài khoản vừa tạo | `/login?registered=true` có "Đăng ký tài khoản thành công"; đăng nhập xong vào `/packages`, `#welcome-user` có username | 1/1 dòng đúng | Pass |
| TC_SE_05 | Đăng ký thất bại (BR-AUTH-03, 04) | (a) trùng username `admin`<br>(b) xác nhận mật khẩu sai<br>(c) email `abc@fpt`<br>(d) mật khẩu `abcdefgh` (không có số)<br>(e) username `ab` | Ở lại `/register`, `#error-msg` báo đúng thông báo của `AuthService` | 5/5 dòng đúng | Pass |
| TC_SE_06 | Thêm gói chăm sóc (BR-PKG-02..07) | Đăng nhập, điền form với mã mới, bấm `#btn-save` | Hiện "Thêm gói chăm sóc mới thành công"; bảng có dòng mới đúng dữ liệu | 1/1 dòng đúng | Pass |
| TC_SE_07 | Thêm gói với dữ liệu sai (BR-PKG-02..06) | 6 dòng dữ liệu sai theo BR-PKG-02..06 | `#error-msg` báo lỗi, số dòng trong bảng không đổi | 6/6 dòng đúng | Pass |
| TC_SE_08 | Tìm kiếm gói (BR-PKG-07) | Tìm theo mã, tên, loại thú cưng (không phân biệt hoa thường), từ khóa không khớp, từ khóa rỗng | Bảng chỉ còn dòng khớp; không khớp thì rỗng; từ khóa rỗng hiện lại đủ | 1/1 dòng đúng | Pass |
| TC_SE_09 | Cập nhật gói (BR-PKG-07) | Tạo gói, bấm Sửa (form nạp đúng id và mã), đổi tên và giá, bấm `#btn-save` | Hiện "Cập nhật gói chăm sóc thành công"; dòng cũ đổi tên và giá, số dòng không đổi | Form nạp đúng, nhưng sau khi bấm Lưu không có `#success-msg`; `#error-msg` = "Mã gói đã tồn tại: PK-845413". Trường ẩn `#package-id` có `name="packageId"` (`packages.jsp:53`) trong khi servlet đọc `id`, nên lần lưu bị coi là thêm mới | **Fail** (BUG-03) |
| TC_SE_10 | Xóa gói (BR-PKG-07) | Tạo gói, bấm Xóa | Hiện "Đã xóa gói chăm sóc thành công"; dòng biến mất khỏi bảng | 1/1 dòng đúng | Pass |
