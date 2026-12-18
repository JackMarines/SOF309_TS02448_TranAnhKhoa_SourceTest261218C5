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
 * TC_JU_14 - [BVA] Mã PAW15: chỉ áp dụng khi afterGroup >= 600.000, giảm 15% trên afterGroup, trần 300.000 (BR-SPA-03).
 * Loại: Positive.
 *
 * Expected suy ra từ BUSINESS_RULES.md. Các dòng (c), (d), (e) có subtotal >= 600.000 nhưng afterGroup < 600.000,
 * nên sẽ FAIL nếu SpaBillService so ngưỡng trên subtotal (BUG-01).
 */
@DisplayName("TC_JU_14 - SpaBillService.calculateBill: mã PAW15")
class TC_JU_14_Paw15Test {

    private SpaBillService spaBillService;

    @BeforeEach
    void setUp() {
        spaBillService = new SpaBillService();
    }

    static Stream<Arguments> cases() {
        return Stream.of(
                Arguments.of("(a) afterGroup = 600.000 (đúng ngưỡng) -> giảm 90.000", 600_000.0, 1, "PAW15", 510_000.0),
                Arguments.of("(b) afterGroup = 599.999 (dưới ngưỡng) -> không giảm", 599_999.0, 1, "PAW15", 599_999.0),
                Arguments.of("(c) 300.000 x 2: subtotal 600.000 nhưng afterGroup 540.000 < ngưỡng -> không giảm", 300_000.0, 2, "PAW15", 540_000.0),
                Arguments.of("(d) 220.000 x 3: subtotal 660.000 nhưng afterGroup 594.000 < ngưỡng -> không giảm", 220_000.0, 3, "PAW15", 594_000.0),
                Arguments.of("(e) 130.000 x 5: subtotal 650.000 nhưng afterGroup 552.500 < ngưỡng -> không giảm", 130_000.0, 5, "PAW15", 552_500.0),
                Arguments.of("(f) 250.000 x 3: afterGroup 675.000 >= ngưỡng -> giảm 101.250", 250_000.0, 3, "PAW15", 573_750.0),
                Arguments.of("(g) 160.000 x 5: afterGroup 680.000 >= ngưỡng -> giảm 102.000", 160_000.0, 5, "PAW15", 578_000.0),
                Arguments.of("(h) giảm đúng bằng trần 300.000", 2_000_000.0, 1, "PAW15", 1_700_000.0),
                Arguments.of("(i) giảm vượt trần -> chỉ giảm 300.000", 2_500_000.0, 1, "PAW15", 2_200_000.0),
                Arguments.of("(j) mã viết thường + khoảng trắng được chuẩn hóa", 1_000_000.0, 1, " paw15 ", 850_000.0),
                Arguments.of("(k) 20 bé x 200.000: afterGroup 3.400.000, giảm bị chặn ở trần", 200_000.0, 20, "PAW15", 3_100_000.0)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("cases")
    @DisplayName("PAW15 áp dụng đúng ngưỡng (afterGroup) và trần giảm")
    void paw15(String label, double basePrice, int petsCount, String memberCode, double expected) {
        double actual = assertDoesNotThrow(() -> spaBillService.calculateBill(basePrice, petsCount, memberCode));

        assertEquals(expected, actual, 0.001);
    }
}
