package repository;

import exception.IdAlreadyAssignedException;
import exception.ProductNotFoundException;
import lombok.RequiredArgsConstructor;
import model.Computer;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Keeps computers in memory. Methods are documented in Repository.
 */
@RequiredArgsConstructor
public class ComputerRepository implements Repository<Computer> {
    private final Map<Long, Computer> computerCatalog = new ConcurrentHashMap<>();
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
        Objects.requireNonNull(product, "Computer cannot be null");
        Computer computer = computerCatalog.computeIfPresent(product.getId(), (k, v) -> product);
        if (computer == null) {
            throw new ProductNotFoundException(product.getId());
        }
    }

    @Override
    public void delete(Long id) {
        Objects.requireNonNull(id, "ID cannot be null");
        if (computerCatalog.remove(id) == null) {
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
