package day14.set2.inventory;

public record StockMovement(String sku, int delta, String reason) {

    @Override
    public String toString() {
        return String.format("%-8s %+5d  %s", sku, delta, reason);
    }
}
