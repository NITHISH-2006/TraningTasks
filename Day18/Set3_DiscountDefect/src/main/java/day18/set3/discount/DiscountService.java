package day18.set3.discount;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class DiscountService {

    private static final BigDecimal COUPON_PCT = new BigDecimal("10");
    private static final BigDecimal LOYALTY_PCT = new BigDecimal("5");
    private static final BigDecimal MAX_DISCOUNT_PCT = new BigDecimal("20");
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    public BigDecimal finalPrice(BigDecimal price, boolean coupon, boolean loyalty) {
        return finalPrice(price, coupon, loyalty, BigDecimal.ZERO);
    }

    public BigDecimal finalPrice(BigDecimal price, boolean coupon, boolean loyalty, BigDecimal extraPct) {
        requirePositivePrice(price);
        requireValidExtra(extraPct);

        BigDecimal total = BigDecimal.ZERO;
        if (coupon) {
            total = total.add(COUPON_PCT);
        }
        if (loyalty) {
            total = total.add(LOYALTY_PCT);
        }
        total = total.add(extraPct);
        if (total.compareTo(MAX_DISCOUNT_PCT) > 0) {
            total = MAX_DISCOUNT_PCT;
        }

        BigDecimal factor = HUNDRED.subtract(total).divide(HUNDRED);
        return price.multiply(factor).setScale(2, RoundingMode.HALF_UP);
    }

    private void requirePositivePrice(BigDecimal price) {
        if (price == null || price.signum() <= 0) {
            throw new IllegalArgumentException("price must be positive");
        }
    }

    private void requireValidExtra(BigDecimal extraPct) {
        if (extraPct == null || extraPct.signum() < 0 || extraPct.compareTo(HUNDRED) > 0) {
            throw new IllegalArgumentException("extra percent must be between 0 and 100");
        }
    }
}
