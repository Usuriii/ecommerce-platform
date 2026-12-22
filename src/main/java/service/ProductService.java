package service;

import exception.ProductNotFoundException;
import exception.UnsupportedProductTypeException;
import lombok.RequiredArgsConstructor;
import model.Computer;
import model.Electronics;
import model.Product;
import model.Smartphone;
import repository.ComputerRepository;
import repository.ElectronicsRepository;
import repository.SmartphoneRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Single service for products, sends each operation to the repository matching the product type
 * (computer, smartphone, electronics)
 */
@RequiredArgsConstructor(staticName = "initialize")
public class ProductService {
    private final ComputerRepository computerRepository;
    private final SmartphoneRepository smartphoneRepository;
    private final ElectronicsRepository electronicsRepository;

    /**
     * Adds the product to the repository for its type.
     *
     * @param product product of supported type.
     * @throws NullPointerException            if product is null.
     * @throws UnsupportedProductTypeException for an unknown type.
     */
    public void addProduct(Product product) {
        Objects.requireNonNull(product, "Product cannot be null");

        if (product instanceof Computer computer) {
            computerRepository.add(computer);
        } else if (product instanceof Smartphone smartphone) {
            smartphoneRepository.add(smartphone);
        } else if (product instanceof Electronics electronics) {
            electronicsRepository.add(electronics);
        } else {
            throw new UnsupportedProductTypeException();
        }
    }

    /**
     * Updates the product in the repository for its type. The product must already have an ID.
     *
     * @param product product of supported type.
     * @throws NullPointerException            if the product or its ID is null.
     * @throws UnsupportedProductTypeException for an unknown type.
     */
    public void updateProduct(Product product) {
        Objects.requireNonNull(product, "Product cannot be null");
        Objects.requireNonNull(product.getId(), "Product ID cannot be null");

        if (product instanceof Computer computer) {
            computerRepository.update(computer);
        } else if (product instanceof Smartphone smartphone) {
            smartphoneRepository.update(smartphone);
        } else if (product instanceof Electronics electronics) {
            electronicsRepository.update(electronics);
        } else {
            throw new UnsupportedProductTypeException();
        }
    }

    /**
     * Deletes the product with the given ID.
     *
     * @param id ID of the product to delete.
     * @throws NullPointerException     if ID is null.
     * @throws IllegalArgumentException if ID is zero or negative.
     * @throws ProductNotFoundException when there is no such product.
     */
    public void deleteProduct(Long id) {
        Objects.requireNonNull(id, "ID cannot be null");
        if (id <= 0) {
            throw new IllegalArgumentException("ID cannot be negative");
        }

        if (computerRepository.findById(id).isPresent()) {
            computerRepository.delete(id);
        } else if (smartphoneRepository.findById(id).isPresent()) {
            smartphoneRepository.delete(id);
        } else if (electronicsRepository.findById(id).isPresent()) {
            electronicsRepository.delete(id);
        } else {
            throw new ProductNotFoundException(id);
        }
    }

    /**
     * Returns the product with the given ID.
     *
     * @param id ID of the product to find.
     * @return product with the given ID.
     * @throws NullPointerException     if ID is null.
     * @throws IllegalArgumentException if ID is zero or negative
     * @throws ProductNotFoundException when there is no such product.
     */
    public Product getProductById(Long id) {
        Objects.requireNonNull(id, "ID cannot be null");
        if (id <= 0) {
            throw new IllegalArgumentException("ID cannot be negative or zero");
        }

        return computerRepository.findById(id)
                .map(product -> (Product) product)
                .or(() -> smartphoneRepository.findById(id)
                        .map(product -> (Product) product)
                        .or(() -> electronicsRepository.findById(id)
                                .map(product -> (Product) product)))
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    /**
     * Returns all products: computers, smartphones and electronics.
     *
     * @return all products.
     */
    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();

        products.addAll(computerRepository.findAll());
        products.addAll(smartphoneRepository.findAll());
        products.addAll(electronicsRepository.findAll());

        return products;
    }
}
