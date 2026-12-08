package day15.set2.fee;

import java.util.Optional;

/**
 * Refactored version: rules are composed with the functional interface and the
 * nullable return is replaced by Optional. For valid accounts the result is
 * identical to LegacyFeeCalculator.
 */
public class FeeCalculator {

    private final DiscountRule rule;

    public FeeCalculator(DiscountRule rule) {
        this.rule = rule;
    }

    public Optional<Double> netFee(FeeAccount account) {
        if (account.baseFee() < 0) {
            return Optional.empty();
        }
        return Optional.of(rule.apply(account.baseFee(), account));
    }

    public double netFeeOrDefault(FeeAccount account, double fallback) {
        return netFee(account).orElse(fallback);
    }
}
