package day18.set3.discount;

import java.math.BigDecimal;

final class RateTable implements AutoCloseable {

    private RateTable() {
    }

    static RateTable load() {
        System.out.println("[BeforeAll] loading expensive rate table once ...");
        try {
            Thread.sleep(50);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
        return new RateTable();
    }

    BigDecimal surchargePct() {
        return new BigDecimal("0.00");
    }

    @Override
    public void close() {
        System.out.println("[AfterAll] releasing rate table once ...");
    }
}
