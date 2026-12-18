package com.demo.junit.spabillservice;

import com.demo.service.SpaBillService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TC_JU_12 - [BVA+NEG] Kiểm tra đầu vào cơ bản: basePrice > 0, 1 <= petsCount <= 20 (BR-SPA-01). Loại: Negative. */
@DisplayName("TC_JU_12 - SpaBillService.calculateBill: đầu vào không hợp lệ")
class TC_JU_12_InvalidInputTest {

    private SpaBillService spaBillService;

    @BeforeEach
    void setUp() {
        spaBillService = new SpaBillService();
    }

    static Stream<Arguments> invalidInputs() {
        return Stream.of(
                Arguments.of("(a) basePrice = 0", 0.0, 1, "Giá gói cơ bản phải lớn hơn 0"),
                Arguments.of("(b) basePrice = -1", -1.0, 1, "Giá gói cơ bản phải lớn hơn 0"),
                Arguments.of("(c) basePrice = -0.01", -0.01, 3, "Giá gói cơ bản phải lớn hơn 0"),
                Arguments.of("(d) petsCount = 0 - dưới biên", 100_000.0, 0, "Số lượng thú cưng phải từ 1 đến 20"),
                Arguments.of("(e) petsCount = -1", 100_000.0, -1, "Số lượng thú cưng phải từ 1 đến 20"),
                Arguments.of("(f) petsCount = 21 - vượt biên", 100_000.0, 21, "Số lượng thú cưng phải từ 1 đến 20"),
                Arguments.of("(g) giá sai và số bé sai -> báo lỗi giá trước", 0.0, 0, "Giá gói cơ bản phải lớn hơn 0")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidInputs")
    @DisplayName("basePrice <= 0 hoặc petsCount ngoài [1, 20] -> IllegalArgumentException")
    void invalidInput(String label, double basePrice, int petsCount, String expectedMessage) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> spaBillService.calculateBill(basePrice, petsCount, null));

        assertTrue(ex.getMessage().contains(expectedMessage),
                "Thông báo phải chứa '" + expectedMessage + "' nhưng là: " + ex.getMessage());
    }
}
