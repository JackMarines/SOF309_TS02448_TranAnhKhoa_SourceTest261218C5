package com.demo.junit.packageservice;

import com.demo.model.PetPackage;
import com.demo.repository.DataStore;
import com.demo.service.PackageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** TC_JU_10 - [EP] Tìm kiếm theo mã / tên / loại thú cưng, không phân biệt hoa thường (BR-PKG-07). Loại: Positive + Negative. */
@DisplayName("TC_JU_10 - PackageService.search")
class TC_JU_10_SearchTest {

    private PackageService packageService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        packageService = new PackageService();
    }

    static Stream<Arguments> keywords() {
        return Stream.of(
                Arguments.of("(a) theo mã viết thường 'pk-003' (PK-003)", "pk-003", 1),
                Arguments.of("(b) theo loại thú cưng chữ HOA 'CHÓ' (PK-001, PK-002, PK-005)", "CHÓ", 3),
                Arguments.of("(c) theo loại thú cưng 'mèo' (PK-002, PK-003)", "mèo", 2),
                Arguments.of("(d) khớp một phần mã 'PK-00' (cả 5 gói)", "PK-00", 5),
                Arguments.of("(e) theo tên 'spa' (PK-003)", "spa", 1),
                Arguments.of("(f) từ khóa có khoảng trắng hai đầu '  tắm  ' (PK-001)", "  tắm  ", 1),
                Arguments.of("(g) không khớp gói nào", "xyz-khong-co", 0)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("keywords")
    void searchByKeyword(String label, String keyword, int expectedCount) {
        List<PetPackage> result = packageService.search(keyword);

        assertEquals(expectedCount, result.size(), "Kết quả: " + result.stream().map(PetPackage::getCode).toList());
    }

    @ParameterizedTest(name = "(h) keyword = [{0}] -> trả về cả 5 gói")
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void searchBlankReturnsAll(String keyword) {
        assertEquals(5, packageService.search(keyword).size());
    }
}
