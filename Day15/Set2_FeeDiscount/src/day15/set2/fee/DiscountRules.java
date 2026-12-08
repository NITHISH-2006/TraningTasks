package day15.set2.fee;

public final class DiscountRules {

    private DiscountRules() {
    }

    public static final DiscountRule EARLY_BIRD =
            (amount, account) -> account.earlyBird() ? amount * 0.95 : amount;

    public static final DiscountRule SIBLING =
            (amount, account) -> amount * (1 - 0.05 * account.siblingCount());

    public static final DiscountRule SCHOLARSHIP =
            (amount, account) -> amount * (1 - account.scholarshipPct() / 100.0);

    public static final DiscountRule STANDARD =
            EARLY_BIRD.andThen(SIBLING).andThen(SCHOLARSHIP);
}
