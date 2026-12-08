package day13.set2.invoice;

import java.util.List;
import java.util.Locale;

public abstract class Invoice {

    private static int counter;

    static {
        counter = 1000;
        System.out.println("[static initialiser] Invoice number counter primed at " + counter);
    }

    public static final double TAX_RATE = 0.18;

    private final int number;
    private final String customer;
    private final List<InvoiceLine> lines;

    protected Invoice(String customer, List<InvoiceLine> lines) {
        this.number = counter++;
        this.customer = customer;
        this.lines = List.copyOf(lines);
    }

    public final int number() {
        return number;
    }

    public final String customer() {
        return customer;
    }

    public final List<InvoiceLine> lines() {
        return lines;
    }

    public double subtotal() {
        return lines.stream().mapToDouble(InvoiceLine::lineTotal).sum();
    }

    public double tax() {
        return subtotal() * TAX_RATE;
    }

    public double total() {
        return subtotal() + tax();
    }

    public abstract String kind();

    public String formatAligned() {
        var out = new StringBuilder();
        out.append(String.format(Locale.US, "%-26s %4s %12s %12s%n",
                "DESCRIPTION", "QTY", "UNIT", "LINE"));
        out.append("-".repeat(58)).append(System.lineSeparator());
        for (InvoiceLine line : lines) {
            out.append(String.format(Locale.US, "%-26s %4d %12.2f %12.2f%n",
                    line.description(), line.quantity(), line.unitPrice(), line.lineTotal()));
        }
        out.append("-".repeat(58)).append(System.lineSeparator());
        out.append(String.format(Locale.US, "%-44s %13.2f%n", "Subtotal", subtotal()));
        out.append(String.format(Locale.US, "%-44s %13.2f%n", "Tax @ 18%", tax()));
        out.append(String.format(Locale.US, "%-44s %13.2f%n", "TOTAL (Rs.)", total()));
        return out.toString();
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "Invoice#%d[%s] customer=%s lines=%d total=Rs.%.2f",
                number, kind(), customer, lines.size(), total());
    }
}
