package day15.set2.fee;

/**
 * The original procedural version (before refactoring). Returns null for an
 * invalid account, which forces every caller to null-check.
 */
public class LegacyFeeCalculator {

    public Double netFee(FeeAccount account) {
        if (account.baseFee() < 0) {
            return null;
        }
        double fee = account.baseFee();
        if (account.earlyBird()) {
            fee -= fee * 0.05;
        }
        if (account.siblingCount() > 0) {
            fee -= fee * 0.05 * account.siblingCount();
        }
        if (account.scholarshipPct() > 0) {
            fee -= fee * account.scholarshipPct() / 100.0;
        }
        return fee;
    }
}
