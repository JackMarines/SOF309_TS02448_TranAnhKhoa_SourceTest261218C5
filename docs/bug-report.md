# Bug Report — Pet Spa Mini (SOF309)

Ba lỗi dưới đây nằm trong code DEV (`src/main/`), mỗi lỗi do một bộ test khác nhau phát hiện. Expected lấy từ `BUSINESS_RULES.md`. Thư mục `src/main/` không bị sửa; test được giữ nguyên trạng thái Fail.

| Bug | Mức độ | Quy tắc vi phạm | Bộ test phát hiện | TC Fail |
| :--- | :---: | :--- | :--- | :--- |
| BUG-01 | Cao (tính sai tiền) | BR-SPA-03 | JUnit 5 | TC_JU_14 dòng (c), (d), (e) |
| BUG-02 | Cao (thiếu phân quyền) | BR-PKG-01 | TestNG | TC_NG_08 dòng POST |
| BUG-03 | Trung bình (chức năng Sửa hỏng) | BR-PKG-07 | Selenium | TC_SE_09 |

## BUG-01: PAW15 so ngưỡng với `subtotal` thay vì `afterGroup`

* **Vị trí:** `src/main/java/com/demo/service/SpaBillService.java:48`.
* **Quy tắc:** BR-SPA-03: mã `PAW15` chỉ áp dụng khi số tiền sau khi giảm theo nhóm (`afterGroup`) đạt ít nhất 600.000.
* **Code hiện tại:** `if (subtotal >= MIN_AFTER_GROUP_FOR_PAW15)`, so với số tiền trước khi giảm nhóm.
* **Tái hiện:** `calculateBill(300000, 2, "PAW15")`, `calculateBill(220000, 3, "PAW15")`, `calculateBill(130000, 5, "PAW15")`.

| Đầu vào | afterGroup | Expected | Actual |
| :--- | ---: | ---: | ---: |
| 300.000 x 2 bé | 540.000 | 540.000 (không giảm) | 459.000 |
| 220.000 x 3 bé | 594.000 | 594.000 (không giảm) | 504.900 |
| 130.000 x 5 bé | 552.500 | 552.500 (không giảm) | 469.625 |

* **Ảnh hưởng:** khách bị giảm giá khi chưa đủ điều kiện, doanh thu thấp hơn đặc tả. Chỉ xảy ra khi `subtotal ≥ 600.000` nhưng `afterGroup < 600.000`.
* **Đề xuất sửa:** đổi điều kiện thành `afterGroup >= MIN_AFTER_GROUP_FOR_PAW15`.
* **Bằng chứng:** `target/surefire-reports/com.demo.junit.spabillservice.TC_JU_14_Paw15Test.txt` (`expected: <540000.0> but was: <459000.0>`, `<594000.0>` / `<504900.0>`, `<552500.0>` / `<469625.0>`).

## BUG-02: `PackageServlet.doPost` không kiểm tra đăng nhập

* **Vị trí:** `src/main/java/com/demo/servlet/PackageServlet.java`, hàm `doPost`.
* **Quy tắc:** BR-PKG-01: mọi request tới `/packages` (cả GET và POST) khi chưa đăng nhập phải redirect `/login`.
* **Hiện tượng:** `doGet` có kiểm tra, `doPost` thì không. POST khi chưa đăng nhập vẫn xử lý thêm, sửa, xóa.
* **Tái hiện:** gọi `new PackageServlet().doPost(req, resp)` với `getSession(false) == null` (hoặc session không có `currentUser`).
* **Expected:** `resp.sendRedirect("/login")`, dữ liệu không đổi. **Actual:** không có redirect, servlet vẫn xử lý.
* **Ảnh hưởng:** người chưa đăng nhập gửi POST trực tiếp là thêm, sửa, xóa được gói dịch vụ.
* **Đề xuất sửa:** thêm đoạn kiểm tra đăng nhập ở đầu `doPost`, giống `doGet`.
* **Bằng chứng:** TC_NG_08 hai dòng POST: `Wanted but not invoked: httpServletResponse.sendRedirect("/login")`.

## BUG-03: nút Sửa gửi sai tên tham số, sửa thành thêm mới

* **Vị trí:** `src/main/webapp/WEB-INF/views/packages.jsp:53` (trường ẩn `#package-id`), `PackageServlet.java` (servlet đọc tham số `id`).
* **Quy tắc:** BR-PKG-07: bấm Sửa, đổi dữ liệu, bấm Lưu phải cập nhật đúng bản ghi.
* **Code hiện tại:** `<input type="hidden" id="package-id" name="packageId">`, trong khi servlet đọc `req.getParameter("id")`.
* **Tái hiện:** đăng nhập, tạo gói, bấm Sửa, đổi tên và giá, bấm Lưu.
* **Expected:** "Cập nhật gói chăm sóc thành công", số dòng không đổi. **Actual:** servlet không thấy `id` nên coi là thêm mới, báo "Mã gói đã tồn tại: PK-845413".
* **Ảnh hưởng:** chức năng Sửa gói hoàn toàn không dùng được từ giao diện.
* **Đề xuất sửa:** đổi `name="packageId"` thành `name="id"` trong `packages.jsp`.
* **Bằng chứng:** TC_SE_09, ảnh `target/screenshots/TC_SE_09_*_RESULT_FAIL.png` và `target/extent-reports/selenium-report.html`. TC_JU_09 (tầng service) Pass, cho thấy lỗi chỉ nằm ở lớp giao diện và servlet. TC_NG_10 Pass vì test truyền thẳng tham số `id` vào request giả, không đi qua form.
