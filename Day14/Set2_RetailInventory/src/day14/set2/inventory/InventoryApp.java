package day14.set2.inventory;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class InventoryApp {

    private static final int LOW_STOCK_THRESHOLD = 20;
    private static final int LOG_LIMIT = 10;

    private static final Deque<StockMovement> ACTIVITY = new ArrayDeque<>();

    public static void main(String[] args) {
        Map<String, Product> inventory = new HashMap<>();
        add(inventory, new Product("SKU-1001", "Wireless Mouse", Category.ELECTRONICS, 799.00, 45));
        add(inventory, new Product("SKU-1002", "USB-C Cable", Category.ELECTRONICS, 349.00, 12));
        add(inventory, new Product("SKU-1003", "Basmati Rice 5kg", Category.GROCERY, 620.00, 60));
        add(inventory, new Product("SKU-1004", "Cotton T-Shirt", Category.APPAREL, 499.00, 8));
        add(inventory, new Product("SKU-1005", "Table Lamp", Category.HOME, 1299.00, 25));
        add(inventory, new Product("SKU-1006", "Steel Bottle", Category.HOME, 299.00, 3));

        System.out.println("DAY 14 SET 2 - RETAIL INVENTORY MANAGER");
        System.out.println("Inventory keyed by SKU (HashMap):");
        printAll(inventory);

        System.out.println();
        System.out.println("Update / add / remove operations:");
        update(inventory, "SKU-1002", 30);
        update(inventory, "SKU-1004", 14);
        add(inventory, new Product("SKU-1007", "Bluetooth Speaker", Category.ELECTRONICS, 1999.00, 18));
        remove(inventory, "SKU-1006");
        System.out.println("  after updates, entries=" + inventory.size());

        System.out.println();
        System.out.println("Low-stock listing (below " + LOW_STOCK_THRESHOLD + "):");
        List<Product> low = new ArrayList<>();
        for (Product product : inventory.values()) {
            if (product.stock() < LOW_STOCK_THRESHOLD) {
                low.add(product);
            }
        }
        low.sort(Comparator.comparingInt(Product::stock));
        for (Product product : low) {
            System.out.printf(Locale.US, "  %-8s %-18s stock=%d%n",
                    product.sku(), product.name(), product.stock());
        }

        System.out.println();
        System.out.println("Natural order (Comparable: category, then name):");
        List<Product> natural = new ArrayList<>(inventory.values());
        natural.sort(null);
        natural.forEach(product -> System.out.println("  " + product));

        System.out.println();
        System.out.println("Comparator order (category, stock desc, name):");
        Comparator<Product> stockOrder = Comparator.comparing(Product::category)
                .thenComparing(Product::stock, Comparator.reverseOrder())
                .thenComparing(Product::name);
        List<Product> byStock = new ArrayList<>(inventory.values());
        byStock.sort(stockOrder);
        byStock.forEach(product -> System.out.println("  " + product));

        System.out.println();
        System.out.println("Alternative Comparator (price high -> low):");
        List<Product> byValue = new ArrayList<>(inventory.values());
        byValue.sort(Comparator.comparingDouble(Product::unitPrice).reversed());
        byValue.forEach(product ->
                System.out.printf(Locale.US, "  %-8s %-18s Rs.%.2f%n",
                        product.sku(), product.name(), product.unitPrice()));

        System.out.println();
        System.out.println("Recent activity (ArrayDeque keeps the last " + LOG_LIMIT + " movements):");
        for (StockMovement movement : ACTIVITY) {
            System.out.println("  " + movement);
        }

        System.out.println();
        System.out.println("Generic Repository<T extends Identifiable>:");
        Repository<Product> productRepo = new Repository<>();
        inventory.values().forEach(productRepo::save);
        System.out.println("  products stored = " + productRepo.size());
        productRepo.find("SKU-1003").ifPresent(p ->
                System.out.println("  found " + p.sku() + " -> " + p.name()));

        Repository<Supplier> supplierRepo = new Repository<>();
        supplierRepo.save(new Supplier("SUP-01", "Acme Traders", 4.5));
        supplierRepo.save(new Supplier("SUP-02", "Global Supplies", 4.1));
        supplierRepo.find("SUP-02").ifPresent(s -> System.out.println("  supplier " + s));

        System.out.println();
        System.out.println("Autoboxing, Integer cache and == vs equals:");
        Integer cachedA = 127;
        Integer cachedB = 127;
        Integer outsideA = 200;
        Integer outsideB = 200;
        int primitive = 200;
        Integer boxed = primitive;
        System.out.println("  127 == 127        -> " + (cachedA == cachedB) + "  (cached -128..127)");
        System.out.println("  200 == 200        -> " + (outsideA == outsideB) + "  (new objects outside the cache)");
        System.out.println("  200.equals(200)   -> " + outsideA.equals(outsideB));
        System.out.println("  boxed == primitive-> " + (boxed == primitive) + "  (unboxed, values compared)");
    }

    private static void add(Map<String, Product> inventory, Product product) {
        inventory.put(product.sku(), product);
        log(product.sku(), product.stock(), "stock added");
    }

    private static void update(Map<String, Product> inventory, String sku, int delta) {
        Product product = inventory.get(sku);
        if (product != null) {
            product.addStock(delta);
            log(sku, delta, "stock updated");
        }
    }

    private static void remove(Map<String, Product> inventory, String sku) {
        Product removed = inventory.remove(sku);
        if (removed != null) {
            log(sku, -removed.stock(), "removed from catalogue");
        }
    }

    private static void log(String sku, int delta, String reason) {
        ACTIVITY.addFirst(new StockMovement(sku, delta, reason));
        if (ACTIVITY.size() > LOG_LIMIT) {
            ACTIVITY.removeLast();
        }
    }

    private static void printAll(Map<String, Product> inventory) {
        inventory.values().forEach(product -> System.out.println("  " + product));
    }
}
