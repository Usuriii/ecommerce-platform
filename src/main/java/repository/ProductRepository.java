package repository;

import model.Product;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ProductRepository {
    private final Map<Long, Product> catalog = new HashMap<>();

    public void add(Product product) {
        catalog.put(product.getId(), product);
    }

    public void delete(Long id) {
        catalog.remove(id);
    }

    public void update(Product product) {
        catalog.replace(product.getId(), product);
    }

    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(catalog.get(id));
    }

    public List<Product> findAll() {
        return catalog.values().stream().toList();
    }
}
