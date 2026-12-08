package repository;

import exception.ProductNotFoundException;
import model.Product;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

public class ProductRepository {
    private final Map<Long, Product> catalog = new HashMap<>();
    private final AtomicLong id = new AtomicLong();

    public void add(Product product) {
        if (product.getId() != null) {
            throw new IllegalArgumentException("Product already has an ID");
        }
        product.assignId(id.incrementAndGet());
        catalog.put(product.getId(), product);
    }

    public void delete(Long id) {
        if (catalog.containsKey(id)) {
            catalog.remove(id);
        } else {
            throw new ProductNotFoundException(id);
        }
    }

    public void update(Product product) {
        if (catalog.containsKey(product.getId())) {
            catalog.replace(product.getId(), product);
        } else {
            throw new ProductNotFoundException(product.getId());
        }
    }

    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(catalog.get(id));
    }

    public List<Product> findAll() {
        return catalog.values().stream().toList();
    }
}
