package day15.set2.fee;

@FunctionalInterface
public interface DiscountRule {

    double apply(double amount, FeeAccount account);

    default String describe() {
        return "standard discount";
    }

    default DiscountRule andThen(DiscountRule next) {
        return (amount, account) -> next.apply(apply(amount, account), account);
    }
}
