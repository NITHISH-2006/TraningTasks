package day18.set3.discount;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Day 18 Set 3 - Discount service")
@Tag("regression")
class DiscountServiceTest {

    private final DiscountService service = new DiscountService();

    @Test
    @DisplayName("DEFECT #142: coupon + loyalty must not double-count the loyalty discount")
    @Tag("smoke")
    void couponAndLoyaltyDoNotDoubleCount() {
        BigDecimal actual = service.finalPrice(new BigDecimal("1000.00"), true, true);
        assertEquals(new BigDecimal("850.00"), actual,
                "10% coupon + 5% loyalty = 15% off, so 1000.00 must become 850.00 but was " + actual);
    }

    @ParameterizedTest(name = "coupon={0} loyalty={1} extra={2}% -> {3}")
    @CsvSource({
            "true,  true,  0,  850.00",
            "true,  false, 0,  900.00",
            "false, true,  0,  950.00",
            "false, false, 0, 1000.00",
            "true,  true,  4,  810.00",
            "true,  true,  5,  800.00",
            "true,  true, 10,  800.00"
    })
    @DisplayName("discount combination matrix and cap boundary")
    void priceMatrix(boolean coupon, boolean loyalty, String extra, String expected) {
        BigDecimal actual = service.finalPrice(new BigDecimal("1000.00"), coupon, loyalty, new BigDecimal(extra));
        assertEquals(new BigDecimal(expected), actual);
    }

    @Test
    @DisplayName("invalid price and extra percent are rejected")
    void rejectsInvalidInputs() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.finalPrice(null, true, true)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.finalPrice(new BigDecimal("0.00"), true, true)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.finalPrice(new BigDecimal("-5.00"), true, true)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.finalPrice(new BigDecimal("100.00"), true, true, null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.finalPrice(new BigDecimal("100.00"), true, true, new BigDecimal("-1"))),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.finalPrice(new BigDecimal("100.00"), true, true, new BigDecimal("101"))));
    }
}
