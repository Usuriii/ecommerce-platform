package repository;

import exception.IdAlreadyAssignedException;
import exception.ProductNotFoundException;
import lombok.RequiredArgsConstructor;
import model.Electronics;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RequiredArgsConstructor
public class ElectronicsRepository implements Repository<Electronics> {
    private final Map<Long, Electronics> electronicsCatalog = new HashMap<>();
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
        if (electronicsCatalog.containsKey(product.getId())) {
            electronicsCatalog.replace(product.getId(), product);
        } else {
            throw new ProductNotFoundException(product.getId());
        }
    }

    @Override
    public void delete(Long id) {
        if (electronicsCatalog.containsKey(id)) {
            electronicsCatalog.remove(id);
        } else {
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
