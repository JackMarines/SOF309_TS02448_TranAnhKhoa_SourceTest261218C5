package com.demo.junit.packageservice;

import com.demo.model.PetPackage;
import com.demo.repository.DataStore;
import com.demo.service.PackageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * TC_JU_11 - Xóa gói (BR-PKG-07) + dùng Mockito để cô lập tầng Repository.
 * Loại: Positive + Negative.
 */
@DisplayName("TC_JU_11 - PackageService.delete & Mockito DataStore")
class TC_JU_11_DeleteAndMockitoTest {

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
    }

    @Test
    @DisplayName("(a) delete id tồn tại -> xóa được; xóa lần 2 -> IAE")
    void deleteExisting() {
        PackageService packageService = new PackageService();

        assertDoesNotThrow(() -> packageService.delete(1));

        assertNull(packageService.findById(1));
        assertEquals(4, packageService.findAll().size());
        assertThrows(IllegalArgumentException.class, () -> packageService.delete(1));
        assertEquals(4, packageService.findAll().size());
    }

    @Test
    @DisplayName("(b) Mockito: create hợp lệ -> gọi savePackage đúng 1 lần với dữ liệu đã chuẩn hóa")
    void createValidCallsRepositoryOnce() {
        DataStore mockStore = mock(DataStore.class);
        when(mockStore.findPackageByCode("PK-050")).thenReturn(null);
        when(mockStore.savePackage(any(PetPackage.class))).thenAnswer(inv -> inv.getArgument(0));
        PackageService packageService = new PackageService(mockStore);

        packageService.create("  pk-050 ", "  Massage Thư Giãn  ", 320_000, 6, " Mèo Ba Tư ");

        ArgumentCaptor<PetPackage> captor = ArgumentCaptor.forClass(PetPackage.class);
        verify(mockStore).savePackage(captor.capture());
        assertEquals("PK-050", captor.getValue().getCode());
        assertEquals("Massage Thư Giãn", captor.getValue().getName());
        assertEquals("Mèo Ba Tư", captor.getValue().getPetType());
    }

    @Test
    @DisplayName("(c) Mockito: dữ liệu sai -> không bao giờ gọi savePackage")
    void createInvalidNeverCallsRepository() {
        DataStore mockStore = mock(DataStore.class);
        PackageService packageService = new PackageService(mockStore);

        assertThrows(IllegalArgumentException.class,
                () -> packageService.create("PK-051", "Massage Thư Giãn", 0, 6, "Mèo"));
        assertThrows(IllegalArgumentException.class,
                () -> packageService.create("PK-051", "Massage Thư Giãn", 320_000, 101, "Mèo"));

        verify(mockStore, never()).savePackage(any());
    }

    @Test
    @DisplayName("(d) Mockito: delete khi repository báo không có bản ghi -> IAE")
    void deleteWhenRepositoryReturnsFalse() {
        DataStore mockStore = mock(DataStore.class);
        when(mockStore.deletePackage(42)).thenReturn(false);
        PackageService packageService = new PackageService(mockStore);

        assertThrows(IllegalArgumentException.class, () -> packageService.delete(42));
        verify(mockStore).deletePackage(42);
    }
}
