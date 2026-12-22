package repository;

import exception.IdAlreadyAssignedException;
import exception.ProductNotFoundException;
import model.Product;

import java.util.List;
import java.util.Optional;

/**
 * Stores products of one type in memory. The implementations are thread-safe.
 *
 * @param <V> type of product kept in the repository.
 */
public interface Repository<V extends Product> {

    /**
     * Assigns a new ID to the product and saves it.
     *
     * @param product the product to save.
     * @throws IdAlreadyAssignedException when the product already has an ID.
     */
    void add(V product);

    /**
     * Replaces the saved product with the same ID.
     *
     * @param product the new version of product.
     * @throws NullPointerException     when product is null.
     * @throws ProductNotFoundException when there is no such product.
     */
    void update(V product);

    /**
     * Deletes the product with the given ID.
     *
     * @param id ID of the product to delete.
     * @throws NullPointerException     when ID is null.
     * @throws ProductNotFoundException when there is no such product.
     */
    void delete(Long id);

    /**
     * Returns the product with the given ID, or an empty Optional when there is none.
     *
     * @param id ID of the product to find.
     * @return optional with the found product.
     */
    Optional<V> findById(Long id);

    /**
     * Returns all saved products.
     *
     * @return all products.
     */
    List<V> findAll();
}
