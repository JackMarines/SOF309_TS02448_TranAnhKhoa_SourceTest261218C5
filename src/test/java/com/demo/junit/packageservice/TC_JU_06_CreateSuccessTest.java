package com.demo.junit.packageservice;

import com.demo.model.PetPackage;
import com.demo.repository.DataStore;
import com.demo.service.PackageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** TC_JU_06 - [EP+BVA] Thêm gói hợp lệ, gồm các giá trị biên và chuẩn hóa mã/trim (BR-PKG-02..06). Loại: Positive. */
@DisplayName("TC_JU_06 - PackageService.create: thêm gói hợp lệ")
class TC_JU_06_CreateSuccessTest {

    private PackageService packageService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        packageService = new PackageService();
    }

    static Stream<Arguments> validPackages() {
        return Stream.of(
                Arguments.of("(a) mã viết thường được chuẩn hóa thành chữ hoa",
                        "pk-006", "Chải Lông Dưỡng Ẩm", 300_000.0, 12, "Chó & Mèo", "PK-006"),
                Arguments.of("(b) biên dưới: code 3, name 2, giá 1, slots 0, petType 2",
                        "ABC", "AB", 1.0, 0, "AB", "ABC"),
                Arguments.of("(c) biên trên: code 15, name 100, giá 20.000.000, slots 100, petType 40",
                        "ABCDEFGHIJ-1234", "N".repeat(100), 20_000_000.0, 100, "P".repeat(40), "ABCDEFGHIJ-1234"),
                Arguments.of("(d) mã/tên/loại thú cưng có khoảng trắng hai đầu được trim",
                        "  pk-007  ", "  Cắt Móng Nhanh  ", 80_000.0, 5, "  Mèo  ", "PK-007")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validPackages")
    @DisplayName("Dữ liệu hợp lệ -> tạo thành công, id = 6, danh sách có 6 gói")
    void createSuccess(String label, String code, String name, double price, int slots, String petType, String expectedCode) {
        PetPackage created = assertDoesNotThrow(() -> packageService.create(code, name, price, slots, petType));

        assertEquals(6, created.getId(), "Seed có 5 gói nên gói mới phải có id = 6");
        assertEquals(expectedCode, created.getCode());
        assertEquals(name.trim(), created.getName());
        assertEquals(price, created.getBasePrice());
        assertEquals(slots, created.getDailySlots());
        assertEquals(petType.trim(), created.getPetType());

        assertEquals(6, packageService.findAll().size());
        PetPackage stored = packageService.findById(6);
        assertNotNull(stored);
        assertEquals(expectedCode, stored.getCode());
    }
}
