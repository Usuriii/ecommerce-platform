package repository;

import exception.IdAlreadyAssignedException;
import exception.ProductNotFoundException;
import lombok.RequiredArgsConstructor;
import model.Computer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RequiredArgsConstructor
public class ComputerRepository implements Repository<Computer> {
    private final Map<Long, Computer> computerCatalog = new HashMap<>();
    private final IdGenerator idGenerator;

    @Override
    public void add(Computer product) {
        if (product.getId() != null) {
            throw new IdAlreadyAssignedException(product.getName(), product.getId());
        }
        product.assignId(idGenerator.generateId());
        computerCatalog.put(product.getId(), product);
    }

    @Override
    public void update(Computer product) {
        if (computerCatalog.containsKey(product.getId())) {
            computerCatalog.replace(product.getId(), product);
        } else {
            throw new ProductNotFoundException(product.getId());
        }
    }

    @Override
    public void delete(Long id) {
        if (computerCatalog.containsKey(id)) {
            computerCatalog.remove(id);
        } else {
            throw new ProductNotFoundException(id);
        }
    }

    @Override
    public Optional<Computer> findById(Long id) {
        return Optional.ofNullable(computerCatalog.get(id));
    }

    @Override
    public List<Computer> findAll() {
        return computerCatalog.values().stream().toList();
    }
}
