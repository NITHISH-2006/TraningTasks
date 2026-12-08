package day13.set2.invoice;

import java.util.Locale;

/**
 * final class: it cannot be subclassed (a small, complete utility).
 */
public final class CurrencyFormatter {

    private CurrencyFormatter() {
    }

    public static String rupees(double amount) {
        return String.format(Locale.US, "Rs.%,.2f", amount);
    }
}
