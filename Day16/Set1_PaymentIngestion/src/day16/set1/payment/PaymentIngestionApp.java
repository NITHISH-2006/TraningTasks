package day16.set1.payment;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class PaymentIngestionApp {

    private static final String[] MODES = {"UPI", "CARD", "NETBANKING", "COD", "WALLET"};

    public static void main(String[] args) throws IOException {
        Path base = args.length > 0 ? Path.of(args[0]) : Path.of(".");
        Path dataDir = base.resolve("data");
        Path outputDir = base.resolve("output");
        Files.createDirectories(dataDir);
        Files.createDirectories(outputDir);

        Path csv = dataDir.resolve("settlements.csv");
        Path auditPath = outputDir.resolve("audit.log");
        Path summaryPath = outputDir.resolve("error_summary.txt");

        int rows = generateCsv(csv, 200);

        System.out.println("DAY 16 SET 1 - PAYMENT FILE INGESTION");
        System.out.println("Generated " + rows + " rows -> " + base.relativize(csv));
        System.out.println();

        List<PaymentRecord> valid = new ArrayList<>();
        List<Failure> failures = new ArrayList<>();

        System.out.println("Reading with try-with-resources (closing order shown at the end):");
        try (LineSource source = new LineSource(csv);
             AuditWriter audit = new AuditWriter(auditPath)) {
            for (String line : source.readAll()) {
                String ref = extractRef(line);
                try {
                    valid.add(parseRow(line));
                } catch (InvalidAmountException ex) {
                    String type = ex.getCause() instanceof NumberFormatException
                            ? "NON_NUMERIC" : "NEGATIVE_AMOUNT";
                    Failure failure = new Failure(ref, type, ex.getMessage());
                    failures.add(failure);
                    audit.log(failure.toString());
                } catch (ValidationException ex) {
                    Failure failure = new Failure(ref, "MALFORMED_ROW", ex.getMessage());
                    failures.add(failure);
                    audit.log(failure.toString());
                } catch (PaymentException ex) {
                    failures.add(new Failure(ref, "PAYMENT", ex.getMessage()));
                }
            }
        }

        System.out.println();
        System.out.println("Rows read=" + (valid.size() + failures.size())
                + ", valid=" + valid.size() + ", failed=" + failures.size());

        Map<String, Long> failuresByType = failures.stream()
                .collect(Collectors.groupingBy(Failure::errorType, Collectors.counting()));
        Map<String, Double> amountByMode = valid.stream()
                .collect(Collectors.groupingBy(PaymentRecord::mode, Collectors.summingDouble(PaymentRecord::amount)));

        System.out.println();
        System.out.println("Failures per error type (groupingBy + counting):");
        failuresByType.forEach((type, count) ->
                System.out.printf(Locale.US, "  %-15s %d%n", type, count));

        System.out.println();
        System.out.println("Valid amount per payment mode (groupingBy + summingDouble):");
        Map<String, Double> ordered = new LinkedHashMap<>(amountByMode);
        double grandTotal = 0;
        for (Map.Entry<String, Double> entry : ordered.entrySet()) {
            System.out.printf(Locale.US, "  %-11s %12.2f%n", entry.getKey(), entry.getValue());
            grandTotal += entry.getValue();
        }
        System.out.printf(Locale.US, "  %-11s %12.2f%n", "TOTAL", grandTotal);

        System.out.println();
        System.out.println("Exception hierarchy and catch order:");
        System.out.println("  PaymentException <- ValidationException <- InvalidAmountException");
        System.out.println("  PaymentException <- ReconciliationException");
        try {
            reconcile(grandTotal, grandTotal, "settlement total");
            System.out.println("  settlement total reconciled (no mismatch)");
        } catch (ReconciliationException ex) {
            System.out.println("  unexpected: " + ex.getMessage());
        }
        try {
            reconcile(grandTotal, grandTotal + 0.01, "forced mismatch");
        } catch (ReconciliationException ex) {
            System.out.println("  ReconciliationException caught: " + ex.getMessage());
        }

        System.out.println();
        System.out.println("Two anti-patterns removed from the supplied snippet:");
        System.out.println("  swallowed + broad catch returned -> " + antiPatternSwallow("not-a-number"));
        try {
            fixedParse("not-a-number");
        } catch (InvalidAmountException ex) {
            System.out.println("  fixed version wraps the cause -> " + ex.getMessage()
                    + " (cause=" + ex.getCause().getClass().getSimpleName() + ")");
        }

        writeSummary(summaryPath, valid, failures, failuresByType, grandTotal);
        System.out.println();
        System.out.println("Wrote error summary -> " + base.relativize(summaryPath));
        System.out.println("Wrote audit log     -> " + base.relativize(auditPath));
        System.out.println("Closing order proves try-with-resources closes in reverse declaration order.");
    }

    private static PaymentRecord parseRow(String raw) throws PaymentException {
        String[] parts = raw.split(",", -1);
        if (parts.length != 3) {
            throw new ValidationException("expected 3 fields, found " + parts.length);
        }
        String ref = parts[0].strip();
        String mode = parts[1].strip();
        double amount;
        try {
            amount = Double.parseDouble(parts[2].strip());
        } catch (NumberFormatException ex) {
            throw new InvalidAmountException("amount not numeric: '" + parts[2] + "'", ex);
        }
        if (amount < 0) {
            throw new InvalidAmountException("amount is negative: " + amount,
                    new IllegalArgumentException("negative amount"));
        }
        return new PaymentRecord(ref, mode, amount);
    }

    private static void reconcile(double expected, double actual, String label) throws ReconciliationException {
        if (Math.abs(expected - actual) > 0.001) {
            throw new ReconciliationException(label + " mismatch: expected " + expected + " but was " + actual);
        }
    }

    private static double antiPatternSwallow(String text) {
        try {
            return Double.parseDouble(text);
        } catch (Exception ex) {
            return 0.0;
        }
    }

    private static double fixedParse(String text) throws InvalidAmountException {
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException ex) {
            throw new InvalidAmountException("amount not numeric: '" + text + "'", ex);
        }
    }

    private static String extractRef(String line) {
        int comma = line.indexOf(',');
        return comma > 0 ? line.substring(0, comma) : "UNKNOWN";
    }

    private static int generateCsv(Path csv, int count) throws IOException {
        List<String> lines = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            String ref = String.format("PAY-%04d", i);
            String mode = MODES[i % MODES.length];
            String amount;
            if (i % 37 == 0) {
                amount = "abc";
            } else if (i % 41 == 0) {
                amount = "-250.00";
            } else {
                amount = String.format(Locale.US, "%.2f", 100 + i * 7.5);
            }
            if (i % 53 == 0) {
                lines.add(ref + "," + mode);
            } else {
                lines.add(ref + "," + mode + "," + amount);
            }
        }
        Files.write(csv, lines);
        return lines.size();
    }

    private static void writeSummary(Path path, List<PaymentRecord> valid, List<Failure> failures,
                                     Map<String, Long> failuresByType, double grandTotal) throws IOException {
        StringBuilder out = new StringBuilder();
        out.append("DAY 16 SET 1 - ERROR SUMMARY\n");
        out.append("valid rows=").append(valid.size())
                .append(", failed rows=").append(failures.size()).append('\n');
        out.append("total settled amount=").append(String.format(Locale.US, "%.2f", grandTotal)).append("\n\n");
        out.append("Failures per error type:\n");
        failuresByType.forEach((type, count) -> out.append("  ").append(type).append(" = ").append(count).append('\n'));
        out.append("\nFailure detail:\n");
        for (Failure failure : failures) {
            out.append("  ").append(failure).append('\n');
        }
        Files.writeString(path, out.toString());
    }
}
