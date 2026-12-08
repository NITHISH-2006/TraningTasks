package day14.set2.inventory;

import java.util.Objects;

public class Supplier implements Identifiable {

    private final String supplierId;
    private final String name;
    private final double rating;

    public Supplier(String supplierId, String name, double rating) {
        this.supplierId = supplierId;
        this.name = name;
        this.rating = rating;
    }

    @Override
    public String id() {
        return supplierId;
    }

    public String name() {
        return name;
    }

    public double rating() {
        return rating;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Supplier supplier && supplierId.equals(supplier.supplierId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(supplierId);
    }

    @Override
    public String toString() {
        return supplierId + " " + name + " (rating " + rating + ")";
    }
}
