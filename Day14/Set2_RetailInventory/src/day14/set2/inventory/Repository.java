package day14.set2.inventory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Generic repository bounded to Identifiable, so any entity with a stable id
 * (Product, Supplier, ...) can be stored reusing the same code.
 */
public class Repository<T extends Identifiable> {

    private final Map<String, T> store = new HashMap<>();

    public void save(T item) {
        store.put(item.id(), item);
    }

    public Optional<T> find(String id) {
        return Optional.ofNullable(store.get(id));
    }

    public boolean remove(String id) {
        return store.remove(id) != null;
    }

    public List<T> all() {
        return new ArrayList<>(store.values());
    }

    public int size() {
        return store.size();
    }
}
