package day15.set3.duedate;

import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class DueDateApp {

    private static final LocalDate TODAY = LocalDate.of(2024, 4, 20);

    public static void main(String[] args) {
        List<Invoice> invoices = List.of(
                new Invoice("INV-1001", "Asha", LocalDate.of(2024, 2, 10), 25000),
                new Invoice("INV-1002", "Rahul", LocalDate.of(2024, 3, 1), 18000),
                new Invoice("INV-1003", "Neha", LocalDate.of(2024, 3, 20), 9500),
                new Invoice("INV-1004", "Vikram", LocalDate.of(2024, 3, 21), 42000),
                new Invoice("INV-1005", "Sara", LocalDate.of(2024, 3, 25), 15500),
                new Invoice("INV-1006", "Imran", LocalDate.of(2024, 4, 1), 7700));

        System.out.println("DAY 15 SET 3 - INVOICE DUE-DATE CALCULATOR");
        System.out.println("Business 'today' = " + TODAY);
        System.out.println();

        System.out.println("Due date (invoice date + 30 days) and overdue days:");
        System.out.printf(Locale.US, "%-9s %-7s %-12s %-12s %10s %8s %-10s%n",
                "INVOICE", "CUSTOMER", "INVOICE DT", "DUE DT", "AMOUNT", "OVERDUE", "AGE");
        System.out.println("-".repeat(80));
        for (Invoice invoice : invoices) {
            Period age = DueDateCalculator.age(invoice.invoiceDate(), TODAY);
            long overdue = DueDateCalculator.overdueDays(invoice.invoiceDate(), TODAY);
            System.out.printf(Locale.US, "%-9s %-7s %-12s %-12s %10.2f %8d %dm %dd%n",
                    invoice.id(), invoice.customer(), invoice.invoiceDate(), invoice.dueDate(),
                    invoice.amount(), overdue, age.getMonths(), age.getDays());
        }

        System.out.println();
        System.out.println("Next working day (skips weekends and holidays):");
        Set<LocalDate> holidays = Set.of(
                LocalDate.of(2024, 3, 26),
                LocalDate.of(2024, 4, 1));
        printNextWorkingDay(LocalDate.of(2024, 3, 22), holidays);
        printNextWorkingDay(LocalDate.of(2024, 3, 23), holidays);
        printNextWorkingDay(LocalDate.of(2024, 3, 25), holidays);
        printNextWorkingDay(LocalDate.of(2024, 3, 29), holidays);
        printNextWorkingDay(LocalDate.of(2024, 3, 31), holidays);

        System.out.println();
        System.out.println("Time zones for Instant 2024-03-15T12:00:00Z:");
        Instant instant = Instant.parse("2024-03-15T12:00:00Z");
        for (String zone : List.of("UTC", "Asia/Kolkata", "America/New_York")) {
            ZonedDateTime zoned = DueDateCalculator.convert(instant, zone);
            System.out.printf(Locale.US, "  %-18s %s (%s)%n",
                    zone, zoned.toLocalDateTime(), zoned.getOffset());
        }
        System.out.println("  Instant is a UTC point on the timeline (no zone);");
        System.out.println("  LocalDateTime has a date+time but no zone, so it is ambiguous across regions.");

        System.out.println();
        System.out.println("DateTimeFormatter with two patterns:");
        DateTimeFormatter ddMMyyyy = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        DateTimeFormatter pretty = DateTimeFormatter.ofPattern("dd MMM yyyy");
        LocalDate parsed = LocalDate.parse("31-12-2024", ddMMyyyy);
        System.out.println("  parse dd-MM-yyyy '31-12-2024' -> " + parsed + " formatted as -> " + parsed.format(pretty));
        try {
            LocalDate.parse("2024/13/40", ddMMyyyy);
        } catch (DateTimeParseException ex) {
            System.out.println("  bad input '2024/13/40' -> DateTimeParseException handled: " + ex.getParsedString());
        }

        System.out.println();
        System.out.println("Supplier / Consumer / BiPredicate + Comparator lambda:");
        Supplier<LocalDate> businessToday = () -> TODAY;
        Consumer<Invoice> printer = invoice -> System.out.printf(Locale.US,
                "  %-9s due %s amount %.2f%n", invoice.id(), invoice.dueDate(), invoice.amount());
        BiPredicate<Invoice, LocalDate> isOverdue =
                (invoice, day) -> invoice.dueDate().isBefore(day);

        List<Invoice> overdue = invoices.stream()
                .filter(invoice -> isOverdue.test(invoice, businessToday.get()))
                .sorted((left, right) -> left.dueDate().compareTo(right.dueDate()))
                .toList();
        System.out.println("  overdue invoices sorted by due date (oldest first):");
        overdue.forEach(printer);
        System.out.println("  overdue count = " + overdue.size());

        System.out.println();
        System.out.println("Boundary checks:");
        System.out.println("  due today    -> overdue "
                + DueDateCalculator.overdueDays(LocalDate.of(2024, 3, 21), TODAY) + " day(s)");
        System.out.println("  due yesterday-> overdue "
                + DueDateCalculator.overdueDays(LocalDate.of(2024, 3, 20), TODAY) + " day(s)");
        System.out.println("  month end    -> " + ChronoUnit.DAYS.between(
                LocalDate.of(2024, 2, 10), LocalDate.of(2024, 3, 11)) + " days between Feb 10 and Mar 11");
    }

    private static void printNextWorkingDay(LocalDate date, Set<LocalDate> holidays) {
        System.out.println("  from " + date + " (" + date.getDayOfWeek() + ") -> "
                + DueDateCalculator.nextWorkingDay(date, holidays));
    }
}
