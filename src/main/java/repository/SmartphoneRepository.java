package repository;

import exception.IdAlreadyAssignedException;
import exception.ProductNotFoundException;
import lombok.RequiredArgsConstructor;
import model.Smartphone;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@RequiredArgsConstructor
public class SmartphoneRepository implements Repository<Smartphone> {
    private final Map<Long, Smartphone> smartphoneCatalog = new ConcurrentHashMap<>();
    private final IdGenerator idGenerator;

    @Override
    public void add(Smartphone product) {
        if (product.getId() != null) {
            throw new IdAlreadyAssignedException(product.getName(), product.getId());
        }
        product.assignId(idGenerator.generateId());
        smartphoneCatalog.put(product.getId(), product);
    }

    @Override
    public void update(Smartphone product) {
        Objects.requireNonNull(product, "Smartphone cannot be null");
        Smartphone smartphone = smartphoneCatalog.computeIfPresent(product.getId(), (k, v) -> {
            if (v.getModel() != product.getModel()) {
                throw new IllegalArgumentException("Cannot change model of product with ID: " + v.getId());
            }
            return product;
        });
        if (smartphone == null) {
            throw new ProductNotFoundException(product.getId());
        }
    }

    @Override
    public void delete(Long id) {
        Objects.requireNonNull(id, "ID cannot be null");
        if (smartphoneCatalog.remove(id) == null) {
            throw new ProductNotFoundException(id);
        }
    }

    @Override
    public Optional<Smartphone> findById(Long id) {
        return Optional.ofNullable(smartphoneCatalog.get(id));
    }

    @Override
    public List<Smartphone> findAll() {
        return smartphoneCatalog.values().stream().toList();
    }
}
