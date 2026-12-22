package repository;

import exception.IdAlreadyAssignedException;
import exception.ProductNotFoundException;
import lombok.RequiredArgsConstructor;
import model.Electronics;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Keeps electronics in memory. Methods are documented in Repository.
 */
@RequiredArgsConstructor
public class ElectronicsRepository implements Repository<Electronics> {
    private final Map<Long, Electronics> electronicsCatalog = new ConcurrentHashMap<>();
    private final IdGenerator idGenerator;

    @Override
    public void add(Electronics product) {
        if (product.getId() != null) {
            throw new IdAlreadyAssignedException(product.getName(), product.getId());
        }
        product.assignId(idGenerator.generateId());
        electronicsCatalog.put(product.getId(), product);
    }

    @Override
    public void update(Electronics product) {
        Objects.requireNonNull(product, "Electronic cannot be null");
        Electronics electronics = electronicsCatalog.computeIfPresent(product.getId(), (k, v) -> product);
        if (electronics == null) {
            throw new ProductNotFoundException(product.getId());
        }
    }

    @Override
    public void delete(Long id) {
        Objects.requireNonNull(id, "ID cannot be null");
        if (electronicsCatalog.remove(id) == null) {
            throw new ProductNotFoundException(id);
        }
    }

    @Override
    public Optional<Electronics> findById(Long id) {
        return Optional.ofNullable(electronicsCatalog.get(id));
    }

    @Override
    public List<Electronics> findAll() {
        return electronicsCatalog.values().stream().toList();
    }
}
