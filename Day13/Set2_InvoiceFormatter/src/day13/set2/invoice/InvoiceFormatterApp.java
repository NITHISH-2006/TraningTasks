package day13.set2.invoice;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class InvoiceFormatterApp {

    private static final int LINE_COUNT = 1000;

    public static void main(String[] args) {
        List<InvoiceLine> bulk = new ArrayList<>();
        for (int i = 1; i <= LINE_COUNT; i++) {
            bulk.add(new InvoiceLine("Item " + i, 1 + (i % 5), 10.0 + (i % 90)));
        }

        System.out.println("DAY 13 SET 2 - INVOICE TEXT FORMATTER");
        System.out.println();

        concatenate(bulk);
        buildWithStringBuilder(bulk);
        buildWithStringBuffer(bulk);

        String concat = null;
        long concatNanos = Long.MAX_VALUE;
        String builder = null;
        long builderNanos = Long.MAX_VALUE;
        String buffer = null;
        long bufferNanos = Long.MAX_VALUE;
        for (int run = 0; run < 3; run++) {
            long start = System.nanoTime();
            concat = concatenate(bulk);
            concatNanos = Math.min(concatNanos, System.nanoTime() - start);

            start = System.nanoTime();
            builder = buildWithStringBuilder(bulk);
            builderNanos = Math.min(builderNanos, System.nanoTime() - start);

            start = System.nanoTime();
            buffer = buildWithStringBuffer(bulk);
            bufferNanos = Math.min(bufferNanos, System.nanoTime() - start);
        }

        System.out.println("Building " + LINE_COUNT + " line items:");
        System.out.printf(Locale.US, "%-14s %14s %10s%n", "APPROACH", "TIME (ms)", "LENGTH");
        System.out.printf(Locale.US, "%-14s %14.3f %10d%n", "concatenation", concatNanos / 1_000_000.0, concat.length());
        System.out.printf(Locale.US, "%-14s %14.3f %10d%n", "StringBuilder", builderNanos / 1_000_000.0, builder.length());
        System.out.printf(Locale.US, "%-14s %14.3f %10d%n", "StringBuffer", bufferNanos / 1_000_000.0, buffer.length());

        System.out.println();
        Invoice retail = new RetailInvoice("Asha Menon", List.of(
                new InvoiceLine("Mechanical Keyboard", 1, 2499.00),
                new InvoiceLine("USB-C Cable", 3, 349.50),
                new InvoiceLine("Mouse Pad", 2, 199.00)));
        Invoice corporate = new CorporateInvoice("Acme Pvt Ltd", List.of(
                new InvoiceLine("Laptop Stand", 10, 1299.00),
                new InvoiceLine("Monitor 27in", 5, 15999.00)), "PO-7788");

        System.out.println();
        System.out.println("Aligned columns via String.format:");
        System.out.print(retail.formatAligned());

        String template = """
                ============================================
                 TAX INVOICE - %s
                 Customer : %s
                 PO Ref   : %s
                 Items    : %d
                 TOTAL    : %s
                ============================================
                """.formatted(corporate.kind(), corporate.customer(),
                ((CorporateInvoice) corporate).purchaseOrder(),
                corporate.lines().size(), CurrencyFormatter.rupees(corporate.total()));
        System.out.println();
        System.out.println("Text block template:");
        System.out.print(template);

        System.out.println();
        System.out.println("toString() is what logging frameworks call by default:");
        System.out.println("  log.info(\"... {}\", invoice) -> " + retail);
        System.out.println("  log.info(\"... {}\", invoice) -> " + corporate);
        for (InvoiceLine line : retail.lines()) {
            System.out.println("  line -> " + line);
        }

        System.out.println();
        System.out.println("instanceof pattern matching picks the format:");
        for (Invoice invoice : new Invoice[]{retail, corporate}) {
            if (invoice instanceof CorporateInvoice corp) {
                System.out.printf(Locale.US, "  CORPORATE format: %s | PO %s | %s%n",
                        corp.customer(), corp.purchaseOrder(), CurrencyFormatter.rupees(corp.total()));
            } else if (invoice instanceof RetailInvoice shop) {
                System.out.printf(Locale.US, "  RETAIL format: %s | %d items | %s%n",
                        shop.customer(), shop.lines().size(), CurrencyFormatter.rupees(shop.total()));
            }
        }

        System.out.println();
        System.out.println("static and final usage:");
        System.out.println("  static counter -> invoice numbers " + retail.number() + " and " + corporate.number());
        System.out.println("  static initialiser block primed the counter once at class load.");
        System.out.println("  final TAX_RATE = " + Invoice.TAX_RATE + " cannot be reassigned.");
        System.out.println("  final method Invoice.number() cannot be overridden by a subclass.");
        System.out.println("  final class CurrencyFormatter cannot be extended.");
    }

    private static String concatenate(List<InvoiceLine> lines) {
        String result = "";
        for (InvoiceLine line : lines) {
            result += line.description() + " x" + line.quantity() + " = " + line.lineTotal() + "\n";
        }
        return result;
    }

    private static String buildWithStringBuilder(List<InvoiceLine> lines) {
        var builder = new StringBuilder();
        for (InvoiceLine line : lines) {
            builder.append(line.description()).append(" x").append(line.quantity())
                    .append(" = ").append(line.lineTotal()).append('\n');
        }
        return builder.toString();
    }

    private static String buildWithStringBuffer(List<InvoiceLine> lines) {
        var buffer = new StringBuffer();
        for (InvoiceLine line : lines) {
            buffer.append(line.description()).append(" x").append(line.quantity())
                    .append(" = ").append(line.lineTotal()).append('\n');
        }
        return buffer.toString();
    }
}
