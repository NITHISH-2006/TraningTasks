package day18.set3.discount;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DisplayName("Day 18 Set 3 - lifecycle of an expensive resource")
class DiscountServiceLifecycleTest {

    private static RateTable rateTable;

    @BeforeAll
    static void loadOnce() {
        rateTable = RateTable.load();
    }

    @AfterAll
    static void releaseOnce() {
        rateTable.close();
        rateTable = null;
    }

    @Test
    @DisplayName("the rate table is shared across test methods")
    void rateTableIsAvailable() {
        assertNotNull(rateTable);
        assertEquals(new BigDecimal("0.00"), rateTable.surchargePct());
    }

    @Test
    @DisplayName("no surcharge means a plain order keeps its price")
    void plainOrderKeepsPrice() {
        assertEquals(new BigDecimal("100.00"),
                new DiscountService().finalPrice(new BigDecimal("100.00"), false, false));
    }
}
