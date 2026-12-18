package com.demo.junit.packageservice;

import com.demo.model.PetPackage;
import com.demo.repository.DataStore;
import com.demo.service.PackageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** TC_JU_09 - [EP+BVA] Cập nhật gói: giữ nguyên mã của chính mình, đổi mã, biên giá/slots (BR-PKG-02..07). Loại: Positive + Negative. */
@DisplayName("TC_JU_09 - PackageService.update: cập nhật gói")
class TC_JU_09_UpdateTest {

    private PackageService packageService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        packageService = new PackageService();
    }

    static Stream<Arguments> validUpdates() {
        return Stream.of(
                Arguments.of("(a) giữ nguyên mã của chính mình", 1, "PK-001", "Tắm Sấy Thơm Mát V2", 270_000.0, 18, "Chó Nhỏ", "PK-001"),
                Arguments.of("(b) đổi sang mã chưa dùng (viết thường -> chữ hoa)", 2, "pk-009", "Cắt Tỉa Mùa Hè", 480_000.0, 12, "Chó & Mèo", "PK-009"),
                Arguments.of("(c) biên trên giá = 20.000.000, slots = 100", 3, "PK-003", "Spa Thư Giãn Bùn Khoáng", 20_000_000.0, 100, "Mèo Anh", "PK-003"),
                Arguments.of("(d) biên dưới giá = 1, slots = 0 (tạm hết lịch)", 4, "PK-004", "Vệ Sinh Tai & Móng Cơ Bản", 1.0, 0, "Tất cả", "PK-004")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validUpdates")
    @DisplayName("Cập nhật hợp lệ -> lưu đúng bản ghi, không thêm gói mới")
    void updateSuccess(String label, int id, String code, String name, double price, int slots, String petType, String expectedCode) {
        PetPackage updated = assertDoesNotThrow(() -> packageService.update(id, code, name, price, slots, petType));

        assertEquals(id, updated.getId());
        PetPackage stored = packageService.findById(id);
        assertEquals(expectedCode, stored.getCode());
        assertEquals(name, stored.getName());
        assertEquals(price, stored.getBasePrice());
        assertEquals(slots, stored.getDailySlots());
        assertEquals(petType, stored.getPetType());
        assertEquals(5, packageService.findAll().size(), "Update không được tạo bản ghi mới");
    }

    @Test
    @DisplayName("(e) cập nhật với dữ liệu sai -> IAE, bản ghi giữ nguyên giá trị cũ")
    void updateInvalidKeepsRecord() {
        assertThrows(IllegalArgumentException.class,
                () -> packageService.update(1, "PK-001", "A", 270_000, 18, "Chó Nhỏ"));
        assertThrows(IllegalArgumentException.class,
                () -> packageService.update(1, "PK-001", "Tắm Sấy Thơm Mát V2", 20_000_001, 18, "Chó Nhỏ"));
        assertThrows(IllegalArgumentException.class,
                () -> packageService.update(1, "PK-001", "Tắm Sấy Thơm Mát V2", 270_000, 101, "Chó Nhỏ"));

        PetPackage unchanged = packageService.findById(1);
        assertEquals("Tắm Sấy Thơm Mát", unchanged.getName());
        assertEquals(250_000.0, unchanged.getBasePrice());
        assertEquals(15, unchanged.getDailySlots());
    }
}
