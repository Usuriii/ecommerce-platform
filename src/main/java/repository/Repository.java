package repository;

import model.Product;

import java.util.List;
import java.util.Optional;

public interface Repository<V extends Product> {
    void add(V product);

    void update(V product);

    void delete(Long id);

    Optional<V> findById(Long id);

    List<V> findAll();
}
