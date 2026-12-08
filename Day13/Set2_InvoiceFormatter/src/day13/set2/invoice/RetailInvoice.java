package day13.set2.invoice;

import java.util.List;

public class RetailInvoice extends Invoice {

    public RetailInvoice(String customer, List<InvoiceLine> lines) {
        super(customer, lines);
    }

    @Override
    public String kind() {
        return "RETAIL";
    }
}
