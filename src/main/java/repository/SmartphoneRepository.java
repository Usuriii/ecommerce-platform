package repository;

import exception.IdAlreadyAssignedException;
import exception.ProductNotFoundException;
import lombok.RequiredArgsConstructor;
import model.Smartphone;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RequiredArgsConstructor
public class SmartphoneRepository implements Repository<Smartphone> {
    private final Map<Long, Smartphone> smartphoneCatalog = new HashMap<>();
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
        if (!smartphoneCatalog.containsKey(product.getId())) {
            throw new ProductNotFoundException(product.getId());
        }
        if (smartphoneCatalog.get(product.getId()).getModel() != product.getModel()) {
            throw new IllegalArgumentException("Cannot change model of product with ID: " + product.getId());
        }
        smartphoneCatalog.replace(product.getId(), product);
    }

    @Override
    public void delete(Long id) {
        if (smartphoneCatalog.containsKey(id)) {
            smartphoneCatalog.remove(id);
        } else {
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
