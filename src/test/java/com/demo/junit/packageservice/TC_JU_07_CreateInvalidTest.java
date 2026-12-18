package com.demo.junit.packageservice;

import com.demo.repository.DataStore;
import com.demo.service.PackageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** TC_JU_07 - [BVA+NEG] Thêm gói thất bại khi vi phạm ràng buộc từng trường (BR-PKG-02..06). Loại: Negative. */
@DisplayName("TC_JU_07 - PackageService.create: dữ liệu không hợp lệ")
class TC_JU_07_CreateInvalidTest {

    private static final String CODE = "PK-100";
    private static final String NAME = "Tắm Khô Nhanh";
    private static final double PRICE = 200_000;
    private static final int SLOTS = 10;
    private static final String PET = "Chó Nhỏ";

    private PackageService packageService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        packageService = new PackageService();
    }

    static Stream<Arguments> invalidPackages() {
        return Stream.of(
                // ----- code -----
                Arguments.of("(a) code null", null, NAME, PRICE, SLOTS, PET),
                Arguments.of("(b) code rỗng", "", NAME, PRICE, SLOTS, PET),
                Arguments.of("(c) code 2 ký tự - dưới biên", "PK", NAME, PRICE, SLOTS, PET),
                Arguments.of("(d) code 16 ký tự - vượt biên", "ABCDEFGHIJ-12345", NAME, PRICE, SLOTS, PET),
                Arguments.of("(e) code chứa gạch dưới", "PK_100", NAME, PRICE, SLOTS, PET),
                Arguments.of("(f) code chứa khoảng trắng ở giữa", "PK 100", NAME, PRICE, SLOTS, PET),
                // ----- name -----
                Arguments.of("(g) name null", CODE, null, PRICE, SLOTS, PET),
                Arguments.of("(h) name 1 ký tự - dưới biên", CODE, "A", PRICE, SLOTS, PET),
                Arguments.of("(i) name chỉ có khoảng trắng", CODE, "     ", PRICE, SLOTS, PET),
                Arguments.of("(j) name 101 ký tự - vượt biên", CODE, "N".repeat(101), PRICE, SLOTS, PET),
                // ----- basePrice -----
                Arguments.of("(k) giá = 0", CODE, NAME, 0.0, SLOTS, PET),
                Arguments.of("(l) giá âm", CODE, NAME, -1.0, SLOTS, PET),
                Arguments.of("(m) giá = 20.000.001 - vượt biên", CODE, NAME, 20_000_001.0, SLOTS, PET),
                // ----- dailySlots -----
                Arguments.of("(n) slots = -1", CODE, NAME, PRICE, -1, PET),
                Arguments.of("(o) slots = 101 - vượt biên", CODE, NAME, PRICE, 101, PET),
                // ----- petType -----
                Arguments.of("(p) petType 1 ký tự", CODE, NAME, PRICE, SLOTS, "A"),
                Arguments.of("(q) petType rỗng", CODE, NAME, PRICE, SLOTS, ""),
                Arguments.of("(r) petType null", CODE, NAME, PRICE, SLOTS, null),
                Arguments.of("(s) petType 41 ký tự - vượt biên", CODE, NAME, PRICE, SLOTS, "P".repeat(41))
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidPackages")
    @DisplayName("Vi phạm ràng buộc -> IllegalArgumentException, không lưu gói mới")
    void createFail(String label, String code, String name, double price, int slots, String petType) {
        assertThrows(IllegalArgumentException.class, () -> packageService.create(code, name, price, slots, petType));

        assertEquals(5, packageService.findAll().size(), "Danh sách phải giữ nguyên 5 gói seed");
        assertNull(packageService.findById(6));
    }
}
