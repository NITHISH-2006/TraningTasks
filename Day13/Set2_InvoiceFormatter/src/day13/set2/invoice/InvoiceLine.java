package day13.set2.invoice;

import java.util.Locale;

public record InvoiceLine(String description, int quantity, double unitPrice) {

    public double lineTotal() {
        return quantity * unitPrice;
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s x%d @ Rs.%.2f = Rs.%.2f",
                description, quantity, unitPrice, lineTotal());
    }
}
