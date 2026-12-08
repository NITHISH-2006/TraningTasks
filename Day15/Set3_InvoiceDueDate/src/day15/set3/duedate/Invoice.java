package day15.set3.duedate;

import java.time.LocalDate;

public record Invoice(String id, String customer, LocalDate invoiceDate, double amount) {

    public LocalDate dueDate() {
        return invoiceDate.plusDays(30);
    }
}
