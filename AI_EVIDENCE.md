# AI_EVIDENCE.md — Test Plan (Y2) & Minh chứng 5 Giai đoạn AI (Y6)

## Phần 1: Test Plan ngắn gọn (Y2)

Mục tiêu: kiểm tra code DEV của Pet Spa Mini có đúng `BUSINESS_RULES.md` không, và ghi chỗ sai thành bug. `BUSINESS_RULES.md` là chuẩn; khi code và đặc tả khác nhau thì test Fail.

Phạm vi kiểm thử:

* JUnit 5, tầng Service: `AuthService`, `PackageService`, `SpaBillService`.
* TestNG + Mockito, tầng Servlet: `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `PackageServlet`.
* Selenium WebDriver (POM), giao diện: `login.jsp`, `register.jsp`, `packages.jsp`.

Ngoài phạm vi: `DataStore` (chỉ dùng gián tiếp), CSS và bố cục, kiểm thử hiệu năng và bảo mật, trình duyệt ngoài Chrome.

Công cụ: Java 17 (build bằng JDK 21), Maven 3.10, JUnit 5.11.4, TestNG 7.10.2, Mockito 5.14.2, Selenium 4.27.0, ExtentReports 5.1.2, Embedded Tomcat 10.1, Chrome (headless khi chạy CI), GitHub Actions.

Chiến lược dữ liệu test:

* Kỹ thuật: phân vùng tương đương, giá trị biên (mã 3/15 ký tự, tên 2/100, giá 20.000.000, slots 100, ngưỡng PAW15 600.000, trần giảm 300.000 và 600.000), negative test.
* Mỗi TC chạy nhiều dòng dữ liệu bằng `@ParameterizedTest` / `@DataProvider`; mỗi dòng có Expected riêng.
* JUnit và TestNG gọi `DataStore.getInstance().reset()` trước từng dòng. Selenium sinh dữ liệu riêng (username `u<timestamp>`, mã `PK-<6 số cuối timestamp>`) để chạy lại được.

Tiêu chí Pass/Fail:

* Một dòng Pass khi kết quả thực tế bằng Expected rút ra từ `BUSINESS_RULES.md`. Một TC Pass khi mọi dòng Pass.
* Số lượng: JUnit ≥ 12 TC (có 15), TestNG ≥ 8 TC với ≥ 3 smoke (có 10, trong đó 4 smoke), Selenium ≥ 8 TC (có 10).
* Test Fail do code DEV sai đặc tả được giữ nguyên là Fail và ghi vào `docs/bug-report.md`; không sửa `src/main/`.

Kết quả: JUnit 138/141 Pass, TestNG 37/39 Pass (smoke 12/12), Selenium 22/23 Pass. Chi tiết ở `docs/test-report.md`. Workflow CI đã viết nhưng chưa chạy trên GitHub.

Rủi ro đã gặp: Selenium chạy chậm (mỗi test mở một Chrome, mạng tải ChromeDriver chậm); `mvn compile exec:java` của README trả HTTP 503 trên JSP nên CI dùng `exec:exec`.

---

## Phần 2: Minh chứng 5 Giai đoạn Sử dụng AI (Y6)

Công cụ AI dùng: Claude Code, chạy trực tiếp trên máy. Đề này làm sau đề Clinic Schedule Mini (cùng cấu trúc, khác tên miền), nên phần khung test được chuyển sang từ đề trước rồi sửa theo `BUSINESS_RULES.md` mới.

### Giai đoạn 1: Phân tích `BUSINESS_RULES.md` & Thiết kế Test Case
- **Prompt đã dùng:** "https://github.com/tqbinh1268/SourceTest261218C5 tôi mới được giao đề này, làm đề này luôn đi". Ở đề trước, prompt đầu là: "Ở đây tôi có đề cho môn SOF309 …, đề yêu cầu làm hết các phần có trong readme … https://github.com/nhan0x/SOF309ProjectTestDemo ở đây thầy có gửi một project demo … Nhớ là phải tách TestNG, selenium, junit5".
- **Kết quả AI & Hiệu chỉnh của sinh viên:** AI đọc `README.md` và `BUSINESS_RULES.md`, đối chiếu từng quy tắc (BR-AUTH, BR-PKG, BR-SPA) với code trong `src/main/` và tìm ra 3 chỗ lệch có chú thích "Seeded Bug". Bảng 35 TC chia theo EP, BVA, NEG nằm trong `testcase.md`. Điểm cần kiểm tra lại: số lượt chạy của từng TC do dòng dữ liệu quyết định, nên cột Actual phải lấy từ report, không viết theo trí nhớ.

### Giai đoạn 2: Sinh code JUnit 5 (Service & Biên)
- **Prompt đã dùng:** dùng lại yêu cầu ban đầu ở trên; không có prompt riêng cho từng class.
- **Kết quả AI & Hiệu chỉnh của sinh viên:** 15 class `TC_JU_01..15`. Nhóm `AuthService` chuyển từ đề trước bằng `sed` (đổi email `@clinic.vn` sang `@petspa.vn`). Lỗi của AI ở bước này: `sed` bỏ sót chuỗi viết hoa `ADMIN@CLINIC.VN` trong một dòng của TC_JU_05, làm dòng đó Fail vì dữ liệu test sai, không phải bug. Phát hiện khi chạy lần đầu (142 Pass, 4 Fail thay vì 3), sửa thành `ADMIN@PETSPA.VN`. Sau khi sửa chỉ còn 3 dòng Fail của TC_JU_14, đúng BUG-01.

### Giai đoạn 3: Sinh code TestNG + Mockito (Servlet & `smoke`)
- **Prompt đã dùng:** như trên.
- **Kết quả AI & Hiệu chỉnh của sinh viên:** `BaseServletTestNG` giả lập request, response, session bằng Mockito; 10 class `TC_NG_01..10`, nhóm `smoke` gồm TC_NG_01, 02, 05, 09. `testng.xml` đổi sang `<package name="com.demo.testng.*"/>` để quét các package con. Chạy `-Dgroups=smoke` ra 12 lượt, 12 Pass. TC_NG_08 Fail hai dòng POST vì `PackageServlet.doPost` không kiểm tra đăng nhập (BUG-02).

### Giai đoạn 4: Sinh code Selenium POM + Screenshot/ExtentReport
- **Prompt đã dùng:** "chạy lại selenium một lần nữa đi lần này tắt headless hay headed gì đó" (lần chạy có cửa sổ trình duyệt).
- **Kết quả AI & Hiệu chỉnh của sinh viên:** `SeleniumBase`, `EmbeddedServer`, `ScreenshotExtension`, `ExtentManager`, ba Page Object (`LoginPage`, `RegisterPage`, `PackagePage`) và 10 class `TC_SE_01..10`. Selenium chạy bằng JUnit 5, TestNG chỉ dùng cho servlet. Vấn đề thực tế: lần chạy headless đầu bị treo hơn 4 phút ở bước tải ChromeDriver vì mạng chậm; mình dừng tiến trình đó (chỉ tiến trình do AI khởi động) rồi chạy lại. Kết quả: 22 Pass, 1 Fail (TC_SE_09, BUG-03). Hai TC đăng ký (TC_SE_04, TC_SE_05) được chạy riêng và Pass 6/6 dòng.

### Giai đoạn 5: Đối soát Bug thực tế & Hoàn thiện CI/CD
- **Các bug phát hiện được (Fail đúng theo `BUSINESS_RULES.md`):**
  1. **BUG-01** (`SpaBillService.java:48`): mã PAW15 so ngưỡng 600.000 với `subtotal` thay vì `afterGroup`. TC_JU_14 dòng (c), (d), (e) Fail: 300.000 x 2 mong đợi 540.000 nhận 459.000; 220.000 x 3 mong đợi 594.000 nhận 504.900; 130.000 x 5 mong đợi 552.500 nhận 469.625.
  2. **BUG-02** (`PackageServlet.doPost`): không kiểm tra đăng nhập. TC_NG_08 hai dòng POST Fail.
  3. **BUG-03** (`packages.jsp:53`): trường ẩn `name="packageId"` trong khi servlet đọc `id`, nên Sửa thành thêm mới và báo "Mã gói đã tồn tại". TC_SE_09 Fail.
- **CI/CD:** `.github/workflows/ci.yml` có 3 job tách riêng (junit, testng, selenium), chạy khi push và pull request, upload report lên Artifacts. Job `selenium` bật `AppServer` nền bằng `exec:exec`, vì `exec:java` như trong README trả HTTP 503 "Servlet [jsp] is currently unavailable" (Tomcat nhúng không nạp được `JspServlet` trong classloader của Maven). Workflow chưa chạy lần nào trên GitHub.
- **AI code review & quyết định:** AI không sửa test cho khớp code DEV; ba test Fail được giữ nguyên. AI từ chối ghi "Pass" cho hai TC đăng ký khi chưa chạy, và chạy riêng chúng để có số đo thật. Cần đọc lại file này và sửa theo trải nghiệm thật của bạn trước khi nộp.
