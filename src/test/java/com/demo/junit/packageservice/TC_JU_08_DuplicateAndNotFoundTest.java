package com.demo.junit.packageservice;

import com.demo.model.PetPackage;
import com.demo.repository.DataStore;
import com.demo.service.PackageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TC_JU_08 - [NEG] Trùng mã (không phân biệt hoa/thường) và id không tồn tại (BR-PKG-02, BR-PKG-07). Loại: Negative. */
@DisplayName("TC_JU_08 - PackageService: trùng mã và id không tồn tại")
class TC_JU_08_DuplicateAndNotFoundTest {

    private PackageService packageService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        packageService = new PackageService();
    }

    @ParameterizedTest(name = "create với mã {0} trùng PK-001")
    @ValueSource(strings = {"PK-001", "pk-001", "  Pk-001  "})
    void createDuplicateCode(String code) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> packageService.create(code, "Gói Trùng Mã", 100_000, 5, "Chó Nhỏ"));

        assertTrue(ex.getMessage().contains("đã tồn tại"), "Thông báo: " + ex.getMessage());
        assertEquals(5, packageService.findAll().size());
    }

    @Test
    @DisplayName("(d) update đổi sang mã của gói khác -> IAE, bản ghi giữ nguyên")
    void updateToAnotherPackageCode() {
        assertThrows(IllegalArgumentException.class,
                () -> packageService.update(2, "PK-001", "Cắt Tỉa Tạo Kiểu Pro", 450_000, 10, "Chó & Mèo"));

        PetPackage unchanged = packageService.findById(2);
        assertEquals("PK-002", unchanged.getCode());
    }

    @Test
    @DisplayName("(e) update id không tồn tại -> IAE")
    void updateNotFound() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> packageService.update(999, "PK-999", "Gói Không Có", 100_000, 10, "Mèo"));

        assertTrue(ex.getMessage().contains("999"), "Thông báo: " + ex.getMessage());
        assertEquals(5, packageService.findAll().size());
    }

    @Test
    @DisplayName("(f) delete id không tồn tại -> IAE, danh sách giữ nguyên")
    void deleteNotFound() {
        assertThrows(IllegalArgumentException.class, () -> packageService.delete(999));

        assertEquals(5, packageService.findAll().size());
    }
}
