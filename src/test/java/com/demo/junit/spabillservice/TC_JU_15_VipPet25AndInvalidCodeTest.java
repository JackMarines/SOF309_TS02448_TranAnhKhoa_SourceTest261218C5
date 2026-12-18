package com.demo.junit.spabillservice;

import com.demo.service.SpaBillService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TC_JU_15 - Mã VIPPET25 (giảm 25%, trần 600.000, không có ngưỡng tối thiểu) và mã không hợp lệ (BR-SPA-03). Loại: Positive + Negative. */
@DisplayName("TC_JU_15 - SpaBillService.calculateBill: mã VIPPET25 và mã sai")
class TC_JU_15_VipPet25AndInvalidCodeTest {

    private SpaBillService spaBillService;

    @BeforeEach
    void setUp() {
        spaBillService = new SpaBillService();
    }

    static Stream<Arguments> vipCases() {
        return Stream.of(
                Arguments.of("(a) 100.000 x 1 -> giảm 25.000", 100_000.0, 1, "VIPPET25", 75_000.0),
                Arguments.of("(b) không có giá trị tối thiểu: 1.000 vẫn được giảm", 1_000.0, 1, "VIPPET25", 750.0),
                Arguments.of("(c) giảm đúng bằng trần 600.000", 2_400_000.0, 1, "VIPPET25", 1_800_000.0),
                Arguments.of("(d) giảm vượt trần -> chỉ giảm 600.000", 3_000_000.0, 1, "VIPPET25", 2_400_000.0),
                Arguments.of("(e) 300.000 x 4: afterGroup 1.080.000 -> giảm 270.000", 300_000.0, 4, "VIPPET25", 810_000.0),
                Arguments.of("(f) mã viết thường + khoảng trắng được chuẩn hóa", 400_000.0, 1, " vippet25 ", 300_000.0),
                Arguments.of("(g) làm tròn: 333.333 x 1 -> 249.999,75 -> 250.000", 333_333.0, 1, "VIPPET25", 250_000.0)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("vipCases")
    @DisplayName("VIPPET25 giảm 25% có trần 600.000")
    void vipPet25(String label, double basePrice, int petsCount, String memberCode, double expected) {
        double actual = assertDoesNotThrow(() -> spaBillService.calculateBill(basePrice, petsCount, memberCode));

        assertEquals(expected, actual, 0.001);
    }

    @ParameterizedTest(name = "(h) mã sai [{0}] -> IllegalArgumentException")
    @ValueSource(strings = {"VIP", "PAW20", "PAW 15", "VIPPET-25", "BHYT20"})
    void invalidMemberCode(String memberCode) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> spaBillService.calculateBill(500_000, 2, memberCode));

        assertTrue(ex.getMessage().contains("Mã thành viên không hợp lệ"), "Thông báo: " + ex.getMessage());
    }
}
