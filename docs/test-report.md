# Test Report — Pet Spa Mini (SOF309)

Ngày chạy: 18/12/2026. Máy: Windows 11, JDK 21 (biên dịch target 17), Maven 3.10, Chrome 158. Không sửa `src/main/`.

## 1. Kết quả tổng hợp

| Bộ test | Lệnh | Số TC | Lượt chạy | Pass | Fail |
| :--- | :--- | :---: | :---: | :---: | :---: |
| JUnit 5 | `mvn test -Pjunit` | 15 | 141 | 138 | 3 |
| TestNG (đầy đủ) | `mvn test -Ptestng` | 10 | 39 | 37 | 2 |
| TestNG nhóm `smoke` | `mvn test -Ptestng -Dgroups=smoke` | 4 | 12 | 12 | 0 |
| Selenium | `mvn test -Pselenium` | 10 | 23 | 22 | 1 |

Tổng cộng 35 TC, vượt mức tối thiểu của đề (≥ 28; JUnit ≥ 12, TestNG ≥ 8 trong đó ≥ 3 smoke, Selenium ≥ 8).

Cả 6 lượt Fail đều do lỗi trong code DEV, không do test. Chi tiết ở `docs/bug-report.md`.

| Bug | Bộ test bắt được | TC Fail | Fail tại (test) | Vị trí lỗi trong code DEV |
| :--- | :--- | :--- | :--- | :--- |
| BUG-01: mã PAW15 so ngưỡng 600.000 với `subtotal` thay vì `afterGroup` | JUnit | TC_JU_14, 3 dòng (c), (d), (e): 540.000 nhận 459.000; 594.000 nhận 504.900; 552.500 nhận 469.625 | `TC_JU_14_Paw15Test.java:54` (`assertEquals`) | `SpaBillService.java:48` |
| BUG-02: `doPost` không kiểm tra đăng nhập | TestNG | TC_NG_08, 2 dòng POST (b), (d): `Wanted but not invoked: sendRedirect("/login")` | `TC_NG_08_AuthGuardServletTestNG.java:54` (`assertRedirectedTo`) | `PackageServlet.java:46` (`doPost`, thiếu `isAuthenticated`) |
| BUG-03: nút Sửa gửi `packageId`, servlet đọc `id`, nên sửa thành thêm mới | Selenium | TC_SE_09: không có `#success-msg`, `#error-msg` = "Mã gói đã tồn tại: PK-845413" | `TC_SE_09_UpdatePackageSeleniumTest.java:37` (`assertEquals` thông báo thành công) | `packages.jsp:53` (`name="packageId"`), `PackageServlet.java:58` (đọc `id`) |


## 2. Vị trí các report (Y3)

| Bộ test | File | Ghi chú |
| :--- | :--- | :--- |
| JUnit 5 | `target/surefire-reports/*.txt`, `TEST-*.xml` | Maven Surefire |
| TestNG | `target/surefire-reports/emailable-report.html`, `index.html` | TestNG HTML report |
| TestNG | `target/extent-reports/testng-report.html` | Extent Report, sinh bởi `ExtentTestNGListener` |
| Selenium | `target/extent-reports/selenium-report.html` | Extent Report, ảnh nhúng sẵn |
| Selenium | `target/screenshots/*.png` | Ảnh theo bước và ảnh kết quả `RESULT_PASS` / `RESULT_FAIL` |

Thư mục `target/` nằm trong `.gitignore`, nên thầy cần chạy lại lệnh để sinh report. Trên GitHub Actions, các report được upload thành Artifacts.

## 3. Cách chạy lại

Chạy từ thư mục gốc (nơi có `pom.xml`), ba bộ chạy tách riêng:

```powershell
mvn test -Pjunit
mvn test -Ptestng
mvn test -Ptestng -Dgroups=smoke
mvn test -Pselenium                       # có cửa sổ Chrome
mvn test -Pselenium -Dheadless=true       # chạy ẩn
mvn test -Pselenium "-Dtest=TC_SE_09*"    # chạy riêng một TC
```

Lệnh trả `BUILD FAILURE` khi có test Fail. Với bài này đó là kết quả mong đợi vì 3 bug có chủ đích.

Selenium dùng Tomcat nhúng của test (cổng ngẫu nhiên), không cần bật `AppServer`. Muốn chạy vào một server có sẵn thì thêm `-DbaseUrl=http://localhost:8080`; CI dùng cách này.

## 4. Vấn đề môi trường đã gặp

* **`mvn compile exec:java` trả HTTP 503 "Servlet [jsp] is currently unavailable".** `exec:java` chạy `AppServer.main` trong classloader của Maven, nên Tomcat nhúng không nạp được `org.apache.jasper.servlet.JspServlet`. Lỗi nằm ở cách chạy, `src/main/` không sửa. Cách chạy được: `mvn compile exec:exec "-Dexec.executable=java" "-Dexec.args=-classpath %classpath com.demo.AppServer"`, hoặc chạy `AppServer.main` trong IDE. Workflow CI dùng `exec:exec`.
* **Selenium chạy chậm.** Mỗi test mở một Chrome mới (để phiên đăng nhập sạch), và mạng tới `storage.googleapis.com` chậm khi Selenium Manager tải ChromeDriver lần đầu. Mỗi lượt khoảng 40 đến 60 giây trên máy này; cả bộ mất hơn 15 phút.
* **Cảnh báo `Unable to find version of CDP ... 158`.** Selenium 4.27 chưa có gói CDP cho Chrome 158. Chỉ là cảnh báo, test không dùng CDP nên không ảnh hưởng kết quả.

## 5. CI/CD (Y4)

File `.github/workflows/ci.yml` chạy khi `push`, `pull_request` và `workflow_dispatch`. Ba job độc lập:

1. `junit`: `mvn test -Pjunit`.
2. `testng`: chạy đầy đủ, rồi `-Dgroups=smoke`; report mỗi lượt được chép sang thư mục riêng.
3. `selenium`: bật `AppServer` nền bằng `exec:exec`, đợi cổng 8080, rồi `mvn test -Pselenium -Dheadless=true -DbaseUrl=http://localhost:8080`.

Mỗi job dùng `-Dmaven.test.failure.ignore=true` (vì có test Fail có chủ đích) để bước upload `surefire-reports`, `extent-reports`, `screenshots` vẫn chạy (`if: always()`), và `.github/scripts/summarize.sh` ghi số Pass/Fail vào trang Summary. Workflow chưa chạy trên GitHub tại thời điểm viết báo cáo này.

## 6. Bảng trình bày bảo vệ (Y6)

| Phần | Nội dung | Nằm ở đâu |
| :--- | :--- | :--- |
| Thiết kế test | 35 TC, thiết kế từ `BUSINESS_RULES.md` bằng EP, BVA, NEG | `testcase.md` |
| JUnit 5 | Test tầng service, `@ParameterizedTest`, Mockito ở TC_JU_11 | `src/test/java/com/demo/junit/` |
| TestNG | Test servlet với request giả, `@DataProvider`, nhóm `smoke` và `regression` | `src/test/java/com/demo/testng/` |
| Selenium POM | `LoginPage`, `RegisterPage`, `PackagePage` kế thừa `BasePage`; test không chứa locator | `src/test/java/com/demo/selenium/` |
| Bug tìm được | BUG-01, BUG-02, BUG-03 | `docs/bug-report.md` |
| CI | 3 job tách riêng, upload report | `.github/workflows/ci.yml` |
| Dùng AI | Test Plan và 5 giai đoạn | `AI_EVIDENCE.md` |
