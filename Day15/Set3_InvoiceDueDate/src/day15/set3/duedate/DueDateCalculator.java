package day15.set3.duedate;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Set;

public final class DueDateCalculator {

    private DueDateCalculator() {
    }

    public static LocalDate dueDate(LocalDate invoiceDate) {
        return invoiceDate.plusDays(30);
    }

    public static long overdueDays(LocalDate invoiceDate, LocalDate today) {
        long days = ChronoUnit.DAYS.between(dueDate(invoiceDate), today);
        return Math.max(0, days);
    }

    public static Period age(LocalDate invoiceDate, LocalDate today) {
        return Period.between(invoiceDate, today);
    }

    public static LocalDate nextWorkingDay(LocalDate date, Set<LocalDate> holidays) {
        LocalDate next = date.plusDays(1);
        while (isWeekend(next) || holidays.contains(next)) {
            next = next.plusDays(1);
        }
        return next;
    }

    public static ZonedDateTime convert(Instant instant, String zone) {
        return instant.atZone(ZoneId.of(zone));
    }

    private static boolean isWeekend(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        return day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
    }
}
