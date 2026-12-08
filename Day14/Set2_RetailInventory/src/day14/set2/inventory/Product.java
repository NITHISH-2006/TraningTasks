package day14.set2.inventory;

import java.util.Objects;

public class Product implements Identifiable, Comparable<Product> {

    private final String sku;
    private final String name;
    private final Category category;
    private final double unitPrice;
    private int stock;

    public Product(String sku, String name, Category category, double unitPrice, int stock) {
        this.sku = sku;
        this.name = name;
        this.category = category;
        this.unitPrice = unitPrice;
        this.stock = stock;
    }

    @Override
    public String id() {
        return sku;
    }

    public String sku() {
        return sku;
    }

    public String name() {
        return name;
    }

    public Category category() {
        return category;
    }

    public double unitPrice() {
        return unitPrice;
    }

    public int stock() {
        return stock;
    }

    public void addStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
        stock += quantity;
    }

    public void removeStock(int quantity) {
        if (quantity <= 0 || quantity > stock) {
            throw new IllegalArgumentException("invalid quantity: " + quantity);
        }
        stock -= quantity;
    }

    @Override
    public int compareTo(Product other) {
        int byCategory = category.compareTo(other.category);
        if (byCategory != 0) {
            return byCategory;
        }
        return name.compareTo(other.name);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Product product && sku.equals(product.sku);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sku);
    }

    @Override
    public String toString() {
        return String.format("%-8s %-18s %-11s %8.2f %4d", sku, name, category, unitPrice, stock);
    }
}
