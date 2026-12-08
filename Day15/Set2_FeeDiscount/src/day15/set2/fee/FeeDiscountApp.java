package day15.set2.fee;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class FeeDiscountApp {

    public static void main(String[] args) {
        List<FeeAccount> accounts = List.of(
                new FeeAccount("Asha", 50000, 0, 0, false),
                new FeeAccount("Rahul", 50000, 1, 0, true),
                new FeeAccount("Neha", 60000, 2, 10, false),
                new FeeAccount("Vikram", -1000, 0, 0, true));

        System.out.println("DAY 15 SET 2 - FEE AND DISCOUNT ENGINE");
        System.out.println();

        System.out.println("Custom @FunctionalInterface DiscountRule (default describe + andThen):");
        System.out.println("  EARLY_BIRD  -> " + DiscountRules.EARLY_BIRD.describe());
        System.out.println("  SIBLING     -> " + DiscountRules.SIBLING.describe());
        System.out.println("  SCHOLARSHIP -> " + DiscountRules.SCHOLARSHIP.describe());
        for (FeeAccount account : accounts) {
            System.out.printf(Locale.US, "  %-7s earlyBird=%.2f sibling=%.2f scholarship=%.2f%n",
                    account.student(),
                    DiscountRules.EARLY_BIRD.apply(account.baseFee(), account),
                    DiscountRules.SIBLING.apply(account.baseFee(), account),
                    DiscountRules.SCHOLARSHIP.apply(account.baseFee(), account));
        }

        System.out.println();
        System.out.println("Refactor: procedural legacy vs lambda + Optional calculator");
        LegacyFeeCalculator legacy = new LegacyFeeCalculator();
        FeeCalculator refactored = new FeeCalculator(DiscountRules.STANDARD);
        System.out.printf(Locale.US, "  %-7s %12s %12s %-8s%n", "STUDENT", "LEGACY", "REFACTOR", "MATCH");
        for (FeeAccount account : accounts) {
            Double legacyFee = legacy.netFee(account);
            Optional<Double> newFee = refactored.netFee(account);
            String match = String.valueOf(java.util.Objects.equals(
                    legacyFee, newFee.orElse(null)));
            System.out.printf(Locale.US, "  %-7s %12s %12s %-8s%n",
                    account.student(),
                    legacyFee == null ? "null" : String.format(Locale.US, "%.2f", legacyFee),
                    newFee.map(v -> String.format(Locale.US, "%.2f", v)).orElse("empty"),
                    match);
        }
        double fallback = refactored.netFeeOrDefault(accounts.get(3), 0.0);
        System.out.println("  invalid account via orElse(fallback) = " + fallback);

        System.out.println();
        System.out.println("Function.andThen vs compose - order of application (base 10000):");
        Function<Double, Double> percentOff = amount -> amount * 0.90;
        Function<Double, Double> flatOff = amount -> amount - 500;
        System.out.printf(Locale.US, "  percent.andThen(flat) = %.2f  (10%% off, then 500 off)%n",
                percentOff.andThen(flatOff).apply(10000.0));
        System.out.printf(Locale.US, "  percent.compose(flat) = %.2f  (500 off, then 10%% off)%n",
                percentOff.compose(flatOff).apply(10000.0));

        System.out.println();
        System.out.println("All four method-reference kinds:");
        Function<String, Integer> parse = Integer::parseInt;
        Consumer<String> printer = System.out::println;
        Function<String, String> upper = String::toUpperCase;
        Supplier<List<String>> listFactory = ArrayList::new;
        System.out.println("  static        Integer::parseInt -> " + parse.apply("42"));
        System.out.print("  bound instance System.out::println -> ");
        printer.accept("printed via bound reference");
        System.out.println("  unbound instance String::toUpperCase -> " + upper.apply("asha"));
        System.out.println("  constructor   ArrayList::new -> empty list size " + listFactory.get().size());

        System.out.println();
        System.out.println("Optional misuse and the fix:");
        System.out.println("  misuse: Optional as a field / parameter, or isPresent() then get()");
        Optional<String> maybeCoupon = Optional.of("EARLYBIRD");
        String oldStyle = maybeCoupon.isPresent() ? maybeCoupon.get() : "NONE";
        String fixed = maybeCoupon.orElse("NONE");
        System.out.println("    isPresent+get -> " + oldStyle + " ; orElse -> " + fixed);
        System.out.println("    correct: return Optional from finders, keep fields/params as plain types,");
        System.out.println("    and consume with map/orElse/orElseThrow instead of get().");
    }
}
