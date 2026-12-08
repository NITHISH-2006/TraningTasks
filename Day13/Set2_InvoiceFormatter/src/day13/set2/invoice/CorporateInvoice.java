package day13.set2.invoice;

import java.util.List;

public class CorporateInvoice extends Invoice {

    private final String purchaseOrder;

    public CorporateInvoice(String customer, List<InvoiceLine> lines, String purchaseOrder) {
        super(customer, lines);
        this.purchaseOrder = purchaseOrder;
    }

    public String purchaseOrder() {
        return purchaseOrder;
    }

    @Override
    public String kind() {
        return "CORPORATE";
    }
}
