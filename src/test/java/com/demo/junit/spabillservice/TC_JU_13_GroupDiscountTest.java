package com.demo.junit.spabillservice;

import com.demo.service.SpaBillService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * TC_JU_13 - [EP+BVA] Giảm giá theo số bé: 1 bé 0%, 2-4 bé 10%, 5-20 bé 15%; không có mã thành viên (BR-SPA-02, BR-SPA-04).
 * Loại: Positive.
 */
@DisplayName("TC_JU_13 - SpaBillService.calculateBill: giảm giá theo số bé")
class TC_JU_13_GroupDiscountTest {

    private SpaBillService spaBillService;

    @BeforeEach
    void setUp() {
        spaBillService = new SpaBillService();
    }

    static Stream<Arguments> cases() {
        return Stream.of(
                Arguments.of("(a) 1 bé - biên dưới, giảm 0%", 100_000.0, 1, null, 100_000.0),
                Arguments.of("(b) 2 bé - biên dưới mức 10%", 100_000.0, 2, null, 180_000.0),
                Arguments.of("(c) 4 bé - biên trên mức 10%", 100_000.0, 4, null, 360_000.0),
                Arguments.of("(d) 5 bé - biên dưới mức 15%", 100_000.0, 5, null, 425_000.0),
                Arguments.of("(e) 20 bé - biên trên", 100_000.0, 20, null, 1_700_000.0),
                Arguments.of("(f) mã rỗng -> không giảm thêm", 100_000.0, 3, "", 270_000.0),
                Arguments.of("(g) mã chỉ có khoảng trắng -> không giảm thêm", 100_000.0, 3, "   ", 270_000.0),
                Arguments.of("(h) làm tròn Math.round: 99.999,5 x 1 -> 100.000", 99_999.5, 1, null, 100_000.0)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("cases")
    @DisplayName("Tổng tiền đúng theo bậc giảm giá nhóm")
    void groupDiscount(String label, double basePrice, int petsCount, String memberCode, double expected) {
        double actual = assertDoesNotThrow(() -> spaBillService.calculateBill(basePrice, petsCount, memberCode));

        assertEquals(expected, actual, 0.001);
    }
}
